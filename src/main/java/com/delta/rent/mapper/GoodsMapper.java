package com.delta.rent.mapper;

import com.delta.rent.entity.GoodsEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品 Mapper。
 */
@Mapper
public interface GoodsMapper {

    /**
     * 新增商品。
     *
     * @param t_goods 商品
     * @return 影响行数
     */
    int insert(GoodsEntity t_goods);

    /**
     * 更新商品（动态更新非空字段）。
     *
     * @param t_goods 商品
     * @return 影响行数
     */
    int update(GoodsEntity t_goods);

    /**
     * 根据主键查询商品。
     *
     * @param id 商品 ID
     * @return 商品
     */
    GoodsEntity selectById(@Param("id") Long id);

    /**
     * 分页查询商品。
     *
     * @param type       类型
     * @param keyword    关键词
     * @param status     状态
     * @param supplierId 供方 ID
     * @param offset     偏移量
     * @param size       每页条数
     * @return 商品列表
     */
    List<GoodsEntity> selectPage(@Param("type") String type,
                           @Param("keyword") String keyword,
                           @Param("status") String status,
                           @Param("supplierId") Long supplierId,
                           @Param("offset") int offset,
                           @Param("size") int size);

    /**
     * 统计商品分页总数。
     *
     * @param type       类型
     * @param keyword    关键词
     * @param status     状态
     * @param supplierId 供方 ID
     * @return 总数
     */
    long countPage(@Param("type") String type,
                   @Param("keyword") String keyword,
                   @Param("status") String status,
                   @Param("supplierId") Long supplierId);

    /**
     * 修改商品状态和审核备注。
     *
     * @param id          商品 ID
     * @param status      状态
     * @param auditRemark 审核备注
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("auditRemark") String auditRemark);

    /**
     * 扣减库存，带库存充足条件，防止超卖。
     *
     * @param id  商品 ID
     * @param qty 扣减数量
     * @return 影响行数，0 表示库存不足
     */
    int deductStock(@Param("id") Long id, @Param("qty") int qty);

    /**
     * 恢复库存。
     *
     * @param id  商品 ID
     * @param qty 恢复数量
     * @return 影响行数
     */
    int restoreStock(@Param("id") Long id, @Param("qty") int qty);

    /**
     * 修改置顶权重。
     *
     * @param id     商品 ID
     * @param weight 权重
     * @return 影响行数
     */
    int updateSortWeight(@Param("id") Long id, @Param("weight") Integer weight);

    /**
     * 统计绑定某标签的商品数。
     *
     * @param t_tag 标签名
     * @return 数量
     */
    long countByTag(@Param("t_tag") String t_tag);

    /**
     * 统计商品总数。
     *
     * @return 总数
     */
    long countAll();
}
