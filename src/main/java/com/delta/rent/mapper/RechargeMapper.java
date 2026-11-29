package com.delta.rent.mapper;

import com.delta.rent.entity.RechargeEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 充值记录 Mapper。
 */
@Mapper
public interface RechargeMapper {

    /**
     * 新增充值申请。
     *
     * @param recharge 充值记录
     * @return 影响行数
     */
    @Insert("INSERT INTO t_recharge (user_id, amount, method, remark_code, screenshot, status, remark) " +
            "VALUES (#{userId}, #{amount}, #{method}, #{remarkCode}, #{screenshot}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RechargeEntity recharge);

    /**
     * 用户充值记录。
     *
     * @param userId 用户 ID
     * @param offset 偏移
     * @param size   条数
     * @return 列表
     */
    @Select("SELECT * FROM t_recharge WHERE user_id = #{userId} ORDER BY id DESC LIMIT #{offset}, #{size}")
    List<RechargeEntity> selectPage(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    /**
     * 充值记录总数。
     *
     * @param userId 用户 ID
     * @return 总数
     */
    @Select("SELECT COUNT(1) FROM t_recharge WHERE user_id = #{userId}")
    long countPage(@Param("userId") Long userId);

    /**
     * 管理端充值记录。
     *
     * @param status 状态，可空
     * @param offset 偏移
     * @param size   条数
     * @return 列表
     */
    @Select("<script>SELECT r.*, u.nickname AS user_name FROM t_recharge r LEFT JOIN t_user u ON r.user_id = u.id " +
            "<where><if test='status != null and status != \"\"'>r.status = #{status}</if></where> " +
            "ORDER BY r.id DESC LIMIT #{offset}, #{size}</script>")
    List<RechargeEntity> selectAdminPage(@Param("status") String status, @Param("offset") int offset, @Param("size") int size);

    /**
     * 管理端充值总数。
     *
     * @param status 状态，可空
     * @return 总数
     */
    @Select("<script>SELECT COUNT(1) FROM t_recharge <where><if test='status != null and status != \"\"'>status = #{status}</if></where></script>")
    long countAdmin(@Param("status") String status);

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 充值记录
     */
    @Select("SELECT * FROM t_recharge WHERE id = #{id}")
    RechargeEntity selectById(@Param("id") Long id);

    /**
     * 按充值单号查询。
     *
     * @param remarkCode 充值单号
     * @return 充值记录
     */
    @Select("SELECT * FROM t_recharge WHERE remark_code = #{remarkCode} LIMIT 1")
    RechargeEntity selectByRemarkCode(@Param("remarkCode") String remarkCode);

    /**
     * 支付宝回调入账标记。
     *
     * @param id      主键
     * @param tradeNo 支付宝交易号
     * @param notifyAt 回调时间
     * @return 影响行数
     */
    @Update("UPDATE t_recharge SET status = 'APPROVED', alipay_trade_no = #{tradeNo}, " +
            "notify_time = #{notifyAt}, review_at = #{notifyAt} WHERE id = #{id} AND status = 'PENDING'")
    int markAlipayPaid(@Param("id") Long id, @Param("tradeNo") String tradeNo,
                       @Param("notifyAt") LocalDateTime notifyAt);

    /**
     * 审核充值。
     *
     * @param id       主键
     * @param status   状态
     * @param adminId  管理员
     * @param reason   驳回原因
     * @param reviewAt 时间
     * @return 影响行数
     */
    @Update("UPDATE t_recharge SET status = #{status}, review_admin_id = #{adminId}, " +
            "reject_reason = #{reason}, review_at = #{reviewAt} WHERE id = #{id} AND status = 'PENDING'")
    int review(@Param("id") Long id,
               @Param("status") String status,
               @Param("adminId") Long adminId,
               @Param("reason") String reason,
               @Param("reviewAt") LocalDateTime reviewAt);

    /**
     * 待审核充值数量。
     *
     * @return 数量
     */
    @Select("SELECT COUNT(1) FROM t_recharge WHERE status = 'PENDING'")
    long countPending();
}
