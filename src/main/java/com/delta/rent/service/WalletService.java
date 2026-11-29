package com.delta.rent.service;

import com.delta.rent.common.PageResult;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.dto.RechargeDTO;
import com.delta.rent.dto.WithdrawDTO;
import com.delta.rent.entity.OrderEntity;
import com.delta.rent.entity.RechargeEntity;
import com.delta.rent.entity.UserAccountEntity;
import com.delta.rent.vo.WalletFlowVO;
import com.delta.rent.vo.WalletVO;
import com.delta.rent.vo.WithdrawVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包服务接口。
 */
public interface WalletService {

    /**
     * 查询用户钱包。
     *
     * @param userId 用户 ID
     * @return 钱包信息
     */
    WalletVO getWallet(Long userId);

    /**
     * 分页查询用户资金流水。
     *
     * @param userId 用户 ID
     * @param query  分页参数
     * @return 流水分页
     */
    PageResult<WalletFlowVO> flows(Long userId, PageQueryDTO query);

    /**
     * 申请提现。
     *
     * @param userId 用户 ID
     * @param dto    提现参数
     * @return 提现申请
     */
    WithdrawVO withdraw(Long userId, WithdrawDTO dto);

    /**
     * 查询我的提现记录。
     *
     * @param userId 用户 ID
     * @param query  分页参数
     * @return 提现分页
     */
    PageResult<WithdrawVO> myWithdraws(Long userId, PageQueryDTO query);

    /**
     * 订单支付冻结：余额转入冻结。
     *
     * @param userId  用户 ID
     * @param amount  冻结金额
     * @param orderId 订单 ID
     * @param remark  备注
     */
    void freeze(Long userId, BigDecimal amount, Long orderId, String remark);

    /**
     * 订单结算。
     *
     * @param order       订单
     * @param paySupplier true 结算给供方；false 全额退给买家
     */
    void settleOrder(OrderEntity order, boolean paySupplier);

    /**
     * 订单退款（冻结金额退回买家）。
     *
     * @param order 订单
     */
    void refundOrder(OrderEntity order);

    /**
     * 模拟充值：增加到可用余额并记录流水。
     *
     * @param userId 用户 ID
     * @param dto    充值参数
     * @return 充值记录
     */
    RechargeEntity recharge(Long userId, RechargeDTO dto);

    /**
     * 充值记录分页。
     *
     * @param userId 用户 ID
     * @param query  分页
     * @return 分页
     */
    PageResult<RechargeEntity> recharges(Long userId, PageQueryDTO query);

    /**
     * 我的收款账户。
     *
     * @param userId 用户 ID
     * @return 列表
     */
    List<UserAccountEntity> accounts(Long userId);

    /**
     * 新增/编辑收款账户。
     *
     * @param userId  用户 ID
     * @param account 账户
     * @return 账户
     */
    UserAccountEntity saveAccount(Long userId, UserAccountEntity account);

    /**
     * 删除收款账户。
     *
     * @param userId 用户 ID
     * @param id     账户 ID
     */
    void deleteAccount(Long userId, Long id);

    /**
     * 创建支付宝沙箱充值单并生成收银台地址。
     *
     * @param userId 用户 ID
     * @param dto    充值参数
     * @return 充值单（含 payUrl）
     */
    RechargeEntity createAlipayRecharge(Long userId, RechargeDTO dto);

    /**
     * 处理支付宝异步通知。
     *
     * @param params 通知参数
     * @return 是否处理成功
     */
    boolean handleAlipayNotify(java.util.Map<String, String> params);
}
