package com.delta.rent.mapper;

import com.delta.rent.entity.AttachmentEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 附件 Mapper。
 */
@Mapper
public interface AttachmentMapper {

    /**
     * 新增附件记录。
     *
     * @param t_attachment 附件
     * @return 影响行数
     */
    int insert(AttachmentEntity t_attachment);
}
