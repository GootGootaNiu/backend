package com.delta.rent.service.impl;

import com.delta.rent.common.BusinessException;
import com.delta.rent.common.PageResult;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.dto.RechargeDTO;
import com.delta.rent.dto.WithdrawDTO;
import com.delta.rent.entity.OrderEntity;
import com.delta.rent.entity.RechargeEntity;
import com.delta.rent.entity.UserAccountEntity;
import com.delta.rent.entity.UserEntity;
import com.delta.rent.entity.WalletEntity;
import com.delta.rent.entity.WalletFlowEntity;
import com.delta.rent.entity.WithdrawEntity;
import com.delta.rent.enums.FlowType;
import com.delta.rent.enums.OrderStatus;
import com.delta.rent.enums.WithdrawStatus;
import com.delta.rent.mapper.OrderMapper;
import com.delta.rent.mapper.RechargeMapper;
import com.delta.rent.mapper.UserAccountMapper;
import com.delta.rent.mapper.UserMapper;
import com.delta.rent.mapper.WalletFlowMapper;
import com.delta.rent.mapper.WalletMapper;
import com.delta.rent.mapper.WithdrawMapper;
import com.delta.rent.service.AlipayService;
import com.delta.rent.service.WalletService;
import com.delta.rent.service.ConfigService;
import com.delta.rent.service.NotificationService;
import com.delta.rent.vo.WalletFlowVO;
import com.delta.rent.vo.WalletVO;
import com.delta.rent.vo.WithdrawVO;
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
import java.util.Map;

/**
 * 钱包服务实现。
 *
 * <p>资金安全原则：
 * 1. 余额、冻结金额变更全部使用 SQL 原子更新；
 * 2. 订单结算在事务内完成，并给订单加行锁，避免重复结算；
 * 3. 每一笔资金变动都写入 wallet_flow。</p>
 */
@Slf4j
@Service
public class WalletServiceImpl implements WalletService {

    /** 钱包 Mapper */
    @Resource
    private WalletMapper walletMapper;

    /** 资金流水 Mapper */
    @Resource
    private WalletFlowMapper walletFlowMapper;

    /** 提现 Mapper */
    @Resource
    private WithdrawMapper withdrawMapper;

    /** 订单 Mapper */
    @Resource
    private OrderMapper orderMapper;

    /** 用户 Mapper */
    @Resource
    private UserMapper userMapper;

    /** 配置服务 */
    @Resource
    private ConfigService configService;

    /** 通知服务 */
    @Resource
    private NotificationService notificationService;

    /** 充值 Mapper */
    @Resource
    private RechargeMapper rechargeMapper;

    /** 收款账户 Mapper */
    @Resource
    private UserAccountMapper userAccountMapper;

    /** 支付宝沙箱 */
    @Resource
    private AlipayService alipayService;

    /**
     * 查询用户钱包，不存在时自动初始化。
     *
     * @param userId 用户 ID
     * @return 钱包信息
     */
    @Override
    public WalletVO getWallet(Long userId) {
        WalletEntity wallet = walletMapper.selectByUserId(userId);
        if (wallet == null) {
            wallet = createWallet(userId);
        }
        WalletVO vo = new WalletVO();
        vo.setBalance(wallet.getBalance());
        vo.setFrozen(wallet.getFrozen());
        vo.setDepositFrozen(wallet.getDepositFrozen() == null ? BigDecimal.ZERO : wallet.getDepositFrozen());
        vo.setWithdrawFrozen(wallet.getWithdrawFrozen() == null ? BigDecimal.ZERO : wallet.getWithdrawFrozen());
        vo.setTotal(wallet.getBalance().add(wallet.getFrozen()));
        vo.setWithdrawable(wallet.getBalance());
        return vo;
    }

    /**
     * 分页查询用户资金流水。
     *
     * @param userId 用户 ID
     * @param query  分页参数
     * @return 流水分页
     */
    @Override
    public PageResult<WalletFlowVO> flows(Long userId, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = walletFlowMapper.countPage(userId);
        List<WalletFlowEntity> flows = walletFlowMapper.selectPage(userId, query.offset(), size);
        List<WalletFlowVO> list = new ArrayList<WalletFlowVO>();
        for (WalletFlowEntity flow : flows) {
            WalletFlowVO vo = new WalletFlowVO();
            BeanUtils.copyProperties(flow, vo);
            vo.setTypeLabel(labelOfFlow(flow.getType()));
            list.add(vo);
        }
        return new PageResult<WalletFlowVO>(total, list, page, size);
    }

