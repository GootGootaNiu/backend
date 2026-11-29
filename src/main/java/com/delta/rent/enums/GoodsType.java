package com.delta.rent.enums;

/**
 * 商品/业务类型枚举。
 *
 * <p>四类业务共用商品表和订单表，通过 type 字段区分。</p>
 */
public enum GoodsType {

    /** 哈夫币出售：一次性交付，币归买家 */
    COIN_SALE("哈夫币出售", "份", false),
    /** 任务代练：账号托管式代肝，按任务/套餐交付 */
    MISSION("任务代练", "单", false),
    /** 跑刀/代肝：打手接单提供服务 */
    BOOST("跑刀代肝", "单", false),
    /** 账号租赁：号主出租账号 */
    ACCOUNT_RENT("账号租赁", "份", true);

    /** 中文名称 */
    private final String label;

    /** 默认计价单位 */
    private final String defaultUnit;

    /** 是否需要归还/押金 */
    private final boolean needReturn;

    /**
     * 构造方法。
     *
     * @param label       中文名称
     * @param defaultUnit 默认单位
     * @param needReturn  是否需要归还
     */
    GoodsType(String label, String defaultUnit, boolean needReturn) {
        this.label = label;
        this.defaultUnit = defaultUnit;
        this.needReturn = needReturn;
    }

    /**
     * 获取中文名称。
     *
     * @return 中文名称
     */
    public String getLabel() {
        return label;
    }

    /**
     * 获取默认单位。
     *
     * @return 默认单位
     */
    public String getDefaultUnit() {
        return defaultUnit;
    }

    /**
     * 是否需要归还。
     *
     * @return true 需要归还
     */
    public boolean isNeedReturn() {
        return needReturn;
    }
}
