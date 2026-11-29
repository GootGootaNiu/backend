package com.delta.rent.service.impl;

import com.delta.rent.common.BusinessException;
import com.delta.rent.common.PageResult;
import com.delta.rent.dto.AdminUserDTO;
import com.delta.rent.dto.OrderQueryDTO;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.entity.UserEntity;
import com.delta.rent.entity.RechargeEntity;
import com.delta.rent.entity.WalletEntity;
import com.delta.rent.entity.WalletFlowEntity;
import com.delta.rent.entity.WithdrawEntity;
import com.delta.rent.enums.FlowType;
import com.delta.rent.enums.UserRole;
import com.delta.rent.enums.WithdrawStatus;
import com.delta.rent.mapper.AppealMapper;
import com.delta.rent.mapper.GoodsMapper;
import com.delta.rent.mapper.OrderMapper;
import com.delta.rent.mapper.RechargeMapper;
import com.delta.rent.mapper.UserMapper;
import com.delta.rent.mapper.WalletFlowMapper;
import com.delta.rent.mapper.WalletMapper;
import com.delta.rent.mapper.WithdrawMapper;
import com.delta.rent.service.AdminService;
import com.delta.rent.service.AuditLogService;
import com.delta.rent.service.NotificationService;
import com.delta.rent.service.OrderService;
import com.delta.rent.vo.DashboardVO;
import com.delta.rent.vo.OrderVO;
import com.delta.rent.vo.UserVO;
import com.delta.rent.vo.WithdrawVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 后台管理服务实现。
 */
@Service
public class AdminServiceImpl implements AdminService {

    /** 用户 Mapper */
    @Resource
    private UserMapper userMapper;

    /** 商品 Mapper */
    @Resource
    private GoodsMapper goodsMapper;

    /** 订单 Mapper */
    @Resource
    private OrderMapper orderMapper;

    /** 申诉 Mapper */
    @Resource
    private AppealMapper appealMapper;

    /** 提现 Mapper */
    @Resource
    private WithdrawMapper withdrawMapper;

    /** 充值 Mapper */
    @Resource
    private RechargeMapper rechargeMapper;

    /** 密码编码器 */
    @Resource
    private PasswordEncoder passwordEncoder;

    /** 钱包 Mapper */
    @Resource
    private WalletMapper walletMapper;

    /** 资金流水 Mapper */
    @Resource
    private WalletFlowMapper walletFlowMapper;

    /** 订单服务 */
    @Resource
    private OrderService orderService;

    /** 通知服务 */
    @Resource
    private NotificationService notificationService;

    /** 审计日志 */
    @Resource
    private AuditLogService auditLogService;

    /**
     * 数据看板。
     *
     * @return 看板数据
     */
    @Override
    public DashboardVO dashboard() {
        DashboardVO vo = new DashboardVO();
        vo.setUserCount(userMapper.countAll());
        vo.setGoodsCount(goodsMapper.countAll());
        vo.setOrderCount(orderMapper.countAll());
        vo.setPendingGoods(goodsMapper.countPage(null, null, "PENDING", null));
        vo.setPendingAppeals(appealMapper.countPending());
        vo.setPendingWithdraws(withdrawMapper.countPending());
        BigDecimal gmv = orderMapper.sumGmv();
        BigDecimal commission = orderMapper.sumCommission();
        vo.setGmv(gmv == null ? BigDecimal.ZERO : gmv);
        vo.setCommission(commission == null ? BigDecimal.ZERO : commission);
        return vo;
    }

    /**
     * 用户分页。
     *
     * @param keyword 关键词
     * @param role    角色
     * @param status  状态
     * @param query   分页
     * @return 用户分页
     */
    @Override
    public PageResult<UserVO> users(String keyword, String role, Integer status, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = userMapper.countPage(keyword, role, status);
        List<UserEntity> users = userMapper.selectPage(keyword, role, status, query.offset(), size);
        List<UserVO> list = new ArrayList<UserVO>();
        for (UserEntity user : users) {
            list.add(toUserVO(user));
        }
        return new PageResult<UserVO>(total, list, page, size);
    }

    /**
     * 封禁/解封用户。
     *
     * @param id     用户 ID
     * @param status 状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long id, Integer status) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(user.getUsername()) && status != null && status == 0) {
            throw new BusinessException("不能封禁超级管理员");
        }
        userMapper.updateStatus(id, status);
    }

    /**
     * 全部订单。
     *
     * @param query 查询参数
     * @return 订单分页
     */
    @Override
    public PageResult<OrderVO> orders(OrderQueryDTO query) {
        return orderService.adminOrders(query);
    }

