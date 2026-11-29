package com.delta.rent.mapper;

import com.delta.rent.entity.ChatGroupEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单群 Mapper。
 */
@Mapper
public interface ChatGroupMapper {

    /**
     * 新增群。
     *
     * @param group 群
     * @return 影响行数
     */
    @Insert("INSERT INTO t_chat_group (order_id, order_no, buyer_id, supplier_id, status) " +
            "VALUES (#{orderId}, #{orderNo}, #{buyerId}, #{supplierId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatGroupEntity group);

    /**
     * 按订单查询群。
     *
     * @param orderId 订单 ID
     * @return 群
     */
    @Select("SELECT cg.*, o.goods_title AS goods_title FROM t_chat_group cg " +
            "LEFT JOIN t_order o ON cg.order_id = o.id WHERE cg.order_id = #{orderId}")
    ChatGroupEntity selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 按主键查询群。
     *
     * @param id 群 ID
     * @return 群
     */
    @Select("SELECT * FROM t_chat_group WHERE id = #{id}")
    ChatGroupEntity selectById(@Param("id") Long id);

    /**
     * 按主键查询并加行锁。
     *
     * @param id 群 ID
     * @return 群
     */
    @Select("SELECT * FROM t_chat_group WHERE id = #{id} FOR UPDATE")
    ChatGroupEntity selectByIdForUpdate(@Param("id") Long id);

    /**
     * 更新群状态。
     *
     * @param id       群 ID
     * @param status   状态
     * @param reason   关闭原因
     * @param closedAt 关闭时间
     * @return 影响行数
     */
    @Update("<script>UPDATE t_chat_group SET status = #{status}, " +
            "<if test='reason != null'>close_reason = #{reason},</if> " +
            "<if test='closedAt != null'>closed_at = #{closedAt},</if> " +
            "<if test=\"status == 'ARBITRATION'\">reopened_at = NOW(),</if> " +
            "id = id WHERE id = #{id}</script>")
    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("reason") String reason, @Param("closedAt") LocalDateTime closedAt);

    /**
     * 管理端群列表。
     *
     * @param status 状态
     * @param offset 偏移
     * @param size   条数
     * @return 群列表
     */
    @Select("<script>SELECT cg.*, o.goods_title AS goods_title, " +
            "(SELECT COUNT(1) FROM t_chat_member cm WHERE cm.group_id = cg.id) AS member_count, " +
            "(SELECT content FROM t_chat_message msg WHERE msg.group_id = cg.id ORDER BY msg.id DESC LIMIT 1) AS last_message " +
            "FROM t_chat_group cg LEFT JOIN t_order o ON cg.order_id = o.id " +
            "<where><if test='status != null and status != \"\"'>cg.status = #{status}</if></where> " +
            "ORDER BY cg.id DESC LIMIT #{offset}, #{size}</script>")
    List<ChatGroupEntity> selectPage(@Param("status") String status, @Param("offset") int offset, @Param("size") int size);

    /**
     * 管理端群总数。
     *
     * @param status 状态
     * @return 总数
     */
    @Select("<script>SELECT COUNT(1) FROM t_chat_group " +
            "<where><if test='status != null and status != \"\"'>status = #{status}</if></where></script>")
    long countPage(@Param("status") String status);

    /**
     * 用户参与的群列表。
     *
     * @param userId 用户 ID
     * @return 群列表
     */
    @Select("SELECT cg.*, o.goods_title AS goods_title, " +
            "(SELECT COUNT(1) FROM t_chat_member cm WHERE cm.group_id = cg.id) AS member_count, " +
            "(SELECT content FROM t_chat_message msg WHERE msg.group_id = cg.id ORDER BY msg.id DESC LIMIT 1) AS last_message, " +
            "(SELECT COUNT(1) FROM t_chat_message m LEFT JOIN t_chat_read r ON r.group_id = m.group_id AND r.user_id = #{userId} " +
            " WHERE m.group_id = cg.id AND (m.sender_id IS NULL OR m.sender_id <> #{userId}) " +
            " AND (r.last_read_at IS NULL OR m.created_at > r.last_read_at)) AS unread_count " +
            "FROM t_chat_group cg JOIN t_chat_member cm ON cg.id = cm.group_id " +
            "LEFT JOIN t_order o ON cg.order_id = o.id " +
            "WHERE cm.user_id = #{userId} ORDER BY cg.id DESC")
    List<ChatGroupEntity> selectByUser(@Param("userId") Long userId);
}
