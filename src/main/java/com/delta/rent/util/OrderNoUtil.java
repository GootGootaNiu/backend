package com.delta.rent.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单号生成工具。
 */
public final class OrderNoUtil {

    /** 订单号时间格式 */
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 私有构造方法，禁止实例化。
     */
    private OrderNoUtil() {
    }

    /**
     * 生成订单号：DR + 时间 + 6 位随机数。
     *
     * @return 订单号
     */
    public static String generate() {
        int random = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "DR" + LocalDateTime.now().format(FORMATTER) + random;
    }
}
