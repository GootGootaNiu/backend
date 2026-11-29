package com.delta.rent.enums;

/**
 * 商品状态枚举。
 */
public enum GoodsStatus {

    /** 待审核 */
    PENDING("待审核"),
    /** 已上架 */
    ON_SALE("已上架"),
    /** 管理员冻结 */
    FROZEN("已冻结"),
    /** 管理员强制下架 */
    FORCE_OFF("强制下架"),
    /** 卖家自主下架 */
    OFF_SALE("已下架"),
    /** 审核驳回 */
    REJECTED("已驳回");

    /** 中文名称 */
    private final String label;

    /**
     * 构造方法。
     *
     * @param label 中文名称
     */
    GoodsStatus(String label) {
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
