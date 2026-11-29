package com.delta.rent.mapper;

import com.delta.rent.entity.WalletEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 钱包 Mapper。
 *
 * <p>所有金额变更都使用 SQL 原子更新，避免并发下余额覆盖。</p>
 */
@Mapper
public interface WalletMapper {

    /**
     * 根据用户 ID 查询钱包。
     *
     * @param userId 用户 ID
     * @return 钱包
     */
    WalletEntity selectByUserId(@Param("userId") Long userId);

    /**
     * 根据用户 ID 查询钱包并加行锁。
     *
     * @param userId 用户 ID
     * @return 钱包
     */
    WalletEntity selectByUserIdForUpdate(@Param("userId") Long userId);

    /**
     * 新增钱包。
     *
     * @param t_wallet 钱包
     * @return 影响行数
     */
    int insert(WalletEntity t_wallet);

    /**
     * 冻结金额：可用余额减少，冻结金额增加。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数，0 表示余额不足
     */
    int freeze(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 增加可用余额。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int addBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 增加冻结金额。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int addFrozen(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 减少冻结金额。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int reduceFrozen(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 扣减可用余额。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数，0 表示余额不足
     */
    int deductBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 冻结金额退回可用余额。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int refundFrozen(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 订单押金冻结。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int freezeDeposit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 订单押金解冻/结算。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int settleDeposit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 提现冻结。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int freezeWithdraw(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 提现驳回释放。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int releaseWithdraw(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 提现打款核销。
     *
     * @param userId 用户 ID
     * @param amount 金额
     * @return 影响行数
     */
    int payWithdraw(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 删除用户钱包。
     *
     * @param userId 用户 ID
     * @return 影响行数
     */
    int deleteByUserId(@Param("userId") Long userId);
}
