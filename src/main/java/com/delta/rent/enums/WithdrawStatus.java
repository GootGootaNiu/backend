package com.delta.rent.enums;

/**
 * 提现申请状态枚举。
 */
public enum WithdrawStatus {

    /** 待审核 */
    PENDING("待审核"),
    /** 审核通过，待财务打款 */
    REVIEWED("待财务打款"),
    /** 已打款 */
    APPROVED("已打款"),
    /** 已驳回 */
    REJECTED("已驳回");

    /** 中文名称 */
    private final String label;

    /**
     * 构造方法。
     *
     * @param label 中文名称
     */
    WithdrawStatus(String label) {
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
