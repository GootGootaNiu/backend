package com.delta.rent.mapper;

import com.delta.rent.entity.SysConfigEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统配置 Mapper。
 */
@Mapper
public interface SysConfigMapper {

    /**
     * 查询全部配置。
     *
     * @return 配置列表
     */
    List<SysConfigEntity> selectAll();

    /**
     * 根据配置键查询。
     *
     * @param configKey 配置键
     * @return 配置
     */
    SysConfigEntity selectByKey(@Param("configKey") String configKey);

    /**
     * 新增配置。
     *
     * @param config 配置
     * @return 影响行数
     */
    int insert(SysConfigEntity config);

    /**
     * 更新配置。
     *
     * @param config 配置
     * @return 影响行数
     */
    int update(SysConfigEntity config);
}
