package com.delta.rent.enums;

/**
 * 用户角色枚举。
 */
public enum UserRole {

    /** 买家（玩家） */
    BUYER("买家"),
    /** 供方（币商、打手、号主） */
    SUPPLIER("供方"),
    /** 平台管理员 */
    ADMIN("管理员"),
    /** 客服 */
    CS("客服");

    /** 中文名称 */
    private final String label;

    /**
     * 构造方法。
     *
     * @param label 中文名称
     */
    UserRole(String label) {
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
