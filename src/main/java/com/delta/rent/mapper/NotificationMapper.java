package com.delta.rent.mapper;

import com.delta.rent.entity.NotificationEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 站内通知 Mapper。
 */
@Mapper
public interface NotificationMapper {

    /**
     * 新增通知。
     *
     * @param t_notification 通知
     * @return 影响行数
     */
    @Insert("INSERT INTO t_notification (user_id, type, title, content, biz_id) " +
            "VALUES (#{userId}, #{type}, #{title}, #{content}, #{bizId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NotificationEntity t_notification);

    /**
     * 通知分页。
     *
     * @param userId 用户 ID
     * @param offset 偏移
     * @param size   条数
     * @return 通知列表
     */
    @Select("SELECT * FROM t_notification WHERE user_id = #{userId} ORDER BY id DESC LIMIT #{offset}, #{size}")
    List<NotificationEntity> selectPage(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    /**
     * 通知总数。
     *
     * @param userId 用户 ID
     * @return 总数
     */
    @Select("SELECT COUNT(1) FROM t_notification WHERE user_id = #{userId}")
    long countPage(@Param("userId") Long userId);

    /**
     * 未读数量。
     *
     * @param userId 用户 ID
     * @return 数量
     */
    @Select("SELECT COUNT(1) FROM t_notification WHERE user_id = #{userId} AND is_read = 0")
    long countUnread(@Param("userId") Long userId);

    /**
     * 标记单条已读。
     *
     * @param userId 用户 ID
     * @param id     通知 ID
     * @return 影响行数
     */
    @Update("UPDATE t_notification SET is_read = 1 WHERE id = #{id} AND user_id = #{userId}")
    int markRead(@Param("userId") Long userId, @Param("id") Long id);

    /**
     * 全部标记已读。
     *
     * @param userId 用户 ID
     * @return 影响行数
     */
    @Update("UPDATE t_notification SET is_read = 1 WHERE user_id = #{userId} AND is_read = 0")
    int markAllRead(@Param("userId") Long userId);
}
