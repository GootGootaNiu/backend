package com.delta.rent.mapper;

import com.delta.rent.entity.WithdrawEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 提现申请 Mapper。
 */
@Mapper
public interface WithdrawMapper {

    /**
     * 新增提现申请。
     *
     * @param t_withdraw 提现申请
     * @return 影响行数
     */
    int insert(WithdrawEntity t_withdraw);

    /**
     * 根据主键查询提现申请。
     *
     * @param id 提现 ID
     * @return 提现申请
     */
    WithdrawEntity selectById(@Param("id") Long id);

    /**
     * 分页查询提现申请。
     *
     * @param userId 用户 ID，可为空
     * @param status 状态，可为空
     * @param offset 偏移量
     * @param size   每页条数
     * @return 提现列表
     */
    List<WithdrawEntity> selectPage(@Param("userId") Long userId,
                              @Param("status") String status,
                              @Param("offset") int offset,
                              @Param("size") int size);

    /**
     * 统计提现分页总数。
     *
     * @param userId 用户 ID
     * @param status 状态
     * @return 总数
     */
    long countPage(@Param("userId") Long userId, @Param("status") String status);

    /**
     * 统计待审核提现数。
     *
     * @return 数量
     */
    long countPending();

    /**
     * 统计用户今日已申请的提现金额。
     *
     * @param userId 用户 ID
     * @return 今日提现总额
     */
    java.math.BigDecimal sumToday(@Param("userId") Long userId);

    /**
     * 初审提现。
     *
     * @param id       提现 ID
     * @param status   状态
     * @param adminId  管理员 ID
     * @param remark   备注
     * @param reviewAt 初审时间
     * @return 影响行数
     */
    int review(@Param("id") Long id,
               @Param("status") String status,
               @Param("adminId") Long adminId,
               @Param("remark") String remark,
               @Param("reviewAt") LocalDateTime reviewAt);

    /**
     * 财务打款。
     *
     * @param id         提现 ID
     * @param adminId    财务 ID
     * @param transferNo 转账单号
     * @param voucher    凭证
     * @param remark     备注
     * @param payAt      打款时间
     * @return 影响行数
     */
    int pay(@Param("id") Long id,
            @Param("adminId") Long adminId,
            @Param("transferNo") String transferNo,
            @Param("voucher") String voucher,
            @Param("remark") String remark,
            @Param("payAt") LocalDateTime payAt);

    /**
     * 用户进行中的提现单数量。
     *
     * @param userId 用户 ID
     * @return 数量
     */
    long countActive(@Param("userId") Long userId);
}
