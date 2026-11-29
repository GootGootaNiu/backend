package com.delta.rent.util;

import com.delta.rent.common.BusinessException;
import com.delta.rent.enums.GoodsType;
import com.delta.rent.enums.OrderStatus;

/**
 * 订单状态机工具类。
 *
 * <p>不引入复杂状态机框架，只用枚举 + 明确的流转规则，避免状态被乱改。</p>
 */
public final class OrderStateMachine {

    /**
     * 私有构造方法，禁止实例化。
     */
    private OrderStateMachine() {
    }

    /**
     * 判断指定业务类型下，订单能否从 from 流转到 to。
     *
     * @param type 业务类型
     * @param from 当前状态
     * @param to   目标状态
     * @return true 允许流转
     */
    public static boolean canTransit(GoodsType type, OrderStatus from, OrderStatus to) {
        if (type == null || from == null || to == null) {
            return false;
        }
        // 仲裁是兜底状态，任何未完成订单都可以进入仲裁
        if (to == OrderStatus.ARBITRATION) {
            return from != OrderStatus.COMPLETED
                    && from != OrderStatus.CLOSED
                    && from != OrderStatus.REFUNDED;
        }
        if (type == GoodsType.COIN_SALE) {
            return canTransitCoinSale(from, to);
        }
        if (type == GoodsType.BOOST || type == GoodsType.MISSION) {
            return canTransitBoost(from, to);
        }
        // 哈夫币出租、账号租赁共用一套流转
        return canTransitRent(from, to);
    }

    /**
     * 校验状态流转，不合法时抛出业务异常。
     *
     * @param type 业务类型
     * @param from 当前状态
     * @param to   目标状态
     */
    public static void assertTransit(GoodsType type, OrderStatus from, OrderStatus to) {
        if (!canTransit(type, from, to)) {
            throw new BusinessException("订单状态不允许从“" + from.getLabel() + "”变更为“" + to.getLabel() + "”");
        }
    }

    /**
     * 哈夫币出售流转规则。
     *
     * @param from 当前状态
     * @param to   目标状态
     * @return true 允许
     */
    private static boolean canTransitCoinSale(OrderStatus from, OrderStatus to) {
        if (from == OrderStatus.WAIT_PAY && (to == OrderStatus.WAIT_DELIVER || to == OrderStatus.CLOSED)) {
            return true;
        }
        if (from == OrderStatus.WAIT_DELIVER && to == OrderStatus.WAIT_CONFIRM) {
            return true;
        }
        if (from == OrderStatus.WAIT_CONFIRM && to == OrderStatus.COMPLETED) {
            return true;
        }
        if (from == OrderStatus.WAIT_DELIVER && to == OrderStatus.REFUNDED) {
            return true;
        }
        return false;
    }

    /**
     * 代肝业务流转规则。
     *
     * @param from 当前状态
     * @param to   目标状态
     * @return true 允许
     */
    private static boolean canTransitBoost(OrderStatus from, OrderStatus to) {
        if (from == OrderStatus.WAIT_PAY && (to == OrderStatus.WAIT_ACCEPT || to == OrderStatus.CLOSED)) {
            return true;
        }
        if (from == OrderStatus.WAIT_ACCEPT && to == OrderStatus.IN_PROGRESS) {
            return true;
        }
        if (from == OrderStatus.IN_PROGRESS && to == OrderStatus.WAIT_CONFIRM) {
            return true;
        }
        if (from == OrderStatus.WAIT_CONFIRM && to == OrderStatus.COMPLETED) {
            return true;
        }
        if (from == OrderStatus.WAIT_ACCEPT && to == OrderStatus.REFUNDED) {
            return true;
        }
        return false;
    }

    /**
     * 出租/租号业务流转规则。
     *
     * @param from 当前状态
     * @param to   目标状态
     * @return true 允许
     */
    private static boolean canTransitRent(OrderStatus from, OrderStatus to) {
        if (from == OrderStatus.WAIT_PAY && (to == OrderStatus.WAIT_DELIVER || to == OrderStatus.CLOSED)) {
            return true;
        }
        if (from == OrderStatus.WAIT_DELIVER && to == OrderStatus.IN_USE) {
            return true;
        }
        if (from == OrderStatus.IN_USE && to == OrderStatus.WAIT_RETURN_CONFIRM) {
            return true;
        }
        if (from == OrderStatus.WAIT_RETURN_CONFIRM && to == OrderStatus.COMPLETED) {
            return true;
        }
        if (from == OrderStatus.WAIT_DELIVER && to == OrderStatus.REFUNDED) {
            return true;
        }
        return false;
    }
}
