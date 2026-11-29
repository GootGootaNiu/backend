package com.delta.rent.mapper;

import com.delta.rent.entity.TagEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 商品标签 Mapper。
 */
@Mapper
public interface TagMapper {

    /**
     * 查询标签，enabled 为空时返回全部。
     *
     * @param enabled 启用状态
     * @return 标签列表
     */
    @Select("<script>SELECT * FROM t_tag <where><if test='enabled != null'>enabled = #{enabled}</if></where> ORDER BY sort ASC, id ASC</script>")
    List<TagEntity> selectList(@Param("enabled") Integer enabled);

    /**
     * 根据 ID 查询标签。
     *
     * @param id 标签 ID
     * @return 标签
     */
    @Select("SELECT * FROM t_tag WHERE id = #{id}")
    TagEntity selectById(@Param("id") Long id);

    /**
     * 新增标签。
     *
     * @param t_tag 标签
     * @return 影响行数
     */
    @Insert("INSERT INTO t_tag (name, group_name, color, enabled, sort) VALUES (#{name}, #{groupName}, #{color}, #{enabled}, #{sort})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TagEntity t_tag);

    /**
     * 更新标签。
     *
     * @param t_tag 标签
     * @return 影响行数
     */
    @Update("UPDATE t_tag SET name = #{name}, group_name = #{groupName}, color = #{color}, enabled = #{enabled}, sort = #{sort} WHERE id = #{id}")
    int update(TagEntity t_tag);

    /**
     * 删除标签。
     *
     * @param id 标签 ID
     * @return 影响行数
     */
    @Delete("DELETE FROM t_tag WHERE id = #{id}")
    int delete(@Param("id") Long id);

    /**
     * 统计同名标签数量。
     *
     * @param name 标签名
     * @return 数量
     */
    @Select("SELECT COUNT(1) FROM t_tag WHERE name = #{name}")
    long countByName(@Param("name") String name);
}
