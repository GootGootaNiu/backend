package com.delta.rent.service.impl;

import com.delta.rent.common.BusinessException;
import com.delta.rent.common.PageResult;
import com.delta.rent.dto.OrderCreateDTO;
import com.delta.rent.dto.OrderProofDTO;
import com.delta.rent.dto.OrderQueryDTO;
import com.delta.rent.entity.GoodsEntity;
import com.delta.rent.entity.OrderEntity;
import com.delta.rent.enums.GoodsStatus;
import com.delta.rent.enums.GoodsType;
import com.delta.rent.enums.OrderStatus;
import com.delta.rent.mapper.GoodsMapper;
import com.delta.rent.mapper.OrderMapper;
import com.delta.rent.service.ConfigService;
import com.delta.rent.service.ChatService;
import com.delta.rent.service.GoodsService;
import com.delta.rent.service.NotificationService;
import com.delta.rent.service.OrderService;
import com.delta.rent.service.RedisService;
import com.delta.rent.service.WalletService;
import com.delta.rent.util.OrderNoUtil;
import com.delta.rent.util.OrderStateMachine;
import com.delta.rent.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单服务实现。
 *
 * <p>核心原则：
 * 1. 资金、库存、订单状态变更统一加 @Transactional；
 * 2. 支付、结算使用订单行锁，防止并发重复扣款/结算；
 * 3. 状态流转统一走 OrderStateMachine 校验。</p>
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    /** 订单状态缓存时间：5 分钟 */
    private static final long ORDER_STATUS_CACHE_SECONDS = 300L;

    /** 订单 Mapper */
    @Resource
    private OrderMapper orderMapper;

    /** 商品 Mapper */
    @Resource
    private GoodsMapper goodsMapper;

    /** 商品服务 */
    @Resource
    private GoodsService goodsService;

    /** 钱包服务 */
    @Resource
    private WalletService walletService;

    /** 配置服务 */
    @Resource
    private ConfigService configService;

    /** Redis 服务 */
    @Resource
    private RedisService redisService;

    /** 订单群服务 */
    @Resource
    private ChatService chatService;

    /** 通知服务 */
    @Resource
    private NotificationService notificationService;

    /**
     * 创建订单：校验商品、计算金额、扣库存、生成待支付订单。
     *
     * @param buyerId 买家 ID
     * @param dto     下单参数
     * @return 订单详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(Long buyerId, OrderCreateDTO dto) {
        String submitKey = "order:submit:" + buyerId + ":" + dto.getRequestId();
        if (!redisService.setIfAbsent(submitKey, "1", 10L)) {
            throw new BusinessException("请勿重复提交订单");
        }
        GoodsEntity goods = goodsService.getEntity(dto.getGoodsId());
        if (!GoodsStatus.ON_SALE.name().equals(goods.getStatus())) {
            throw new BusinessException("商品已下架或未通过审核");
        }
        if (dto.getQuantity() < goods.getMinQty()) {
            throw new BusinessException("购买数量不能小于 " + goods.getMinQty());
        }
        if (dto.getQuantity() > goods.getStock()) {
            throw new BusinessException("库存不足");
        }
        GoodsType type = parseType(goods.getType());
        BigDecimal quantity = new BigDecimal(dto.getQuantity());
        BigDecimal multiplier = BigDecimal.ONE;
        if (type == GoodsType.ACCOUNT_RENT) {
            multiplier = parseDurationMultiplier(goods.getDurationOptions(), dto.getDurationOption());
        }
        BigDecimal rentAmount = goods.getPrice().multiply(quantity).multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal depositAmount = goods.getDeposit().multiply(quantity)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal commissionRate = configService.getCommissionRate(type.name());
        BigDecimal commissionAmount = rentAmount.multiply(commissionRate)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = rentAmount.add(depositAmount).setScale(2, RoundingMode.HALF_UP);

        int stockRows = goodsMapper.deductStock(goods.getId(), dto.getQuantity());
        if (stockRows == 0) {
            throw new BusinessException("库存不足，请刷新后重试");
        }
        OrderEntity order = new OrderEntity();
        order.setOrderNo(OrderNoUtil.generate());
        order.setType(type.name());
        order.setGoodsId(goods.getId());
        order.setGoodsTitle(goods.getTitle());
        order.setBuyerId(buyerId);
        order.setSupplierId(goods.getSupplierId());
        order.setQuantity(dto.getQuantity());
        order.setUnitPrice(goods.getPrice());
        order.setRentAmount(rentAmount);
        order.setDepositAmount(depositAmount);
        order.setCommissionRate(commissionRate);
        order.setCommissionAmount(commissionAmount);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.WAIT_PAY.name());
        order.setPayType("BALANCE");
        order.setBuyerRemark(dto.getRemark());
        order.setLockExpireAt(LocalDateTime.now().plusMinutes(configService.getLockMinutes()));
        orderMapper.insert(order);
        chatService.createForOrder(order);
        notificationService.send(goods.getSupplierId(), "ORDER", "收到新订单",
                "商品「" + goods.getTitle() + "」有新订单，订单号 " + order.getOrderNo() + "，请等待买家支付。",
                order.getId());
        evictGoodsCache(goods.getId());
        cacheOrderStatus(order.getOrderNo(), order.getStatus());
        return detail(buyerId, "BUYER", order.getId());
    }

    /**
     * 支付订单：余额转入冻结，状态进入待交付/待接单。
     *
     * @param buyerId 买家 ID
     * @param orderId 订单 ID
     * @return 订单详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO pay(Long buyerId, Long orderId, String payType) {
        String lockKey = "lock:order:pay:" + orderId;
        if (!redisService.tryLock(lockKey, 10L)) {
            throw new BusinessException("操作过于频繁，请稍后再试");
        }
        try {
            OrderEntity order = orderMapper.selectByIdForUpdate(orderId);
            if (order == null) {
                throw new BusinessException("订单不存在");
            }
            if (!buyerId.equals(order.getBuyerId())) {
                throw new BusinessException("只能支付自己的订单");
            }
            if (!OrderStatus.WAIT_PAY.name().equals(order.getStatus())) {
                throw new BusinessException("订单状态不允许支付");
            }
            if (order.getLockExpireAt() != null && order.getLockExpireAt().isBefore(LocalDateTime.now())) {
                throw new BusinessException("订单已超时，库存已释放，请重新下单");
            }
            String type = payType == null || payType.length() == 0 ? "BALANCE" : payType;
            if (!"BALANCE".equals(type) && !"ALIPAY".equals(type)) {
                throw new BusinessException("不支持的支付方式");
            }
            if ("BALANCE".equals(type)) {
                walletService.freeze(buyerId, order.getTotalAmount(), orderId, "订单支付冻结");
            }
            GoodsType goodsType = parseType(order.getType());
            OrderStatus target = (goodsType == GoodsType.BOOST || goodsType == GoodsType.MISSION)
                    ? OrderStatus.WAIT_ACCEPT : OrderStatus.WAIT_DELIVER;
            OrderStateMachine.assertTransit(goodsType, OrderStatus.WAIT_PAY, target);
            order.setStatus(target.name());
            order.setPayType(type);
            order.setPaidAt(LocalDateTime.now());
            order.setLockExpireAt(null);
            orderMapper.update(order);
            chatService.systemMessage(orderId, "买家已支付" + order.getTotalAmount() + " 元，请卖家按约定交付。");
            notificationService.send(order.getSupplierId(), "ORDER", "订单已支付",
                    "订单 " + order.getOrderNo() + " 已支付，请及时交付。", orderId);
            notificationService.send(order.getBuyerId(), "ORDER", "支付成功",
                    "订单 " + order.getOrderNo() + " 支付成功，资金已由平台托管。", orderId);
            cacheOrderStatus(order.getOrderNo(), order.getStatus());
            return detail(buyerId, "BUYER", orderId);
        } finally {
            redisService.unlock(lockKey);
        }
    }

    /**
     * 供方交付：出售进入待确认，出租进入使用中，代肝提交完成凭证进入待确认。
     *
     * @param supplierId 供方 ID
     * @param orderId    订单 ID
     * @param dto        凭证参数
     * @return 订单详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO deliver(Long supplierId, Long orderId, OrderProofDTO dto) {
        OrderEntity order = orderMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!supplierId.equals(order.getSupplierId())) {
            throw new BusinessException("只能处理自己的订单");
        }
        GoodsType type = parseType(order.getType());
        OrderStatus current = OrderStatus.valueOf(order.getStatus());
        OrderStatus target;
        if (type == GoodsType.COIN_SALE) {
            target = OrderStatus.WAIT_CONFIRM;
            order.setAutoConfirmAt(LocalDateTime.now().plusMinutes(configService.getAutoConfirmMinutes()));
        } else if (type == GoodsType.BOOST || type == GoodsType.MISSION) {
            target = OrderStatus.WAIT_CONFIRM;
            order.setAutoConfirmAt(LocalDateTime.now().plusMinutes(configService.getAutoConfirmMinutes()));
        } else {
            target = OrderStatus.IN_USE;
        }
        OrderStateMachine.assertTransit(type, current, target);
        order.setDeliveryProof(dto.getProof());
        order.setSupplierRemark(dto.getRemark());
        order.setDeliveredAt(LocalDateTime.now());
        order.setStatus(target.name());
        orderMapper.update(order);
        chatService.systemMessage(orderId, "卖家已提交交付凭证，请买家核对。");
        notificationService.send(order.getBuyerId(), "ORDER", "卖家已交付",
                "订单 " + order.getOrderNo() + " 卖家已交付，请及时确认。", orderId);
        cacheOrderStatus(order.getOrderNo(), order.getStatus());
        return detail(supplierId, "SUPPLIER", orderId);
    }

    /**
     * 打手接单：待接单 -> 代肝中。
     *
     * @param supplierId 供方 ID
     * @param orderId    订单 ID
     * @return 订单详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO accept(Long supplierId, Long orderId) {
        OrderEntity order = orderMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!supplierId.equals(order.getSupplierId())) {
            throw new BusinessException("只能处理自己的订单");
        }
        GoodsType type = parseType(order.getType());
        if (type != GoodsType.BOOST && type != GoodsType.MISSION) {
            throw new BusinessException("该订单不需要接单");
        }
        OrderStateMachine.assertTransit(type, OrderStatus.valueOf(order.getStatus()), OrderStatus.IN_PROGRESS);
        order.setStatus(OrderStatus.IN_PROGRESS.name());
        order.setDeliveredAt(LocalDateTime.now());
        orderMapper.update(order);
        chatService.systemMessage(orderId, "打手已接单，订单进入代肝中。");
        notificationService.send(order.getBuyerId(), "ORDER", "打手已接单",
                "订单 " + order.getOrderNo() + " 打手已接单，开始代肝。", orderId);
        cacheOrderStatus(order.getOrderNo(), order.getStatus());
        return detail(supplierId, "SUPPLIER", orderId);
    }

    /**
     * 买家确认完成：结算租金/服务费与押金。
     *
     * @param buyerId 买家 ID
     * @param orderId 订单 ID
     * @return 订单详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO confirm(Long buyerId, Long orderId) {
        OrderEntity order = orderMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!buyerId.equals(order.getBuyerId())) {
            throw new BusinessException("只能确认自己的订单");
        }
        GoodsType type = parseType(order.getType());
        if (type != GoodsType.COIN_SALE && type != GoodsType.BOOST && type != GoodsType.MISSION) {
            throw new BusinessException("出租类订单请先提交归还凭证");
        }
        OrderStateMachine.assertTransit(type, OrderStatus.valueOf(order.getStatus()), OrderStatus.COMPLETED);
        walletService.settleOrder(order, true);
        chatService.systemMessage(orderId, "买家已确认完成，订单结算完成。");
        notificationService.send(order.getSupplierId(), "ORDER", "订单已完成",
                "订单 " + order.getOrderNo() + " 买家已确认，收入已结算到钱包。", orderId);
        cacheOrderStatus(order.getOrderNo(), OrderStatus.COMPLETED.name());
        return detail(buyerId, "BUYER", orderId);
    }

    /**
     * 买家提交归还凭证：使用中 -> 待供方核验。
     *
     * @param buyerId 买家 ID
     * @param orderId 订单 ID
     * @param dto     凭证参数
     * @return 订单详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO submitReturn(Long buyerId, Long orderId, OrderProofDTO dto) {
        OrderEntity order = orderMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!buyerId.equals(order.getBuyerId())) {
            throw new BusinessException("只能操作自己的订单");
        }
        GoodsType type = parseType(order.getType());
        if (!type.isNeedReturn()) {
            throw new BusinessException("该订单不需要归还");
        }
        OrderStateMachine.assertTransit(type, OrderStatus.valueOf(order.getStatus()), OrderStatus.WAIT_RETURN_CONFIRM);
        order.setReturnProof(dto.getProof());
        order.setBuyerRemark(dto.getRemark());
        order.setStatus(OrderStatus.WAIT_RETURN_CONFIRM.name());
        orderMapper.update(order);
        chatService.systemMessage(orderId, "买家已提交归还凭证，请卖家核验。");
        notificationService.send(order.getSupplierId(), "ORDER", "买家已提交归还",
                "订单 " + order.getOrderNo() + " 买家已提交归还凭证，请核验。", orderId);
        cacheOrderStatus(order.getOrderNo(), order.getStatus());
        return detail(buyerId, "BUYER", orderId);
    }

    /**
     * 供方确认归还：押金退回买家，租金结算给供方。
     *
     * @param supplierId 供方 ID
     * @param orderId    订单 ID
     * @return 订单详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO confirmReturn(Long supplierId, Long orderId) {
        OrderEntity order = orderMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!supplierId.equals(order.getSupplierId())) {
            throw new BusinessException("只能处理自己的订单");
        }
        GoodsType type = parseType(order.getType());
        if (!type.isNeedReturn()) {
            throw new BusinessException("该订单不需要归还");
        }
        OrderStateMachine.assertTransit(type, OrderStatus.valueOf(order.getStatus()), OrderStatus.COMPLETED);
        walletService.settleOrder(order, true);
        chatService.systemMessage(orderId, "卖家已确认归还，押金退回买家，订单完成。");
        notificationService.send(order.getBuyerId(), "ORDER", "订单已完成",
                "订单 " + order.getOrderNo() + " 卖家已确认归还，押金已退回。", orderId);
        cacheOrderStatus(order.getOrderNo(), OrderStatus.COMPLETED.name());
        return detail(supplierId, "SUPPLIER", orderId);
    }

    /**
     * 买家取消订单：未支付关单，已支付未交付退款。
     *
     * @param buyerId 买家 ID
     * @param orderId 订单 ID
     * @return 订单详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO cancel(Long buyerId, Long orderId) {
        OrderEntity order = orderMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!buyerId.equals(order.getBuyerId())) {
            throw new BusinessException("只能取消自己的订单");
        }
        String current = order.getStatus();
        if (OrderStatus.WAIT_PAY.name().equals(current)) {
            order.setStatus(OrderStatus.CLOSED.name());
            order.setCloseReason("买家主动取消");
            orderMapper.update(order);
            goodsMapper.restoreStock(order.getGoodsId(), order.getQuantity());
            chatService.systemMessage(orderId, "买家已取消订单，库存已释放。");
            notificationService.send(order.getSupplierId(), "ORDER", "订单已取消",
                    "订单 " + order.getOrderNo() + " 买家已取消。", orderId);
            evictGoodsCache(order.getGoodsId());
            cacheOrderStatus(order.getOrderNo(), order.getStatus());
            return detail(buyerId, "BUYER", orderId);
        }
        if (OrderStatus.WAIT_DELIVER.name().equals(current) || OrderStatus.WAIT_ACCEPT.name().equals(current)) {
            order.setStatus(OrderStatus.REFUNDED.name());
            order.setCloseReason("买家取消并退款");
            orderMapper.update(order);
            walletService.refundOrder(order);
            goodsMapper.restoreStock(order.getGoodsId(), order.getQuantity());
            chatService.systemMessage(orderId, "买家已取消订单，款项原路退回。");
            notificationService.send(order.getSupplierId(), "ORDER", "订单已退款",
                    "订单 " + order.getOrderNo() + " 买家已取消，款项已退回。", orderId);
            evictGoodsCache(order.getGoodsId());
            cacheOrderStatus(order.getOrderNo(), OrderStatus.REFUNDED.name());
            return detail(buyerId, "BUYER", orderId);
        }
        throw new BusinessException("当前状态不允许取消，请走申诉流程");
    }

    /**
     * 订单详情，带权限校验和操作按钮标记。
     *
     * @param userId  当前用户 ID
     * @param role    当前用户角色
     * @param orderId 订单 ID
     * @return 订单详情
     */
    @Override
    public OrderVO detail(Long userId, String role, Long orderId) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        boolean admin = "ADMIN".equals(role) || "CS".equals(role);
        if (!admin && !userId.equals(order.getBuyerId()) && !userId.equals(order.getSupplierId())) {
            throw new BusinessException("无权查看该订单");
        }
        return toVO(order, userId, role);
    }

    /**
     * 买家订单分页。
     *
     * @param buyerId 买家 ID
     * @param query   查询参数
     * @return 订单分页
     */
    @Override
    public PageResult<OrderVO> myOrders(Long buyerId, OrderQueryDTO query) {
        return pageOrders(buyerId, null, query, buyerId, "BUYER");
    }

    /**
     * 供方订单分页。
     *
     * @param supplierId 供方 ID
     * @param query      查询参数
     * @return 订单分页
     */
    @Override
    public PageResult<OrderVO> supplierOrders(Long supplierId, OrderQueryDTO query) {
        return pageOrders(null, supplierId, query, supplierId, "SUPPLIER");
    }

    /**
     * 管理员订单分页。
     *
     * @param query 查询参数
     * @return 订单分页
     */
    @Override
    public PageResult<OrderVO> adminOrders(OrderQueryDTO query) {
        return pageOrders(query.getBuyerId(), query.getSupplierId(), query, 0L, "ADMIN");
    }

    /**
     * 自动确认到期订单。
     */
    @Override
    public void autoConfirm() {
        List<OrderEntity> orders = orderMapper.selectAutoConfirm(LocalDateTime.now());
        for (OrderEntity order : orders) {
            try {
                OrderEntity locked = orderMapper.selectByIdForUpdate(order.getId());
                if (locked == null || !OrderStatus.WAIT_CONFIRM.name().equals(locked.getStatus())) {
                    continue;
                }
                walletService.settleOrder(locked, true);
                chatService.systemMessage(locked.getId(), "订单超时自动确认完成，资金已结算。");
                cacheOrderStatus(locked.getOrderNo(), OrderStatus.COMPLETED.name());
                log.info("订单自动确认完成：{}", locked.getOrderNo());
            } catch (Exception e) {
                log.error("订单自动确认失败：{}", order.getOrderNo(), e);
            }
        }
    }

    /**
     * 关闭超时未支付订单并释放库存。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelExpired() {
        List<OrderEntity> orders = orderMapper.selectExpiredLock(LocalDateTime.now());
        for (OrderEntity item : orders) {
            try {
                OrderEntity order = orderMapper.selectByIdForUpdate(item.getId());
                if (order == null || !OrderStatus.WAIT_PAY.name().equals(order.getStatus())) {
                    continue;
                }
                order.setStatus(OrderStatus.CLOSED.name());
                order.setCloseReason("超时未支付，系统自动取消");
                orderMapper.update(order);
                goodsMapper.restoreStock(order.getGoodsId(), order.getQuantity());
                chatService.systemMessage(order.getId(), "订单超时未支付，系统已自动取消并释放库存。");
                notificationService.send(order.getBuyerId(), "ORDER", "订单超时取消",
                        "订单 " + order.getOrderNo() + " 超时未支付，已自动取消。", order.getId());
                evictGoodsCache(order.getGoodsId());
                cacheOrderStatus(order.getOrderNo(), order.getStatus());
                log.info("订单超时取消：{}", order.getOrderNo());
            } catch (Exception e) {
                log.error("订单超时取消失败：{}", item.getOrderNo(), e);
            }
        }
    }

    /**
     * 分页查询订单并转换 VO。
     *
     * @param buyerId    买家 ID
     * @param supplierId 供方 ID
     * @param query      查询参数
     * @param userId     当前用户 ID
     * @param role       当前角色
     * @return 订单分页
     */
    private PageResult<OrderVO> pageOrders(Long buyerId, Long supplierId, OrderQueryDTO query,
                                           Long userId, String role) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = orderMapper.countPage(buyerId, supplierId, query.getStatus(), query.getType(), query.getKeyword());
        List<OrderEntity> orders = orderMapper.selectPage(buyerId, supplierId, query.getStatus(), query.getType(),
                query.getKeyword(), query.offset(), size);
        List<OrderVO> list = new ArrayList<OrderVO>();
        for (OrderEntity order : orders) {
            list.add(toVO(order, userId, role));
        }
        return new PageResult<OrderVO>(total, list, page, size);
    }

    /**
     * 订单实体转 VO，补充状态、类型中文名和操作按钮标记。
     *
     * @param order  订单
     * @param userId 当前用户 ID
     * @param role   当前角色
     * @return 订单 VO
     */
    private OrderVO toVO(OrderEntity order, Long userId, String role) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        try {
            vo.setTypeLabel(GoodsType.valueOf(order.getType()).getLabel());
        } catch (Exception e) {
            vo.setTypeLabel(order.getType());
        }
        try {
            vo.setStatusLabel(OrderStatus.valueOf(order.getStatus()).getLabel());
        } catch (Exception e) {
            vo.setStatusLabel(order.getStatus());
        }
        boolean buyer = userId != null && userId.equals(order.getBuyerId());
        boolean supplier = userId != null && userId.equals(order.getSupplierId());
        boolean finalStatus = OrderStatus.COMPLETED.name().equals(order.getStatus())
                || OrderStatus.CLOSED.name().equals(order.getStatus())
                || OrderStatus.REFUNDED.name().equals(order.getStatus());
        vo.setCanPay(buyer && OrderStatus.WAIT_PAY.name().equals(order.getStatus())
                && (order.getLockExpireAt() == null || order.getLockExpireAt().isAfter(LocalDateTime.now())));
        vo.setCanDeliver(supplier && (OrderStatus.WAIT_DELIVER.name().equals(order.getStatus())
                || OrderStatus.WAIT_ACCEPT.name().equals(order.getStatus())));
        vo.setCanConfirm(buyer && OrderStatus.WAIT_CONFIRM.name().equals(order.getStatus()));
        vo.setCanReturn(buyer && GoodsType.valueOf(order.getType()).isNeedReturn()
                && OrderStatus.IN_USE.name().equals(order.getStatus()));
        vo.setCanAppeal((buyer || supplier) && !finalStatus && order.getPaidAt() != null);
        return vo;
    }

    /**
     * 解析租期倍数。
     *
     * @param options        租期选项，格式 1小时:1,3小时:3
     * @param durationOption 用户选择
     * @return 倍数
     */
    private BigDecimal parseDurationMultiplier(String options, String durationOption) {
        if (options == null || options.trim().length() == 0) {
            return BigDecimal.ONE;
        }
        if (durationOption == null || durationOption.trim().length() == 0) {
            throw new BusinessException("请选择租期");
        }
        String[] items = options.split(",");
        for (String item : items) {
            String[] pair = item.split(":");
            if (pair.length == 2 && pair[0].trim().equals(durationOption.trim())) {
                try {
                    BigDecimal multiplier = new BigDecimal(pair[1].trim());
                    if (multiplier.compareTo(BigDecimal.ZERO) <= 0) {
                        break;
                    }
                    return multiplier;
                } catch (NumberFormatException e) {
                    break;
                }
            }
        }
        throw new BusinessException("租期选项不合法");
    }

    /**
     * 解析商品类型。
     *
     * @param type 类型字符串
     * @return 商品类型
     */
    private GoodsType parseType(String type) {
        try {
            return GoodsType.valueOf(type);
        } catch (Exception e) {
            throw new BusinessException("订单类型不合法");
        }
    }

    /**
     * 清理商品缓存。
     *
     * @param goodsId 商品 ID
     */
    private void evictGoodsCache(Long goodsId) {
        redisService.delete("goods:detail:" + goodsId);
        redisService.set("goods:list:version", String.valueOf(System.currentTimeMillis()), 24L * 60L * 60L);
    }

    /**
     * 缓存订单状态。
     *
     * @param orderNo 订单号
     * @param status  状态
     */
    private void cacheOrderStatus(String orderNo, String status) {
        redisService.set("order:status:" + orderNo, status, ORDER_STATUS_CACHE_SECONDS);
    }
}
