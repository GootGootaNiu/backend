package com.delta.rent.mapper;

import com.delta.rent.entity.FavoriteEntity;
import com.delta.rent.entity.GoodsEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 收藏 Mapper。
 */
@Mapper
public interface FavoriteMapper {

    /**
     * 查询是否已收藏。
     *
     * @param userId  用户 ID
     * @param goodsId 商品 ID
     * @return 数量
     */
    @Select("SELECT COUNT(1) FROM t_favorite WHERE user_id = #{userId} AND goods_id = #{goodsId}")
    int count(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    /**
     * 新增收藏。
     *
     * @param t_favorite 收藏
     * @return 影响行数
     */
    @Insert("INSERT INTO t_favorite (user_id, goods_id) VALUES (#{userId}, #{goodsId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FavoriteEntity t_favorite);

    /**
     * 取消收藏。
     *
     * @param userId  用户 ID
     * @param goodsId 商品 ID
     * @return 影响行数
     */
    @Delete("DELETE FROM t_favorite WHERE user_id = #{userId} AND goods_id = #{goodsId}")
    int delete(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    /**
     * 查询用户收藏的商品 ID。
     *
     * @param userId 用户 ID
     * @return 商品 ID 列表
     */
    @Select("SELECT goods_id FROM t_favorite WHERE user_id = #{userId} ORDER BY id DESC")
    List<Long> selectGoodsIds(@Param("userId") Long userId);

    /**
     * 收藏商品分页。
     *
     * @param userId 用户 ID
     * @param type   商品类型
     * @param offset 偏移
     * @param size   条数
     * @return 商品列表
     */
    @Select("<script>SELECT g.*, u.nickname AS supplier_name, u.avatar AS supplier_avatar " +
            "FROM t_favorite f JOIN t_goods g ON f.goods_id = g.id " +
            "LEFT JOIN t_user u ON g.supplier_id = u.id " +
            "WHERE f.user_id = #{userId} " +
            "<if test='type != null and type != \"\"'> AND g.type = #{type}</if> " +
            "ORDER BY f.id DESC LIMIT #{offset}, #{size}</script>")
    List<GoodsEntity> selectGoodsPage(@Param("userId") Long userId, @Param("type") String type,
                                @Param("offset") int offset, @Param("size") int size);

    /**
     * 收藏商品总数。
     *
     * @param userId 用户 ID
     * @param type   商品类型
     * @return 总数
     */
    @Select("<script>SELECT COUNT(1) FROM t_favorite f JOIN t_goods g ON f.goods_id = g.id " +
            "WHERE f.user_id = #{userId} " +
            "<if test='type != null and type != \"\"'> AND g.type = #{type}</if></script>")
    long countGoodsPage(@Param("userId") Long userId, @Param("type") String type);
}