    /**
     * 申请提现：扣减余额、收取 1% 手续费、生成待审核记录。
     *
     * @param userId 用户 ID
     * @param dto    提现参数
     * @return 提现申请
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WithdrawVO withdraw(Long userId, WithdrawDTO dto) {
        WalletEntity wallet = walletMapper.selectByUserIdForUpdate(userId);
        if (wallet == null) {
            throw new BusinessException("钱包不存在");
        }
        BigDecimal amount = dto.getAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal minWithdraw = configService.getMinWithdraw();
        if (amount.compareTo(minWithdraw) < 0) {
            throw new BusinessException("提现金额至少 " + minWithdraw + " 元");
        }
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("可用余额不足");
        }
        BigDecimal today = withdrawMapper.sumToday(userId);
        BigDecimal dailyLimit = configService.getDailyWithdrawLimit();
        if (today != null && today.add(amount).compareTo(dailyLimit) > 0) {
            throw new BusinessException("超过单日提现上限 " + dailyLimit + " 元");
        }
        if (withdrawMapper.countActive(userId) > 0) {
            throw new BusinessException("已有进行中的提现申请，请等待处理");
        }
        UserAccountEntity account = null;
        if (dto.getAccountId() != null) {
            account = userAccountMapper.selectById(dto.getAccountId());
            if (account == null || !userId.equals(account.getUserId())) {
                throw new BusinessException("收款账户不存在");
            }
        }
        String accountName = account != null ? account.getAccountName() : dto.getAccountName();
        String accountNo = account != null ? account.getAccountNo() : dto.getAccount();
        String channel = account != null ? account.getChannel() : dto.getChannel();
        String qrUrl = account != null ? account.getQrUrl() : dto.getQrUrl();
        if (accountNo == null || accountNo.length() == 0) {
            throw new BusinessException("请先绑定收款账户");
        }
        BigDecimal fee = amount.multiply(configService.getWithdrawFeeRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal actual = amount.subtract(fee);
        int rows = walletMapper.freezeWithdraw(userId, amount);
        if (rows == 0) {
            throw new BusinessException("可用余额不足");
        }
        WithdrawEntity withdraw = new WithdrawEntity();
        withdraw.setUserId(userId);
        withdraw.setAmount(amount);
        withdraw.setFee(fee);
        withdraw.setActualAmount(actual);
        withdraw.setAccountName(accountName);
        withdraw.setAccount(accountNo);
        withdraw.setChannel(channel == null || channel.length() == 0 ? "ALIPAY" : channel);
        withdraw.setQrUrl(qrUrl);
        withdraw.setStatus(WithdrawStatus.PENDING.name());
        withdrawMapper.insert(withdraw);
        WalletEntity latest = walletMapper.selectByUserId(userId);
        insertFlow(userId, null, FlowType.WITHDRAW, amount.negate(),
                latest == null ? BigDecimal.ZERO : latest.getBalance(), "申请提现，手续费 " + fee + " 元");
        notificationService.send(userId, "WITHDRAW", "提现申请已提交",
                "提现 " + amount + " 元已提交，等待平台初审。", withdraw.getId());
        return toWithdrawVO(withdraw);
    }

    /**
     * 查询我的提现记录。
     *
     * @param userId 用户 ID
     * @param query  分页参数
     * @return 提现分页
     */
    @Override
    public PageResult<WithdrawVO> myWithdraws(Long userId, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = withdrawMapper.countPage(userId, null);
        List<WithdrawEntity> list = withdrawMapper.selectPage(userId, null, query.offset(), size);
        List<WithdrawVO> voList = new ArrayList<WithdrawVO>();
        for (WithdrawEntity withdraw : list) {
            voList.add(toWithdrawVO(withdraw));
        }
        return new PageResult<WithdrawVO>(total, voList, page, size);
    }

