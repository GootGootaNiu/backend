package com.delta.rent.enums;

/**
 * 订单状态枚举。
 *
 * <p>四类业务共用一套状态，通过 OrderStateMachine 校验流转是否合法。</p>
 */
public enum OrderStatus {

    /** 待支付 */
    WAIT_PAY("待支付"),
    /** 待交付（出售、出租、租号） */
    WAIT_DELIVER("待交付"),
    /** 待打手接单 */
    WAIT_ACCEPT("待接单"),
    /** 代肝进行中 */
    IN_PROGRESS("代肝中"),
    /** 租用中 */
    IN_USE("使用中"),
    /** 已交付待确认 */
    WAIT_CONFIRM("待确认"),
    /** 待归还（预留状态） */
    WAIT_RETURN("待归还"),
    /** 待供方核验归还 */
    WAIT_RETURN_CONFIRM("待核验归还"),
    /** 已完成 */
    COMPLETED("已完成"),
    /** 已关闭（未支付取消） */
    CLOSED("已关闭"),
    /** 已退款 */
    REFUNDED("已退款"),
    /** 仲裁中 */
    ARBITRATION("仲裁中");

    /** 中文名称 */
    private final String label;

    /**
     * 构造方法。
     *
     * @param label 中文名称
     */
    OrderStatus(String label) {
        this.label = label;
    }

    /**
     * 获取中文名称。
     *
     * @return 中文名称
     */
    public String getLabel() {
        return label;
    }
}
