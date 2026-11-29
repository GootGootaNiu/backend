package com.delta.rent.service.impl;

import com.delta.rent.common.BusinessException;
import com.delta.rent.common.PageResult;
import com.delta.rent.dto.AppealCreateDTO;
import com.delta.rent.dto.AppealHandleDTO;
import com.delta.rent.dto.AppealQueryDTO;
import com.delta.rent.entity.AppealEntity;
import com.delta.rent.entity.OrderEntity;
import com.delta.rent.entity.UserEntity;
import com.delta.rent.enums.AppealStatus;
import com.delta.rent.enums.OrderStatus;
import com.delta.rent.mapper.AppealMapper;
import com.delta.rent.mapper.OrderMapper;
import com.delta.rent.mapper.UserMapper;
import com.delta.rent.service.AppealService;
import com.delta.rent.service.ChatService;
import com.delta.rent.service.WalletService;
import com.delta.rent.vo.AppealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 申诉工单服务实现。
 *
 * <p>仲裁裁决只有两种：
 * 1. REFUND_BUYER：冻结资金全额退回买家；
 * 2. PAY_SUPPLIER：按正常完成结算给供方，押金退买家。</p>
 */
@Service
public class AppealServiceImpl implements AppealService {

    /** 申诉 Mapper */
    @Resource
    private AppealMapper appealMapper;

    /** 订单 Mapper */
    @Resource
    private OrderMapper orderMapper;

    /** 用户 Mapper */
    @Resource
    private UserMapper userMapper;

    /** 钱包服务 */
    @Resource
    private WalletService walletService;

    /** 订单群服务 */
    @Resource
    private ChatService chatService;

    /**
     * 提交申诉：订单进入仲裁中，生成待处理工单。
     *
     * @param userId 发起人 ID
     * @param dto    申诉参数
     * @return 申诉详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppealVO create(Long userId, AppealCreateDTO dto) {
        OrderEntity order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!userId.equals(order.getBuyerId()) && !userId.equals(order.getSupplierId())) {
            throw new BusinessException("无权对该订单发起申诉");
        }
        if (OrderStatus.CLOSED.name().equals(order.getStatus())
                || OrderStatus.REFUNDED.name().equals(order.getStatus())) {
            throw new BusinessException("订单已关闭/退款，无法申诉");
        }
        if (order.getPaidAt() == null) {
            throw new BusinessException("订单未支付，无法申诉");
        }
        if (OrderStatus.ARBITRATION.name().equals(order.getStatus())) {
            throw new BusinessException("订单已在仲裁中，请等待处理");
        }
        order.setStatus(OrderStatus.ARBITRATION.name());
        orderMapper.update(order);
        chatService.markArbitration(order.getId());

        AppealEntity appeal = new AppealEntity();
        appeal.setOrderId(order.getId());
        appeal.setUserId(userId);
        appeal.setType(dto.getType());
        appeal.setDescription(dto.getDescription());
        appeal.setEvidence(dto.getEvidence());
        appeal.setStatus(AppealStatus.PENDING.name());
        appealMapper.insert(appeal);

        AppealVO vo = toVO(appeal);
        vo.setOrderNo(order.getOrderNo());
        vo.setCreatedAt(LocalDateTime.now());
        UserEntity user = userMapper.selectById(userId);
        if (user != null) {
            vo.setUserName(user.getNickname());
        }
        return vo;
    }

    /**
     * 我的申诉分页。
     *
     * @param userId 用户 ID
     * @param query  查询参数
     * @return 申诉分页
     */
    @Override
    public PageResult<AppealVO> myAppeals(Long userId, AppealQueryDTO query) {
        return pageAppeals(userId, query);
    }

    /**
     * 管理员申诉分页。
     *
     * @param query 查询参数
     * @return 申诉分页
     */
    @Override
    public PageResult<AppealVO> adminAppeals(AppealQueryDTO query) {
        return pageAppeals(null, query);
    }

    /**
     * 管理员仲裁。
     *
     * @param adminId  管理员 ID
     * @param appealId 申诉 ID
     * @param dto      仲裁参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long adminId, Long appealId, AppealHandleDTO dto) {
        AppealEntity appeal = appealMapper.selectById(appealId);
        if (appeal == null) {
            throw new BusinessException("申诉工单不存在");
        }
        if (!AppealStatus.PENDING.name().equals(appeal.getStatus())) {
            throw new BusinessException("该申诉已处理");
        }
        OrderEntity order = orderMapper.selectByIdForUpdate(appeal.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if ("REFUND_BUYER".equals(dto.getDecision())) {
            if (order.getCompletedAt() != null) {
                // 已结算订单的附议只做记录，资金需线下协商，避免重复扣款
                order.setStatus(OrderStatus.COMPLETED.name());
                orderMapper.update(order);
            } else {
                walletService.refundOrder(order);
            }
        } else if ("PAY_SUPPLIER".equals(dto.getDecision())) {
            if (order.getCompletedAt() != null) {
                order.setStatus(OrderStatus.COMPLETED.name());
                orderMapper.update(order);
            } else {
                walletService.settleOrder(order, true);
            }
        } else {
            throw new BusinessException("不支持的裁决结果");
        }
        appeal.setStatus(AppealStatus.HANDLED.name());
        appeal.setAdminId(adminId);
        appeal.setResult(dto.getResult());
        appeal.setHandledAt(LocalDateTime.now());
        appealMapper.handle(appeal);
    }

    /**
     * 申诉分页公共方法。
     *
     * @param userId 用户 ID，可为空
     * @param query  查询参数
     * @return 申诉分页
     */
    private PageResult<AppealVO> pageAppeals(Long userId, AppealQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = appealMapper.countPage(userId, query.getStatus());
        List<AppealEntity> appeals = appealMapper.selectPage(userId, query.getStatus(), query.offset(), size);
        List<AppealVO> list = new ArrayList<AppealVO>();
        for (AppealEntity appeal : appeals) {
            list.add(toVO(appeal));
        }
        return new PageResult<AppealVO>(total, list, page, size);
    }

    /**
     * 申诉实体转 VO。
     *
     * @param appeal 申诉
     * @return 申诉 VO
     */
    private AppealVO toVO(AppealEntity appeal) {
        AppealVO vo = new AppealVO();
        BeanUtils.copyProperties(appeal, vo);
        try {
            vo.setStatusLabel(AppealStatus.valueOf(appeal.getStatus()).getLabel());
        } catch (Exception e) {
            vo.setStatusLabel(appeal.getStatus());
        }
        return vo;
    }
}
