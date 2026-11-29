package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单群成员，对应表 t_chat_member。
 */
@Data
public class ChatMemberEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 群 ID */
    private Long groupId;

    /** 用户 ID */
    private Long userId;

    /** 成员角色：BUYER/SUPPLIER/ADMIN/CS */
    private String memberRole;

    /** 加入时间 */
    private LocalDateTime joinedAt;

    /** 昵称（关联字段） */
    private String nickname;
}
