package com.delta.rent.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * JSON 工具类。
 *
 * <p>主要用于商品图片列表与数据库 TEXT 字段之间的转换。</p>
 */
public final class JsonUtil {

    /** 全局 ObjectMapper，线程安全 */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * 私有构造方法，禁止实例化。
     */
    private JsonUtil() {
    }

    /**
     * 把字符串列表转成 JSON 数组字符串。
     *
     * @param list 字符串列表
     * @return JSON 字符串
     */
    public static String toJson(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        try {
            return MAPPER.writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }

    /**
     * 把 JSON 数组字符串转成字符串列表。
     *
     * @param json JSON 字符串
     * @return 字符串列表，解析失败返回空列表
     */
    public static List<String> toList(String json) {
        if (json == null || json.trim().length() == 0) {
            return new ArrayList<String>();
        }
        try {
            return MAPPER.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            return new ArrayList<String>();
        }
    }
}
