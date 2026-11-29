package com.delta.rent.mapper;

import com.delta.rent.entity.ChatMessageEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单群消息 Mapper。
 */
@Mapper
public interface ChatMessageMapper {

    /**
     * 新增消息。
     *
     * @param message 消息
     * @return 影响行数
     */
    @Insert("INSERT INTO t_chat_message (group_id, sender_id, sender_role, msg_type, content) " +
            "VALUES (#{groupId}, #{senderId}, #{senderRole}, #{msgType}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatMessageEntity message);

    /**
     * 查询群消息，SQL 层只取最近 200 条，前端按时间正序展示。
     *
     * @param groupId 群 ID
     * @return 消息列表
     */
    @Select("SELECT m.*, u.nickname AS sender_name FROM t_chat_message m " +
            "LEFT JOIN t_user u ON m.sender_id = u.id " +
            "WHERE m.group_id = #{groupId} ORDER BY m.id ASC LIMIT 200")
    List<ChatMessageEntity> selectByGroup(@Param("groupId") Long groupId);

    /**
     * 查询群最新一条消息。
     *
     * @param groupId 群 ID
     * @return 消息
     */
    @Select("SELECT * FROM t_chat_message WHERE group_id = #{groupId} ORDER BY id DESC LIMIT 1")
    ChatMessageEntity selectLast(@Param("groupId") Long groupId);
}
