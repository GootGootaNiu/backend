package com.delta.rent.enums;

/**
 * 申诉工单状态枚举。
 */
public enum AppealStatus {

    /** 待处理 */
    PENDING("待处理"),
    /** 已处理 */
    HANDLED("已处理");

    /** 中文名称 */
    private final String label;

    /**
     * 构造方法。
     *
     * @param label 中文名称
     */
    AppealStatus(String label) {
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
