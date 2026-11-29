package com.delta.rent.mapper;

import com.delta.rent.entity.AuditLogEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 管理员审计日志 Mapper。
 */
@Mapper
public interface AuditLogMapper {

    /**
     * 新增审计日志。
     *
     * @param log 日志
     * @return 影响行数
     */
    @Insert("INSERT INTO t_audit_log (admin_id, action, target_type, target_id, before_value, after_value) " +
            "VALUES (#{adminId}, #{action}, #{targetType}, #{targetId}, #{beforeValue}, #{afterValue})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AuditLogEntity log);

    /**
     * 审计日志分页。
     *
     * @param offset 偏移
     * @param size   条数
     * @return 日志列表
     */
    @Select("SELECT a.*, u.nickname AS admin_name FROM t_audit_log a " +
            "LEFT JOIN t_user u ON a.admin_id = u.id ORDER BY a.id DESC LIMIT #{offset}, #{size}")
    List<AuditLogEntity> selectPage(@Param("offset") int offset, @Param("size") int size);

    /**
     * 审计日志总数。
     *
     * @return 总数
     */
    @Select("SELECT COUNT(1) FROM t_audit_log")
    long countPage();
}
