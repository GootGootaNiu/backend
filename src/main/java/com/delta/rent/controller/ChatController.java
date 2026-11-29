package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.ChatMessageDTO;
import com.delta.rent.entity.ChatGroupEntity;
import com.delta.rent.entity.ChatMessageEntity;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.ChatService;
import com.delta.rent.vo.ChatVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 订单群聊接口。
 */
@Api(tags = "08-订单群聊")
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    /** 群聊服务 */
    @Resource
    private ChatService chatService;

    /**
     * 进入订单群。
     *
     * @param orderId 订单 ID
     * @return 会话
     */
    @ApiOperation("进入订单群")
    @GetMapping("/order/{orderId}")
    public Result<ChatVO> orderChat(@PathVariable Long orderId) {
        return Result.ok(chatService.getByOrder(UserContext.requireUserId(),
                UserContext.requireRole(), orderId));
    }

    /**
     * 发送消息。
     *
     * @param orderId 订单 ID
     * @param dto     消息
     * @return 消息
     */
    @ApiOperation("发送订单群消息")
    @PostMapping("/order/{orderId}/send")
    public Result<ChatMessageEntity> send(@PathVariable Long orderId, @Valid @RequestBody ChatMessageDTO dto) {
        return Result.ok(chatService.send(UserContext.requireUserId(),
                UserContext.requireRole(), orderId, dto.getContent()));
    }

    /**
     * 我的订单群。
     *
     * @return 群列表
     */
    @ApiOperation("我的订单群")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @GetMapping("/my")
    public Result<List<ChatGroupEntity>> my() {
        return Result.ok(chatService.myGroups(UserContext.requireUserId()));
    }
}
