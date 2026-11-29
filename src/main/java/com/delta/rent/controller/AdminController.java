package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.PageResult;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.AppealHandleDTO;
import com.delta.rent.dto.AppealQueryDTO;
import com.delta.rent.dto.AdminUserDTO;
import com.delta.rent.dto.ConfigUpdateDTO;
import com.delta.rent.dto.GoodsAuditDTO;
import com.delta.rent.dto.OrderQueryDTO;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.dto.UserStatusDTO;
import com.delta.rent.dto.WithdrawPayDTO;
import com.delta.rent.entity.RechargeEntity;
import com.delta.rent.entity.SysConfigEntity;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.AdminService;
import com.delta.rent.service.AppealService;
import com.delta.rent.service.ConfigService;
import com.delta.rent.service.GoodsService;
import com.delta.rent.service.OrderService;
import com.delta.rent.service.WalletService;
import com.delta.rent.vo.AppealVO;
import com.delta.rent.vo.DashboardVO;
import com.delta.rent.vo.GoodsVO;
import com.delta.rent.vo.OrderVO;
import com.delta.rent.vo.UserVO;
import com.delta.rent.vo.WalletVO;
import com.delta.rent.vo.WithdrawVO;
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
 * 后台管理接口。
 *
 * <p>整个 Controller 只允许 ADMIN 访问，方法级仍保留业务注释方便维护。</p>
 */
