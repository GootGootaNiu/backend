package com.delta.rent.enums;

/**
 * 资金流水类型枚举。
 */
public enum FlowType {

    /** 下单支付，余额转入冻结 */
    FREEZE("冻结"),
    /** 退款，冻结转回余额 */
    REFUND("退款"),
    /** 供方收入 */
    INCOME("服务收入"),
    /** 平台佣金 */
    COMMISSION("平台佣金"),
    /** 提现冻结 */
    WITHDRAW("提现冻结"),
    /** 提现打款核销 */
    WITHDRAW_PAY("提现打款"),
    /** 提现驳回退回 */
    WITHDRAW_REFUND("提现退回"),
    /** 充值入账 */
    RECHARGE("充值"),
    /** 押金退回 */
    DEPOSIT_REFUND("押金退回"),
    /** 人工调账 */
    ADJUST("人工调账");

    /** 中文名称 */
    private final String label;

    /**
     * 构造方法。
     *
     * @param label 中文名称
     */
    FlowType(String label) {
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
