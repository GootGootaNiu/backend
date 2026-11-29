package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 管理后台数据看板返回对象。
 */
@Data
public class DashboardVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 用户总数 */
    private long userCount;

    /** 商品总数 */
    private long goodsCount;

    /** 订单总数 */
    private long orderCount;

    /** 待审核商品数 */
    private long pendingGoods;

    /** 待处理申诉数 */
    private long pendingAppeals;

    /** 待审核提现数 */
    private long pendingWithdraws;

    /** 平台成交总额（已支付订单） */
    private BigDecimal gmv;

    /** 平台佣金总额 */
    private BigDecimal commission;
}
