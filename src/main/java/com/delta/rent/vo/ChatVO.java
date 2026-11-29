package com.delta.rent.vo;

import com.delta.rent.entity.ChatGroupEntity;
import com.delta.rent.entity.ChatMemberEntity;
import com.delta.rent.entity.ChatMessageEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 订单群会话返回对象。
 */
@Data
public class ChatVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 群信息 */
    private ChatGroupEntity group;

    /** 群成员 */
    private List<ChatMemberEntity> members;

    /** 消息列表 */
    private List<ChatMessageEntity> messages;

    /** 当前用户是否可发言 */
    private boolean canSend;

    /** 当前用户角色 */
    private String currentRole;
}
