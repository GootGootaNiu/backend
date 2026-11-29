package com.delta.rent.dto;

import lombok.Data;

/**
 * 通用分页查询参数。
 */
@Data
public class PageQueryDTO {

    /** 页码，从 1 开始 */
    private Integer page = 1;

    /** 每页条数 */
    private Integer size = 10;

    /**
     * 获取安全的页码，避免传入 0 或负数。
     *
     * @return 页码
     */
    public int safePage() {
        if (page == null || page < 1) {
            return 1;
        }
        return page;
    }

    /**
     * 获取安全的每页条数，最大 100。
     *
     * @return 每页条数
     */
    public int safeSize() {
        if (size == null || size < 1) {
            return 10;
        }
        if (size > 100) {
            return 100;
        }
        return size;
    }

    /**
     * 获取 SQL 偏移量。
     *
     * @return 偏移量
     */
    public int offset() {
        return (safePage() - 1) * safeSize();
    }
}
