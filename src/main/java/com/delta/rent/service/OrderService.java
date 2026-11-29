package com.delta.rent.service;

import com.delta.rent.common.PageResult;
import com.delta.rent.dto.OrderCreateDTO;
import com.delta.rent.dto.OrderProofDTO;
import com.delta.rent.dto.OrderQueryDTO;
import com.delta.rent.vo.OrderVO;

/**
 * 订单服务接口。
 */
public interface OrderService {

    /**
     * 创建订单。
     *
     * @param buyerId 买家 ID
     * @param dto     下单参数
     * @return 订单详情
     */
    OrderVO create(Long buyerId, OrderCreateDTO dto);

    /**
     * 支付订单（余额或模拟支付宝）。
     *
     * @param buyerId 买家 ID
     * @param orderId 订单 ID
     * @param payType BALANCE/ALIPAY
     * @return 订单详情
     */
    OrderVO pay(Long buyerId, Long orderId, String payType);

    /**
     * 供方交付/提交完成凭证。
     *
     * @param supplierId 供方 ID
     * @param orderId    订单 ID
     * @param dto        凭证参数
     * @return 订单详情
     */
    OrderVO deliver(Long supplierId, Long orderId, OrderProofDTO dto);

    /**
     * 打手接单。
     *
     * @param supplierId 供方 ID
     * @param orderId    订单 ID
     * @return 订单详情
     */
    OrderVO accept(Long supplierId, Long orderId);

    /**
     * 买家确认完成。
     *
     * @param buyerId 买家 ID
     * @param orderId 订单 ID
     * @return 订单详情
     */
    OrderVO confirm(Long buyerId, Long orderId);

    /**
     * 买家提交归还凭证。
     *
     * @param buyerId 买家 ID
     * @param orderId 订单 ID
     * @param dto     凭证参数
     * @return 订单详情
     */
    OrderVO submitReturn(Long buyerId, Long orderId, OrderProofDTO dto);

    /**
     * 供方确认归还。
     *
     * @param supplierId 供方 ID
     * @param orderId    订单 ID
     * @return 订单详情
     */
    OrderVO confirmReturn(Long supplierId, Long orderId);

    /**
     * 买家取消订单。
     *
     * @param buyerId 买家 ID
     * @param orderId 订单 ID
     * @return 订单详情
     */
    OrderVO cancel(Long buyerId, Long orderId);

    /**
     * 订单详情。
     *
     * @param userId  当前用户 ID
     * @param role    当前用户角色
     * @param orderId 订单 ID
     * @return 订单详情
     */
    OrderVO detail(Long userId, String role, Long orderId);

    /**
     * 我的订单（买家）。
     *
     * @param buyerId 买家 ID
     * @param query   查询参数
     * @return 订单分页
     */
    PageResult<OrderVO> myOrders(Long buyerId, OrderQueryDTO query);

    /**
     * 供方订单。
     *
     * @param supplierId 供方 ID
     * @param query      查询参数
     * @return 订单分页
     */
    PageResult<OrderVO> supplierOrders(Long supplierId, OrderQueryDTO query);

    /**
     * 管理员订单列表。
     *
     * @param query 查询参数
     * @return 订单分页
     */
    PageResult<OrderVO> adminOrders(OrderQueryDTO query);

    /**
     * 自动确认到期的订单。
     */
    void autoConfirm();

    /**
     * 关闭超时未支付的订单并释放库存。
     */
    void cancelExpired();
}