    /**
     * 提现分页。
     *
     * @param status 状态
     * @param query  分页
     * @return 提现分页
     */
    @Override
    public PageResult<WithdrawVO> withdraws(String status, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = withdrawMapper.countPage(null, status);
        List<WithdrawEntity> withdraws = withdrawMapper.selectPage(null, status, query.offset(), size);
        List<WithdrawVO> list = new ArrayList<WithdrawVO>();
        for (WithdrawEntity withdraw : withdraws) {
            WithdrawVO vo = new WithdrawVO();
            BeanUtils.copyProperties(withdraw, vo);
            vo.setStatusLabel(labelOfWithdraw(withdraw.getStatus()));
            list.add(vo);
        }
        return new PageResult<WithdrawVO>(total, list, page, size);
    }

    /**
     * 审核提现：驳回时把金额退回用户余额。
     *
     * @param adminId 管理员 ID
     * @param id      提现 ID
     * @param pass    是否通过
     * @param remark  备注
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewWithdraw(Long adminId, Long id, boolean pass, String remark) {
        WithdrawEntity withdraw = withdrawMapper.selectById(id);
        if (withdraw == null) {
            throw new BusinessException("提现申请不存在");
        }
        if (!WithdrawStatus.PENDING.name().equals(withdraw.getStatus())) {
            throw new BusinessException("该提现申请不是待审核状态");
        }
        if (pass) {
            withdrawMapper.review(id, WithdrawStatus.REVIEWED.name(), adminId, remark, LocalDateTime.now());
            notificationService.send(withdraw.getUserId(), "WITHDRAW", "提现初审通过",
                    "提现 " + withdraw.getAmount() + " 元初审通过，等待财务打款。", id);
            auditLogService.record(adminId, "REVIEW_WITHDRAW", "WITHDRAW", id, "PENDING", "REVIEWED");
            return;
        }
        withdrawMapper.review(id, WithdrawStatus.REJECTED.name(), adminId, remark, LocalDateTime.now());
        walletMapper.releaseWithdraw(withdraw.getUserId(), withdraw.getAmount());
        WalletEntity wallet = walletMapper.selectByUserId(withdraw.getUserId());
        WalletFlowEntity flow = new WalletFlowEntity();
        flow.setUserId(withdraw.getUserId());
        flow.setOrderId(null);
        flow.setType(FlowType.WITHDRAW_REFUND.name());
        flow.setAmount(withdraw.getAmount());
        flow.setBalanceAfter(wallet == null ? BigDecimal.ZERO : wallet.getBalance());
        flow.setRemark("提现驳回退回");
        walletFlowMapper.insert(flow);
        notificationService.send(withdraw.getUserId(), "WITHDRAW", "提现被驳回",
                "提现 " + withdraw.getAmount() + " 元被驳回，金额已退回可用余额。原因：" + remark, id);
        auditLogService.record(adminId, "REJECT_WITHDRAW", "WITHDRAW", id, "PENDING", "REJECTED");
    }

    /**
     * 财务打款核销。
     *
     * @param adminId    管理员 ID
     * @param id         提现 ID
     * @param transferNo 转账单号
     * @param voucher    打款凭证
     * @param remark     备注
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payWithdraw(Long adminId, Long id, String transferNo, String voucher, String remark) {
        WithdrawEntity withdraw = withdrawMapper.selectById(id);
        if (withdraw == null) {
            throw new BusinessException("提现申请不存在");
        }
        if (!WithdrawStatus.REVIEWED.name().equals(withdraw.getStatus())) {
            throw new BusinessException("该提现申请不是待打款状态");
        }
        int rows = walletMapper.payWithdraw(withdraw.getUserId(), withdraw.getAmount());
        if (rows == 0) {
            throw new BusinessException("提现冻结金额不足");
        }
        withdrawMapper.pay(id, adminId, transferNo, voucher, remark, LocalDateTime.now());
        WalletEntity wallet = walletMapper.selectByUserId(withdraw.getUserId());
        WalletFlowEntity flow = new WalletFlowEntity();
        flow.setUserId(withdraw.getUserId());
        flow.setOrderId(null);
        flow.setType(FlowType.WITHDRAW_PAY.name());
        flow.setAmount(BigDecimal.ZERO);
        flow.setBalanceAfter(wallet == null ? BigDecimal.ZERO : wallet.getBalance());
        flow.setRemark("提现已打款，转账单号：" + transferNo);
        walletFlowMapper.insert(flow);
        notificationService.send(withdraw.getUserId(), "WITHDRAW", "提现已打款",
                "提现 " + withdraw.getAmount() + " 元已打款，实际到账 " + withdraw.getActualAmount() + " 元。", id);
        auditLogService.record(adminId, "PAY_WITHDRAW", "WITHDRAW", id, "REVIEWED", "APPROVED");
    }

    /**
     * 充值审核列表。
     *
     * @param status 状态
     * @param query  分页
     * @return 分页
     */
    @Override
    public PageResult<RechargeEntity> recharges(String status, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = rechargeMapper.countAdmin(status);
        List<RechargeEntity> list = rechargeMapper.selectAdminPage(status, query.offset(), size);
        return new PageResult<RechargeEntity>(total, list, page, size);
    }