    /**
     * 订单支付冻结：余额转入冻结，并写入流水。
     *
     * @param userId  用户 ID
     * @param amount  冻结金额
     * @param orderId 订单 ID
     * @param remark  备注
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freeze(Long userId, BigDecimal amount, Long orderId, String remark) {
        int rows = walletMapper.freezeDeposit(userId, amount);
        if (rows == 0) {
            throw new BusinessException("可用余额不足，请先充值");
        }
        WalletEntity wallet = walletMapper.selectByUserId(userId);
        insertFlow(userId, orderId, FlowType.FREEZE, amount.negate(),
                wallet == null ? BigDecimal.ZERO : wallet.getBalance(), remark);
    }

    /**
     * 订单结算。
     *
     * <p>paySupplier=true：买家冻结总额扣除，押金退回买家，租金扣除佣金后结算给供方，佣金进入平台账号；
     * paySupplier=false：冻结总额全部退回买家。</p>
     *
     * @param order       订单
     * @param paySupplier 是否结算给供方
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleOrder(OrderEntity order, boolean paySupplier) {
        BigDecimal total = order.getTotalAmount();
        BigDecimal deposit = order.getDepositAmount() == null ? BigDecimal.ZERO : order.getDepositAmount();
        BigDecimal rent = order.getRentAmount();
        BigDecimal commission = order.getCommissionAmount() == null ? BigDecimal.ZERO : order.getCommissionAmount();

        boolean externalPay = "ALIPAY".equals(order.getPayType());
        if (!externalPay) {
            int rows = walletMapper.settleDeposit(order.getBuyerId(), total);
            if (rows == 0) {
                throw new BusinessException("买家冻结金额不足，无法结算");
            }
        }
        WalletEntity buyerWallet = walletMapper.selectByUserId(order.getBuyerId());
        BigDecimal buyerBalance = buyerWallet == null ? BigDecimal.ZERO : buyerWallet.getBalance();
        if (!paySupplier) {
            walletMapper.addBalance(order.getBuyerId(), total);
            insertFlow(order.getBuyerId(), order.getId(), FlowType.REFUND, total,
                    buyerBalance.add(total), "仲裁/退款：订单 " + order.getOrderNo());
            order.setStatus(OrderStatus.REFUNDED.name());
            order.setCompletedAt(LocalDateTime.now());
            orderMapper.update(order);
            return;
        }

        // 押金退回买家
        if (deposit.compareTo(BigDecimal.ZERO) > 0) {
            walletMapper.addBalance(order.getBuyerId(), deposit);
            insertFlow(order.getBuyerId(), order.getId(), FlowType.DEPOSIT_REFUND, deposit,
                    buyerBalance.add(deposit), "订单完成，押金退回");
        }
        // 租金扣除佣金后结算给供方
        BigDecimal supplierIncome = rent.subtract(commission);
        if (supplierIncome.compareTo(BigDecimal.ZERO) < 0) {
            supplierIncome = BigDecimal.ZERO;
        }
        walletMapper.addBalance(order.getSupplierId(), supplierIncome);
        WalletEntity supplierWallet = walletMapper.selectByUserId(order.getSupplierId());
        insertFlow(order.getSupplierId(), order.getId(), FlowType.INCOME, supplierIncome,
                supplierWallet == null ? BigDecimal.ZERO : supplierWallet.getBalance(), "订单结算收入");
        // 平台佣金
        if (commission.compareTo(BigDecimal.ZERO) > 0) {
            UserEntity admin = userMapper.selectByUsername("admin");
            if (admin != null) {
                walletMapper.addBalance(admin.getId(), commission);
                WalletEntity adminWallet = walletMapper.selectByUserId(admin.getId());
                insertFlow(admin.getId(), order.getId(), FlowType.COMMISSION, commission,
                        adminWallet == null ? BigDecimal.ZERO : adminWallet.getBalance(), "平台佣金");
            }
        }
        order.setStatus(OrderStatus.COMPLETED.name());
        order.setCompletedAt(LocalDateTime.now());
        orderMapper.update(order);
    }

    /**
     * 订单退款：把冻结金额退回买家。
     *
     * @param order 订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(OrderEntity order) {
        settleOrder(order, false);
    }

    /**
     * 模拟充值。
     *
     * @param userId 用户 ID
     * @param dto    充值参数
     * @return 充值记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RechargeEntity recharge(Long userId, RechargeDTO dto) {
        BigDecimal amount = dto.getAmount().setScale(2, RoundingMode.HALF_UP);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于 0");
        }
        WalletEntity wallet = walletMapper.selectByUserIdForUpdate(userId);
        if (wallet == null) {
            wallet = createWallet(userId);
        }
        String method = dto.getMethod() == null ? "ALIPAY" : dto.getMethod();
        RechargeEntity recharge = new RechargeEntity();
        recharge.setUserId(userId);
        recharge.setAmount(amount);
        recharge.setMethod(method);
        recharge.setRemarkCode(dto.getRemarkCode() == null || dto.getRemarkCode().length() == 0
                ? "CZ" + userId + System.currentTimeMillis() : dto.getRemarkCode());
        recharge.setScreenshot(dto.getScreenshot() == null ? "" : dto.getScreenshot());
        recharge.setStatus("PENDING");
        recharge.setRemark(dto.getRemark() == null ? "用户提交充值申请" : dto.getRemark());
        rechargeMapper.insert(recharge);
        notificationService.send(userId, "WITHDRAW", "充值申请已提交",
                "充值 " + amount + " 元已提交，等待管理员核对账单后入账。", recharge.getId());
        return recharge;
    }

    /**
     * 充值记录分页。
     *
     * @param userId 用户 ID
     * @param query  分页
     * @return 分页
     */
    @Override
    public PageResult<RechargeEntity> recharges(Long userId, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = rechargeMapper.countPage(userId);
        List<RechargeEntity> list = rechargeMapper.selectPage(userId, query.offset(), size);
        return new PageResult<RechargeEntity>(total, list, page, size);
    }