@Api(tags = "06-后台管理")
@RequireRole(UserRole.ADMIN)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    /** 后台管理服务 */
    @Resource
    private AdminService adminService;

    /** 钱包服务 */
    @Resource
    private WalletService walletService;

    /** 商品服务 */
    @Resource
    private GoodsService goodsService;

    /** 申诉服务 */
    @Resource
    private AppealService appealService;

    /** 订单服务 */
    @Resource
    private OrderService orderService;

    /** 配置服务 */
    @Resource
    private ConfigService configService;

    /**
     * 数据看板。
     *
     * @return 看板数据
     */
    @ApiOperation("数据看板")
    @GetMapping("/dashboard")
    public Result<DashboardVO> dashboard() {
        return Result.ok(adminService.dashboard());
    }

    /**
     * 用户列表。
     *
     * @param keyword 关键词
     * @param role    角色
     * @param status  状态
     * @param page    页码
     * @param size    每页条数
     * @return 用户分页
     */
    @ApiOperation("用户列表")
    @GetMapping("/users")
    public Result<PageResult<UserVO>> users(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String role,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size) {
        PageQueryDTO query = new PageQueryDTO();
        query.setPage(page);
        query.setSize(size);
        return Result.ok(adminService.users(keyword, role, status, query));
    }

    /**
     * 封禁/解封用户。
     *
     * @param id  用户 ID
     * @param dto 状态参数
     * @return 操作结果
     */
    @ApiOperation("封禁/解封用户")
    @PostMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @Valid @RequestBody UserStatusDTO dto) {
        adminService.updateUserStatus(id, dto.getStatus());
        return Result.ok();
    }

    /**
     * 新增用户。
     *
     * @param dto 参数
     * @return 用户
     */
    @ApiOperation("新增用户")
    @PostMapping("/users")
    public Result<UserVO> createUser(@Valid @RequestBody AdminUserDTO dto) {
        return Result.ok(adminService.createUser(dto));
    }

    /**
     * 编辑用户。
     *
     * @param id  用户 ID
     * @param dto 参数
     * @return 用户
     */
    @ApiOperation("编辑用户")
    @PutMapping("/users/{id}")
    public Result<UserVO> updateUser(@PathVariable Long id, @RequestBody AdminUserDTO dto) {
        return Result.ok(adminService.updateUser(id, dto));
    }

    /**
     * 重置密码。
     *
     * @param id       用户 ID
     * @param password 新密码
     * @return 操作结果
     */
    @ApiOperation("重置密码")
    @PostMapping("/users/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String password) {
        adminService.resetPassword(id, password);
        return Result.ok();
    }

    /**
     * 删除用户。
     *
     * @param id 用户 ID
     * @return 操作结果
     */
    @ApiOperation("删除用户")
    @PostMapping("/users/{id}/delete")
    public Result<Void> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return Result.ok();
    }

    /**
     * 查看用户钱包。
     *
     * @param id 用户 ID
     * @return 钱包
     */
    @ApiOperation("用户钱包")
    @GetMapping("/users/{id}/wallet")
    public Result<WalletVO> userWallet(@PathVariable Long id) {
        return Result.ok(walletService.getWallet(id));
    }

    /**
     * 全部订单。
     *
     * @param query 查询参数
     * @return 订单分页
     */
    @ApiOperation("全部订单")
    @GetMapping("/orders")
    public Result<PageResult<OrderVO>> orders(OrderQueryDTO query) {
        return Result.ok(adminService.orders(query));
    }

    /**
     * 订单详情（管理员）。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @ApiOperation("订单详情")
    @GetMapping("/orders/{id}")
    public Result<OrderVO> orderDetail(@PathVariable Long id) {
        return Result.ok(orderService.detail(UserContext.requireUserId(), "ADMIN", id));
    }

    /**
     * 商品审核列表。
     *
     * @param status  状态
     * @param keyword 关键词
     * @param page    页码
     * @param size    每页条数
     * @return 商品分页
     */
    @ApiOperation("商品审核列表")
    @GetMapping("/goods")
    public Result<PageResult<GoodsVO>> goods(@RequestParam(required = false) String status,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer size) {
        PageQueryDTO query = new PageQueryDTO();
        query.setPage(page);
        query.setSize(size);
        return Result.ok(goodsService.adminList(status, keyword, query));
    }

    /**
     * 审核商品。
     *
     * @param id  商品 ID
     * @param dto 审核参数
     * @return 操作结果
     */
    @ApiOperation("审核商品")
    @PostMapping("/goods/{id}/audit")
    public Result<Void> auditGoods(@PathVariable Long id, @Valid @RequestBody GoodsAuditDTO dto) {
        goodsService.audit(id, dto);
        return Result.ok();
    }

    /**
     * 设置商品置顶权重。
     *
     * @param id     商品 ID
     * @param weight 权重
     * @return 操作结果
     */
    @ApiOperation("设置置顶权重")
    @PostMapping("/goods/{id}/top")
    public Result<Void> topGoods(@PathVariable Long id, @RequestParam Integer weight) {
        goodsService.top(id, weight);
        return Result.ok();
    }

    /**
     * 申诉列表。
     *
     * @param query 查询参数
     * @return 申诉分页
     */
    @ApiOperation("申诉列表")
    @GetMapping("/appeals")
    public Result<PageResult<AppealVO>> appeals(AppealQueryDTO query) {
        return Result.ok(appealService.adminAppeals(query));
    }

    /**
     * 仲裁申诉。
     *
     * @param id  申诉 ID
     * @param dto 仲裁参数
     * @return 操作结果
     */
    @ApiOperation("仲裁申诉")
    @PostMapping("/appeals/{id}/handle")
    public Result<Void> handleAppeal(@PathVariable Long id, @Valid @RequestBody AppealHandleDTO dto) {
        appealService.handle(UserContext.requireUserId(), id, dto);
        return Result.ok();
    }

    /**
     * 提现列表。
     *
     * @param status 状态
     * @param page   页码
     * @param size   每页条数
     * @return 提现分页
     */
    @ApiOperation("提现列表")
    @GetMapping("/withdraws")
    public Result<PageResult<WithdrawVO>> withdraws(@RequestParam(required = false) String status,
                                                    @RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "10") Integer size) {
        PageQueryDTO query = new PageQueryDTO();
        query.setPage(page);
        query.setSize(size);
        return Result.ok(adminService.withdraws(status, query));
    }

    /**
     * 审核提现。
     *
     * @param id     提现 ID
     * @param pass   是否通过
     * @param remark 备注
     * @return 操作结果
     */
    @ApiOperation("审核提现")
    @PostMapping("/withdraws/{id}/handle")
    public Result<Void> handleWithdraw(@PathVariable Long id,
                                       @RequestParam boolean pass,
                                       @RequestParam(required = false) String remark) {
        adminService.reviewWithdraw(UserContext.requireUserId(), id, pass, remark);
        return Result.ok();
    }

    /**
     * 财务打款核销。
     *
     * @param id  提现 ID
     * @param dto 打款参数
     * @return 操作结果
     */
    @ApiOperation("提现打款")
    @PostMapping("/withdraws/{id}/pay")
    public Result<Void> payWithdraw(@PathVariable Long id, @Valid @RequestBody WithdrawPayDTO dto) {
        adminService.payWithdraw(UserContext.requireUserId(), id, dto.getTransferNo(), dto.getVoucher(), dto.getRemark());
        return Result.ok();
    }

    /**
     * 充值审核列表。
     *
     * @param status 状态
     * @param query  分页
     * @return 充值分页
     */
    @ApiOperation("充值审核列表")
    @GetMapping("/recharges")
    public Result<PageResult<RechargeEntity>> recharges(@RequestParam(required = false) String status,
                                                        PageQueryDTO query) {
        return Result.ok(adminService.recharges(status, query));
    }

    /**
     * 审核充值。
     *
     * @param id     充值 ID
     * @param pass   是否通过
     * @param reason 驳回原因
     * @return 操作结果
     */
    @ApiOperation("审核充值")
    @PostMapping("/recharges/{id}/review")
    public Result<Void> reviewRecharge(@PathVariable Long id,
                                       @RequestParam boolean pass,
                                       @RequestParam(required = false) String reason) {
        adminService.reviewRecharge(UserContext.requireUserId(), id, pass, reason);
        return Result.ok();
    }

    /**
     * 全部配置。
     *
     * @return 配置列表
     */
    @ApiOperation("配置列表")
    @GetMapping("/configs")
    public Result<List<SysConfigEntity>> configs() {
        return Result.ok(configService.listAll());
    }

    /**
     * 更新配置。
     *
     * @param dto 配置参数
     * @return 操作结果
     */
    @ApiOperation("更新配置")
    @PostMapping("/configs")
    public Result<Void> updateConfig(@Valid @RequestBody ConfigUpdateDTO dto) {
        configService.update(dto.getConfigKey(), dto.getConfigValue());
        return Result.ok();
    }
}
