package com.delta.rent.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 订单群已读记录 Mapper。
 */
@Mapper
public interface ChatReadMapper {

    /**
     * 标记已读。
     *
     * @param groupId 群 ID
     * @param userId  用户 ID
     * @return 影响行数
     */
    @Insert("INSERT INTO t_chat_read (group_id, user_id, last_read_at) VALUES (#{groupId}, #{userId}, NOW()) " +
            "ON DUPLICATE KEY UPDATE last_read_at = NOW()")
    int markRead(@Param("groupId") Long groupId, @Param("userId") Long userId);
}