    /**
     * 我的收款账户。
     *
     * @param userId 用户 ID
     * @return 列表
     */
    @Override
    public List<UserAccountEntity> accounts(Long userId) {
        return userAccountMapper.selectByUser(userId);
    }

    /**
     * 新增/编辑收款账户。
     *
     * @param userId  用户 ID
     * @param account 账户
     * @return 账户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAccountEntity saveAccount(Long userId, UserAccountEntity account) {
        if (account.getAccountName() == null || account.getAccountName().length() == 0
                || account.getAccountNo() == null || account.getAccountNo().length() == 0) {
            throw new BusinessException("请填写收款人姓名和收款账号");
        }
        if (account.getChannel() == null || account.getChannel().length() == 0) {
            account.setChannel("ALIPAY");
        }
        if (account.getIsDefault() == null) {
            account.setIsDefault(0);
        }
        List<UserAccountEntity> exists = userAccountMapper.selectByUser(userId);
        if (account.getId() == null) {
            if (exists.isEmpty()) {
                account.setIsDefault(1);
            }
            account.setUserId(userId);
            if (account.getIsDefault() == 1) {
                userAccountMapper.clearDefault(userId);
            }
            userAccountMapper.insert(account);
        } else {
            UserAccountEntity old = userAccountMapper.selectById(account.getId());
            if (old == null || !userId.equals(old.getUserId())) {
                throw new BusinessException("收款账户不存在");
            }
            account.setUserId(userId);
            if (account.getIsDefault() == 1) {
                userAccountMapper.clearDefault(userId);
            }
            userAccountMapper.update(account);
        }
        return account;
    }

    /**
     * 删除收款账户。
     *
     * @param userId 用户 ID
     * @param id     账户 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAccount(Long userId, Long id) {
        UserAccountEntity account = userAccountMapper.selectById(id);
        if (account == null || !userId.equals(account.getUserId())) {
            throw new BusinessException("收款账户不存在");
        }
        userAccountMapper.delete(id, userId);
    }

    /**
     * 创建支付宝沙箱充值单。
     *
     * @param userId 用户 ID
     * @param dto    参数
     * @return 充值单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RechargeEntity createAlipayRecharge(Long userId, RechargeDTO dto) {
        if (!alipayService.isEnabled()) {
            throw new BusinessException("支付宝沙箱未配置：请填写 ALIPAY_APP_ID、ALIPAY_APP_PRIVATE_KEY、ALIPAY_PUBLIC_KEY、ALIPAY_NOTIFY_URL");
        }
        BigDecimal amount = dto.getAmount().setScale(2, RoundingMode.HALF_UP);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于 0");
        }
        RechargeEntity recharge = new RechargeEntity();
        recharge.setUserId(userId);
        recharge.setAmount(amount);
        recharge.setMethod("ALIPAY");
        recharge.setRemarkCode("CZ-" + userId + "-" + System.currentTimeMillis());
        recharge.setStatus("PENDING");
        recharge.setRemark("支付宝沙箱充值");
        rechargeMapper.insert(recharge);
        recharge.setPayUrl(alipayService.createPageUrl(recharge.getRemarkCode(), amount));
        return recharge;
    }

    /**
     * 支付宝异步回调入账。
     *
     * @param params 回调参数
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlipayNotify(Map<String, String> params) {
        if (!alipayService.verifyNotify(params)) {
            log.warn("支付宝回调验签失败");
            return false;
        }
        String tradeStatus = params.get("trade_status");
        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus)) {
            return true;
        }
        String outTradeNo = params.get("out_trade_no");
        RechargeEntity recharge = rechargeMapper.selectByRemarkCode(outTradeNo);
        if (recharge == null) {
            log.warn("支付宝回调找不到充值单：{}", outTradeNo);
            return false;
        }
        if (!recharge.getAmount().setScale(2, RoundingMode.HALF_UP)
                .equals(new BigDecimal(params.get("total_amount")).setScale(2, RoundingMode.HALF_UP))) {
            log.warn("支付宝回调金额不一致：{} vs {}", recharge.getAmount(), params.get("total_amount"));
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        int rows = rechargeMapper.markAlipayPaid(recharge.getId(), params.get("trade_no"), now);
        if (rows == 0) {
            return true;
        }
        walletMapper.addBalance(recharge.getUserId(), recharge.getAmount());
        WalletEntity wallet = walletMapper.selectByUserId(recharge.getUserId());
        insertFlow(recharge.getUserId(), null, FlowType.RECHARGE, recharge.getAmount(),
                wallet == null ? BigDecimal.ZERO : wallet.getBalance(), "支付宝沙箱充值到账");
        notificationService.send(recharge.getUserId(), "WITHDRAW", "充值已到账",
                "支付宝充值 " + recharge.getAmount() + " 元已到账。", recharge.getId());
        log.info("支付宝沙箱充值入账成功：{} {} 元", outTradeNo, recharge.getAmount());
        return true;
    }

    /**
     * 初始化钱包。
     *
     * @param userId 用户 ID
     * @return 钱包
     */
    private WalletEntity createWallet(Long userId) {
        WalletEntity wallet = new WalletEntity();
        wallet.setUserId(userId);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setFrozen(BigDecimal.ZERO);
        wallet.setDepositFrozen(BigDecimal.ZERO);
        wallet.setWithdrawFrozen(BigDecimal.ZERO);
        walletMapper.insert(wallet);
        return wallet;
    }