    /**
     * 审核充值。
     *
     * @param adminId 管理员
     * @param id      充值 ID
     * @param pass    是否通过
     * @param reason  驳回原因
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewRecharge(Long adminId, Long id, boolean pass, String reason) {
        RechargeEntity recharge = rechargeMapper.selectById(id);
        if (recharge == null) {
            throw new BusinessException("充值申请不存在");
        }
        if (!"PENDING".equals(recharge.getStatus())) {
            throw new BusinessException("该充值申请已处理");
        }
        if (pass) {
            int rows = rechargeMapper.review(id, "APPROVED", adminId, "", LocalDateTime.now());
            if (rows == 0) {
                throw new BusinessException("该充值申请已处理");
            }
            walletMapper.addBalance(recharge.getUserId(), recharge.getAmount());
            WalletEntity wallet = walletMapper.selectByUserId(recharge.getUserId());
            WalletFlowEntity flow = new WalletFlowEntity();
            flow.setUserId(recharge.getUserId());
            flow.setType(FlowType.RECHARGE.name());
            flow.setAmount(recharge.getAmount());
            flow.setBalanceAfter(wallet == null ? BigDecimal.ZERO : wallet.getBalance());
            flow.setRemark("充值审核通过，备注码 " + recharge.getRemarkCode());
            walletFlowMapper.insert(flow);
            notificationService.send(recharge.getUserId(), "WITHDRAW", "充值已到账",
                    "充值 " + recharge.getAmount() + " 元审核通过，已到账。", id);
            auditLogService.record(adminId, "APPROVE_RECHARGE", "RECHARGE", id, "PENDING", "APPROVED");
            return;
        }
        rechargeMapper.review(id, "REJECTED", adminId, reason, LocalDateTime.now());
        notificationService.send(recharge.getUserId(), "WITHDRAW", "充值被驳回",
                "充值 " + recharge.getAmount() + " 元未通过审核，原因：" + reason, id);
        auditLogService.record(adminId, "REJECT_RECHARGE", "RECHARGE", id, "PENDING", "REJECTED");
    }

    /**
     * 新增用户。
     *
     * @param dto 参数
     * @return 用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO createUser(AdminUserDTO dto) {
        if (userMapper.selectByUsername(dto.getUsername()) != null) {
            throw new BusinessException("账号已存在");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            throw new BusinessException("密码至少 6 位");
        }
        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone() == null ? "" : dto.getPhone());
        user.setRole(dto.getRole() == null ? "BUYER" : dto.getRole());
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        user.setRealNameStatus(0);
        user.setAvatar(dto.getAvatar() == null ? "" : dto.getAvatar());
        userMapper.insert(user);
        WalletEntity wallet = new WalletEntity();
        wallet.setUserId(user.getId());
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setFrozen(BigDecimal.ZERO);
        wallet.setDepositFrozen(BigDecimal.ZERO);
        wallet.setWithdrawFrozen(BigDecimal.ZERO);
        walletMapper.insert(wallet);
        return toUserVO(user);
    }

    /**
     * 编辑用户。
     *
     * @param id  用户 ID
     * @param dto 参数
     * @return 用户
     */
    @Override
    public UserVO updateUser(Long id, AdminUserDTO dto) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole() == null ? user.getRole() : dto.getRole());
        user.setAvatar(dto.getAvatar() == null ? user.getAvatar() : dto.getAvatar());
        userMapper.update(user);
        if (dto.getStatus() != null) {
            userMapper.updateStatus(id, dto.getStatus());
            user.setStatus(dto.getStatus());
        }
        return toUserVO(user);
    }

    /**
     * 重置密码。
     *
     * @param id       用户 ID
     * @param password 新密码
     */
    @Override
    public void resetPassword(Long id, String password) {
        if (password == null || password.length() < 6) {
            throw new BusinessException("密码至少 6 位");
        }
        if (userMapper.selectById(id) == null) {
            throw new BusinessException("用户不存在");
        }
        userMapper.updatePassword(id, passwordEncoder.encode(password));
    }

    /**
     * 删除用户。
     *
     * @param id 用户 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不能删除超级管理员");
        }
        userMapper.delete(id);
        walletMapper.deleteByUserId(id);
    }

    /**
     * 用户实体转 VO。
     *
     * @param user 用户
     * @return 用户 VO
     */
    private UserVO toUserVO(UserEntity user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        try {
            vo.setRoleLabel(UserRole.valueOf(user.getRole()).getLabel());
        } catch (Exception e) {
            vo.setRoleLabel(user.getRole());
        }
        return vo;
    }

    /**
     * 提现状态中文名。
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
