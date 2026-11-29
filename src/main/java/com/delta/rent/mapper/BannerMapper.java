package com.delta.rent.mapper;

import com.delta.rent.entity.BannerEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 首页轮播图 Mapper。
 */
@Mapper
public interface BannerMapper {

    /**
     * 查询轮播图。
     *
     * @param status 状态，null 返回全部
     * @return 列表
     */
    @Select("<script>SELECT * FROM t_banner <where><if test='status != null'>status = #{status}</if></where> ORDER BY sort ASC, id DESC</script>")
    List<BannerEntity> selectList(@Param("status") Integer status);

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 轮播图
     */
    @Select("SELECT * FROM t_banner WHERE id = #{id}")
    BannerEntity selectById(@Param("id") Long id);

    /**
     * 新增。
     *
     * @param banner 轮播图
     * @return 影响行数
     */
    @Insert("INSERT INTO t_banner (title, subtitle, button_text, link_url, image_url, sort, status) " +
            "VALUES (#{title}, #{subtitle}, #{buttonText}, #{linkUrl}, #{imageUrl}, #{sort}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BannerEntity banner);

    /**
     * 更新。
     *
     * @param banner 轮播图
     * @return 影响行数
     */
    @Update("UPDATE t_banner SET title = #{title}, subtitle = #{subtitle}, button_text = #{buttonText}, " +
            "link_url = #{linkUrl}, image_url = #{imageUrl}, sort = #{sort}, status = #{status} WHERE id = #{id}")
    int update(BannerEntity banner);

    /**
     * 删除。
     *
     * @param id 主键
     * @return 影响行数
     */
    @Delete("DELETE FROM t_banner WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
