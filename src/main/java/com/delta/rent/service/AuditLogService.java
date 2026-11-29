package com.delta.rent.service;

import com.delta.rent.common.PageResult;
import com.delta.rent.entity.AuditLogEntity;
import com.delta.rent.mapper.AuditLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 管理员审计日志服务。
 */
@Slf4j
@Service
public class AuditLogService {

    /** 审计日志 Mapper */
    @Resource
    private AuditLogMapper auditLogMapper;

    /**
     * 记录管理员敏感操作。
     *
     * @param adminId    管理员 ID
     * @param action     动作
     * @param targetType 目标类型
     * @param targetId   目标 ID
     * @param before     操作前
     * @param after      操作后
     */
    public void record(Long adminId, String action, String targetType, Long targetId,
                       String before, String after) {
        try {
            AuditLogEntity logEntity = new AuditLogEntity();
            logEntity.setAdminId(adminId);
            logEntity.setAction(action);
            logEntity.setTargetType(targetType);
            logEntity.setTargetId(targetId);
            logEntity.setBeforeValue(before);
            logEntity.setAfterValue(after);
            auditLogMapper.insert(logEntity);
        } catch (Exception e) {
            log.warn("写入审计日志失败, action={}", action, e);
        }
    }

    /**
     * 审计日志分页。
     *
     * @param page 页码
     * @param size 条数
     * @return 分页
     */
    public PageResult<AuditLogEntity> page(int page, int size) {
        int safePage = page < 1 ? 1 : page;
        int safeSize = size < 1 ? 10 : Math.min(size, 100);
        long total = auditLogMapper.countPage();
        List<AuditLogEntity> list = auditLogMapper.selectPage((safePage - 1) * safeSize, safeSize);
        return new PageResult<AuditLogEntity>(total, list, safePage, safeSize);
    }
}
