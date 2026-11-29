package com.delta.rent.service;

import com.delta.rent.common.PageResult;
import com.delta.rent.entity.NotificationEntity;
import com.delta.rent.mapper.NotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 站内通知服务。
 *
 * <p>通知失败不影响主业务，因此统一捕获异常并记录日志。</p>
 */
@Slf4j
@Service
public class NotificationService {

    /** 通知 Mapper */
    @Resource
    private NotificationMapper notificationMapper;

    /**
     * 发送通知。
     *
     * @param userId  接收人
     * @param type    类型
     * @param title   标题
     * @param content 内容
     * @param bizId   业务 ID
     */
    public void send(Long userId, String type, String title, String content, Long bizId) {
        if (userId == null) {
            return;
        }
        try {
            NotificationEntity notification = new NotificationEntity();
            notification.setUserId(userId);
            notification.setType(type);
            notification.setTitle(title);
            notification.setContent(content);
            notification.setBizId(bizId);
            notificationMapper.insert(notification);
        } catch (Exception e) {
            log.warn("发送站内通知失败, userId={}, title={}", userId, title, e);
        }
    }

    /**
     * 通知分页。
     *
     * @param userId 用户 ID
     * @param page   页码
     * @param size   条数
     * @return 分页
     */
    public PageResult<NotificationEntity> page(Long userId, int page, int size) {
        int safePage = page < 1 ? 1 : page;
        int safeSize = size < 1 ? 10 : Math.min(size, 50);
        long total = notificationMapper.countPage(userId);
        List<NotificationEntity> list = notificationMapper.selectPage(userId, (safePage - 1) * safeSize, safeSize);
        return new PageResult<NotificationEntity>(total, list, safePage, safeSize);
    }

    /**
     * 未读数量。
     *
     * @param userId 用户 ID
     * @return 数量
     */
    public long unread(Long userId) {
        return notificationMapper.countUnread(userId);
    }
}
