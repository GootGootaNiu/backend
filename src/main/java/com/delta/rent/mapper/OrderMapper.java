package com.delta.rent.mapper;

import com.delta.rent.entity.OrderEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单 Mapper。
 */
@Mapper
public interface OrderMapper {

    /**
     * 新增订单。
     *
     * @param order 订单
     * @return 影响行数
     */
    int insert(OrderEntity order);

    /**
     * 根据主键查询订单。
     *
     * @param id 订单 ID
     * @return 订单
     */
    OrderEntity selectById(@Param("id") Long id);

    /**
     * 根据主键查询订单并加行锁，用于资金结算，防止并发重复结算。
     *
     * @param id 订单 ID
     * @return 订单
     */
    OrderEntity selectByIdForUpdate(@Param("id") Long id);

    /**
     * 根据订单号查询订单。
     *
     * @param orderNo 订单号
     * @return 订单
     */
    OrderEntity selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 动态更新订单非空字段。
     *
     * @param order 订单
     * @return 影响行数
     */
    int update(OrderEntity order);

    /**
     * 分页查询订单。
     *
     * @param buyerId    买家 ID
     * @param supplierId 供方 ID
     * @param status     状态
     * @param type       类型
     * @param keyword    关键词
     * @param offset     偏移量
     * @param size       每页条数
     * @return 订单列表
     */
    List<OrderEntity> selectPage(@Param("buyerId") Long buyerId,
                           @Param("supplierId") Long supplierId,
                           @Param("status") String status,
                           @Param("type") String type,
                           @Param("keyword") String keyword,
                           @Param("offset") int offset,
                           @Param("size") int size);

    /**
     * 统计订单分页总数。
     *
     * @param buyerId    买家 ID
     * @param supplierId 供方 ID
     * @param status     状态
     * @param type       类型
     * @param keyword    关键词
     * @return 总数
     */
    long countPage(@Param("buyerId") Long buyerId,
                   @Param("supplierId") Long supplierId,
                   @Param("status") String status,
                   @Param("type") String type,
                   @Param("keyword") String keyword);

    /**
     * 查询到达自动确认时间的订单。
     *
     * @param now 当前时间
     * @return 订单列表
     */
    List<OrderEntity> selectAutoConfirm(@Param("now") LocalDateTime now);

    /**
     * 查询待支付且已过锁单时间的订单。
     *
     * @param now 当前时间
     * @return 订单列表
     */
    List<OrderEntity> selectExpiredLock(@Param("now") LocalDateTime now);

    /**
     * 统计订单总数。
     *
     * @return 总数
     */
    long countAll();

    /**
     * 统计已支付订单的成交总额。
     *
     * @return 成交总额
     */
    BigDecimal sumGmv();

    /**
     * 统计平台佣金总额。
     *
     * @return 佣金总额
     */
    BigDecimal sumCommission();

    /**
     * 按状态统计订单数。
     *
     * @param status 状态
     * @return 数量
     */
    long countByStatus(@Param("status") String status);
}
