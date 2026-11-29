package com.delta.rent.mapper;

import com.delta.rent.entity.ChatMemberEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单群成员 Mapper。
 */
@Mapper
public interface ChatMemberMapper {

    /**
     * 新增成员。
     *
     * @param member 成员
     * @return 影响行数
     */
    @Insert("INSERT IGNORE INTO t_chat_member (group_id, user_id, member_role) " +
            "VALUES (#{groupId}, #{userId}, #{memberRole})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatMemberEntity member);

    /**
     * 查询群成员。
     *
     * @param groupId 群 ID
     * @return 成员列表
     */
    @Select("SELECT cm.*, u.nickname FROM t_chat_member cm LEFT JOIN t_user u ON cm.user_id = u.id " +
            "WHERE cm.group_id = #{groupId} ORDER BY cm.id ASC")
    List<ChatMemberEntity> selectByGroup(@Param("groupId") Long groupId);

    /**
     * 查询用户是否在群内。
     *
     * @param groupId 群 ID
     * @param userId  用户 ID
     * @return 数量
     */
    @Select("SELECT COUNT(1) FROM t_chat_member WHERE group_id = #{groupId} AND user_id = #{userId}")
    int countMember(@Param("groupId") Long groupId, @Param("userId") Long userId);
}
