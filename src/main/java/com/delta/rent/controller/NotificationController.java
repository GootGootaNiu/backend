package com.delta.rent.controller;

import com.delta.rent.common.PageResult;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.entity.NotificationEntity;
import com.delta.rent.mapper.NotificationMapper;
import com.delta.rent.service.NotificationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 站内通知接口。
 */
@Api(tags = "09-站内通知")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    /** 通知服务 */
    @Resource
    private NotificationService notificationService;

    /** 通知 Mapper */
    @Resource
    private NotificationMapper notificationMapper;

    /**
     * 通知分页。
     *
     * @param page 页码
     * @param size 条数
     * @return 分页
     */
    @ApiOperation("通知列表")
    @GetMapping
    public Result<PageResult<NotificationEntity>> page(@RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(notificationService.page(UserContext.requireUserId(), page, size));
    }

    /**
     * 未读数量。
     *
     * @return 数量
     */
    @ApiOperation("未读数量")
    @GetMapping("/unread-count")
    public Result<Long> unread() {
        return Result.ok(notificationService.unread(UserContext.requireUserId()));
    }

    /**
     * 标记单条已读。
     *
     *
     * @param id 通知 ID
     * @return 操作结果
     */
    @ApiOperation("标记已读")
    @PostMapping("/{id}/read")
    public Result<Void> read(@PathVariable Long id) {
        notificationMapper.markRead(UserContext.requireUserId(), id);
        return Result.ok();
    }

    /**
     * 全部已读。
     *
     * @return 操作结果
     */
    @ApiOperation("全部已读")
    @PostMapping("/read-all")
    public Result<Void> readAll() {
        notificationMapper.markAllRead(UserContext.requireUserId());
        return Result.ok();
    }
}
