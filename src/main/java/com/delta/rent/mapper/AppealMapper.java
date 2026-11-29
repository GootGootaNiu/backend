package com.delta.rent.mapper;

import com.delta.rent.entity.AppealEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 申诉工单 Mapper。
 */
@Mapper
public interface AppealMapper {

    /**
     * 新增申诉。
     *
     * @param t_appeal 申诉
     * @return 影响行数
     */
    int insert(AppealEntity t_appeal);

    /**
     * 根据主键查询申诉。
     *
     * @param id 申诉 ID
     * @return 申诉
     */
    AppealEntity selectById(@Param("id") Long id);

    /**
     * 分页查询申诉。
     *
     * @param userId 发起人 ID，可为空
     * @param status 状态，可为空
     * @param offset 偏移量
     * @param size   每页条数
     * @return 申诉列表
     */
    List<AppealEntity> selectPage(@Param("userId") Long userId,
                            @Param("status") String status,
                            @Param("offset") int offset,
                            @Param("size") int size);

    /**
     * 统计申诉分页总数。
     *
     * @param userId 发起人 ID
     * @param status 状态
     * @return 总数
     */
    long countPage(@Param("userId") Long userId, @Param("status") String status);

    /**
     * 处理申诉。
     *
     * @param t_appeal 申诉
     * @return 影响行数
     */
    int handle(AppealEntity t_appeal);

    /**
     * 统计待处理申诉数。
     *
     * @return 数量
     */
    long countPending();
}
