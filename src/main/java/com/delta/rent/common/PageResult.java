package com.delta.rent.common;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 通用分页返回对象。
 *
 * @param <T> 列表元素类型
 */
@Data
public class PageResult<T> implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private long total;

    /** 当前页数据 */
    private List<T> list = new ArrayList<T>();

    /** 当前页码，从 1 开始 */
    private int page;

    /** 每页条数 */
    private int size;

    /**
     * 构造空分页对象。
     */
    public PageResult() {
    }

    /**
     * 构造分页对象。
     *
     * @param total 总记录数
     * @param list  当前页数据
     * @param page  页码
     * @param size  每页条数
     */
    public PageResult(long total, List<T> list, int page, int size) {
        this.total = total;
        this.list = list;
        this.page = page;
        this.size = size;
    }
}
