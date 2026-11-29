package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.PageResult;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.ChatAddMemberDTO;
import com.delta.rent.dto.GoodsCreateDTO;
import com.delta.rent.entity.AuditLogEntity;
import com.delta.rent.entity.ChatGroupEntity;
import com.delta.rent.entity.ChatMessageEntity;
import com.delta.rent.entity.TagEntity;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.AuditLogService;
import com.delta.rent.service.ChatService;
import com.delta.rent.service.GoodsService;
import com.delta.rent.service.TagService;
import com.delta.rent.vo.GoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 管理端扩展接口：商品发布/冻结/强制下架、标签、订单群、审计日志。
 */
@Api(tags = "11-管理端扩展")
@RequireRole(UserRole.ADMIN)
@RestController
@RequestMapping("/api/admin")
public class AdminExtraController {

    /** 商品服务 */
    @Resource
    private GoodsService goodsService;

    /** 标签服务 */
    @Resource
    private TagService tagService;

    /** 群聊服务 */
    @Resource
    private ChatService chatService;

    /** 审计日志 */
    @Resource
    private AuditLogService auditLogService;

    /**
     * 管理员发布商品。
     *
     * @param dto 商品参数
     * @return 商品
     */
    @ApiOperation("管理员发布商品")
    @PostMapping("/goods")
    public Result<GoodsVO> createGoods(@Valid @RequestBody GoodsCreateDTO dto) {
        return Result.ok(goodsService.adminCreate(UserContext.requireUserId(), dto));
    }

    /**
     * 冻结商品。
     *
     * @param id 商品 ID
     * @return 操作结果
     */
    @ApiOperation("冻结商品")
    @PostMapping("/goods/{id}/freeze")
    public Result<Void> freeze(@PathVariable Long id) {
        goodsService.freeze(UserContext.requireUserId(), id);
        return Result.ok();
    }

    /**
     * 强制下架商品。
     *
     * @param id 商品 ID
     * @return 操作结果
     */
    @ApiOperation("强制下架商品")
    @PostMapping("/goods/{id}/force-off")
    public Result<Void> forceOff(@PathVariable Long id) {
        goodsService.forceOff(UserContext.requireUserId(), id);
        return Result.ok();
    }

    /**
     * 全部标签。
     *
     * @return 标签列表
     */
    @ApiOperation("全部标签")
    @GetMapping("/tags")
    public Result<List<TagEntity>> tags() {
        return Result.ok(tagService.list(null));
    }

    /**
     * 新增标签。
     *
     * @param tag 标签
     * @return 标签
     */
    @ApiOperation("新增标签")
    @PostMapping("/tags")
    public Result<TagEntity> createTag(@RequestBody TagEntity tag) {
        return Result.ok(tagService.create(tag));
    }

    /**
     * 编辑标签。
     *
     * @param id  标签 ID
     * @param tag 标签
     * @return 操作结果
     */
    @ApiOperation("编辑标签")
    @PutMapping("/tags/{id}")
    public Result<Void> updateTag(@PathVariable Long id, @RequestBody TagEntity tag) {
        tagService.update(id, tag);
        return Result.ok();
    }

    /**
     * 删除标签。
     *
     * @param id 标签 ID
     * @return 操作结果
     */
    @ApiOperation("删除标签")
    @PostMapping("/tags/{id}/delete")
    public Result<Void> deleteTag(@PathVariable Long id) {
        tagService.delete(id);
        return Result.ok();
    }

    /**
     * 订单群列表。
     *
     * @param status 状态
     * @param page   页码
     * @param size   条数
     * @return 分页
     */
    @ApiOperation("订单群列表")
    @GetMapping("/chat/groups")
    public Result<PageResult<ChatGroupEntity>> groups(@RequestParam(required = false) String status,
                                                @RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(chatService.adminGroups(status, page, size));
    }

    /**
     * 查看群消息。
     *
     * @param id 群 ID
     * @return 消息列表
     */
    @ApiOperation("查看群消息")
    @GetMapping("/chat/groups/{id}/messages")
    public Result<List<ChatMessageEntity>> messages(@PathVariable Long id) {
        return Result.ok(chatService.adminMessages(id));
    }

    /**
     * 关闭群。
     *
     * @param id     群 ID
     * @param reason 原因
     * @return 操作结果
     */
    @ApiOperation("关闭订单群")
    @PostMapping("/chat/groups/{id}/close")
    public Result<Void> closeGroup(@PathVariable Long id,
                                   @RequestParam(required = false) String reason) {
        chatService.close(UserContext.requireUserId(), id, reason == null ? "管理员关闭" : reason);
        return Result.ok();
    }

    /**
     * 重新开启群。
     *
     * @param id     群 ID
     * @param reason 原因
     * @return 操作结果
     */
    @ApiOperation("重新开启订单群")
    @PostMapping("/chat/groups/{id}/reopen")
    public Result<Void> reopenGroup(@PathVariable Long id,
                                    @RequestParam(required = false) String reason) {
        chatService.reopen(UserContext.requireUserId(), id, reason == null ? "附议仲裁" : reason);
        return Result.ok();
    }

    /**
     * 拉管理员/客服进群。
     *
     * @param id  群 ID
     * @param dto 目标用户
     * @return 操作结果
     */
    @ApiOperation("拉人进群")
    @PostMapping("/chat/groups/{id}/members")
    public Result<Void> addMember(@PathVariable Long id, @Valid @RequestBody ChatAddMemberDTO dto) {
        chatService.addMember(UserContext.requireUserId(), id, dto.getUserId());
        return Result.ok();
    }

    /**
     * 审计日志。
     *
     * @param page 页码
     * @param size 条数
     * @return 分页
     */
    @ApiOperation("审计日志")
    @GetMapping("/audit-logs")
    public Result<PageResult<AuditLogEntity>> auditLogs(@RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(auditLogService.page(page, size));
    }
}
