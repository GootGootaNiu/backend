package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.PageResult;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.OrderCreateDTO;
import com.delta.rent.dto.OrderProofDTO;
import com.delta.rent.dto.OrderQueryDTO;
import com.delta.rent.dto.PayDTO;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.OrderService;
import com.delta.rent.vo.OrderVO;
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

/**
 * 订单接口：下单、支付、交付、确认、归还、取消、查询。
 */
@Api(tags = "03-订单")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    /** 订单服务 */
    @Resource
    private OrderService orderService;

    /**
     * 创建订单。
     *
     * @param dto 下单参数
     * @return 订单详情
     */
    @ApiOperation("创建订单")
    @RequireRole(UserRole.BUYER)
    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.ok(orderService.create(UserContext.requireUserId(), dto));
    }

    /**
     * 支付订单。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @ApiOperation("支付订单")
    @RequireRole(UserRole.BUYER)
    @PostMapping("/{id}/pay")
    public Result<OrderVO> pay(@PathVariable Long id, @RequestBody(required = false) PayDTO dto) {
        String payType = dto == null ? "BALANCE" : dto.getPayType();
        return Result.ok(orderService.pay(UserContext.requireUserId(), id, payType));
    }

    /**
     * 供方交付。
     *
     * @param id  订单 ID
     * @param dto 凭证参数
     * @return 订单详情
     */
    @ApiOperation("供方交付")
    @RequireRole(UserRole.SUPPLIER)
    @PostMapping("/{id}/deliver")
    public Result<OrderVO> deliver(@PathVariable Long id, @Valid @RequestBody OrderProofDTO dto) {
        return Result.ok(orderService.deliver(UserContext.requireUserId(), id, dto));
    }

    /**
     * 打手接单。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @ApiOperation("打手接单")
    @RequireRole(UserRole.SUPPLIER)
    @PostMapping("/{id}/accept")
    public Result<OrderVO> accept(@PathVariable Long id) {
        return Result.ok(orderService.accept(UserContext.requireUserId(), id));
    }

    /**
     * 买家确认完成。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @ApiOperation("确认完成")
    @RequireRole(UserRole.BUYER)
    @PostMapping("/{id}/confirm")
    public Result<OrderVO> confirm(@PathVariable Long id) {
        return Result.ok(orderService.confirm(UserContext.requireUserId(), id));
    }

    /**
     * 买家提交归还凭证。
     *
     * @param id  订单 ID
     * @param dto 凭证参数
     * @return 订单详情
     */
    @ApiOperation("提交归还")
    @RequireRole(UserRole.BUYER)
    @PostMapping("/{id}/return")
    public Result<OrderVO> submitReturn(@PathVariable Long id, @Valid @RequestBody OrderProofDTO dto) {
        return Result.ok(orderService.submitReturn(UserContext.requireUserId(), id, dto));
    }

    /**
     * 供方确认归还。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @ApiOperation("确认归还")
    @RequireRole(UserRole.SUPPLIER)
    @PostMapping("/{id}/return/confirm")
    public Result<OrderVO> confirmReturn(@PathVariable Long id) {
        return Result.ok(orderService.confirmReturn(UserContext.requireUserId(), id));
    }

    /**
     * 买家取消订单。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @ApiOperation("取消订单")
    @RequireRole(UserRole.BUYER)
    @PostMapping("/{id}/cancel")
    public Result<OrderVO> cancel(@PathVariable Long id) {
        return Result.ok(orderService.cancel(UserContext.requireUserId(), id));
    }

    /**
     * 订单详情。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @ApiOperation("订单详情")
    @GetMapping("/detail/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(UserContext.requireUserId(), UserContext.requireRole(), id));
    }

    /**
     * 我的订单（买家）。
     *
     * @param query 查询参数
     * @return 订单分页
     */
    @ApiOperation("我的订单")
    @RequireRole(UserRole.BUYER)
    @GetMapping("/my")
    public Result<PageResult<OrderVO>> my(OrderQueryDTO query) {
        return Result.ok(orderService.myOrders(UserContext.requireUserId(), query));
    }

    /**
     * 供方订单。
     *
     * @param query 查询参数
     * @return 订单分页
     */
    @ApiOperation("供方订单")
    @RequireRole(UserRole.SUPPLIER)
    @GetMapping("/supplier")
    public Result<PageResult<OrderVO>> supplier(OrderQueryDTO query) {
        return Result.ok(orderService.supplierOrders(UserContext.requireUserId(), query));
    }
}