    /**
     * 写入资金流水。
     *
     * @param userId       用户 ID
     * @param orderId      订单 ID
     * @param type         流水类型
     * @param amount       变动金额
     * @param balanceAfter 变动后余额
     * @param remark       备注
     */
    private void insertFlow(Long userId, Long orderId, FlowType type, BigDecimal amount,
                            BigDecimal balanceAfter, String remark) {
        WalletFlowEntity flow = new WalletFlowEntity();
        flow.setUserId(userId);
        flow.setOrderId(orderId);
        flow.setType(type.name());
        flow.setAmount(amount);
        flow.setBalanceAfter(balanceAfter);
        flow.setRemark(remark);
        walletFlowMapper.insert(flow);
    }

    /**
     * 转换提现返回对象。
     *
     * @param withdraw 提现实体
     * @return 提现 VO
     */
    private WithdrawVO toWithdrawVO(WithdrawEntity withdraw) {
        WithdrawVO vo = new WithdrawVO();
        BeanUtils.copyProperties(withdraw, vo);
        vo.setStatusLabel(labelOfWithdraw(withdraw.getStatus()));
        UserEntity user = userMapper.selectById(withdraw.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
        }
        return vo;
    }

    /**
     * 获取流水类型中文名。
     *
     * @param type 类型
     * @return 中文名
     */
    private String labelOfFlow(String type) {
        try {
            return FlowType.valueOf(type).getLabel();
        } catch (Exception e) {
            return type;
        }
    }

    /**
     * 获取提现状态中文名。
     *
     * @param status 状态
     * @return 中文名
     */
    private String labelOfWithdraw(String status) {
        try {
            return WithdrawStatus.valueOf(status).getLabel();
        } catch (Exception e) {
            return status;
        }
    }
}
