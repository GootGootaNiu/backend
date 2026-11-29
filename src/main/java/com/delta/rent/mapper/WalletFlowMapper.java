package com.delta.rent.mapper;

import com.delta.rent.entity.WalletFlowEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资金流水 Mapper。
 */
@Mapper
public interface WalletFlowMapper {

    /**
     * 新增资金流水。
     *
     * @param flow 流水
     * @return 影响行数
     */
    int insert(WalletFlowEntity flow);

    /**
     * 分页查询用户资金流水。
     *
     * @param userId 用户 ID
     * @param offset 偏移量
     * @param size   每页条数
     * @return 流水列表
     */
    List<WalletFlowEntity> selectPage(@Param("userId") Long userId,
                                @Param("offset") int offset,
                                @Param("size") int size);

    /**
     * 统计用户资金流水总数。
     *
     * @param userId 用户 ID
     * @return 总数
     */
    long countPage(@Param("userId") Long userId);
}
