package com.delta.rent.service;

import com.delta.rent.common.PageResult;
import com.delta.rent.dto.OrderQueryDTO;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.dto.AdminUserDTO;
import com.delta.rent.entity.RechargeEntity;
import com.delta.rent.vo.DashboardVO;
import com.delta.rent.vo.OrderVO;
import com.delta.rent.vo.UserVO;
import com.delta.rent.vo.WithdrawVO;

/**
 * 后台管理服务接口。
 */
public interface AdminService {

    /**
     * 数据看板。
     *
     * @return 看板数据
     */
    DashboardVO dashboard();

    /**
     * 用户列表。
     *
     * @param keyword 关键词
     * @param role    角色
     * @param status  状态
     * @param query   分页
     * @return 用户分页
     */
    PageResult<UserVO> users(String keyword, String role, Integer status, PageQueryDTO query);

    /**
     * 封禁/解封用户。
     *
     * @param id     用户 ID
     * @param status 状态
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 全部订单。
     *
     * @param query 查询参数
     * @return 订单分页
     */
    PageResult<OrderVO> orders(OrderQueryDTO query);

    /**
     * 提现列表。
     *
     * @param status 状态
     * @param query  分页
     * @return 提现分页
     */
    PageResult<WithdrawVO> withdraws(String status, PageQueryDTO query);

    /**
     * 提现初审。
     *
     * @param adminId 管理员 ID
     * @param id      提现 ID
     * @param pass    是否通过
     * @param remark  备注
     */
    void reviewWithdraw(Long adminId, Long id, boolean pass, String remark);

    /**
     * 财务打款核销。
     *
     * @param adminId    管理员 ID
     * @param id         提现 ID
     * @param transferNo 转账单号
     * @param voucher    打款凭证
     * @param remark     备注
     */
    void payWithdraw(Long adminId, Long id, String transferNo, String voucher, String remark);

    /**
     * 充值审核列表。
     *
     * @param status 状态
     * @param query  分页
     * @return 充值分页
     */
    PageResult<RechargeEntity> recharges(String status, PageQueryDTO query);

    /**
     * 审核充值：通过后入账，驳回不入账。
     *
     * @param adminId 管理员
     * @param id      充值 ID
     * @param pass    是否通过
     * @param reason  驳回原因
     */
    void reviewRecharge(Long adminId, Long id, boolean pass, String reason);

    /**
     * 新增用户。
     *
     * @param dto 用户参数
     * @return 用户
     */
    UserVO createUser(AdminUserDTO dto);

    /**
     * 编辑用户。
     *
     * @param id  用户 ID
     * @param dto 用户参数
     * @return 用户
     */
    UserVO updateUser(Long id, AdminUserDTO dto);

    /**
     * 重置密码。
     *
     * @param id       用户 ID
     * @param password 新密码
     */
    void resetPassword(Long id, String password);

    /**
     * 删除用户。
     *
     * @param id 用户 ID
     */
    void deleteUser(Long id);
}
