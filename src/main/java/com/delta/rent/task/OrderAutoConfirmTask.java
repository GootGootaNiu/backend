package com.delta.rent.task;

import com.delta.rent.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 订单自动确认定时任务。
 *
 * <p>每 60 秒扫描一次已交付、到达自动确认时间的订单，自动完成结算。</p>
 */
@Slf4j
@Component
public class OrderAutoConfirmTask {

    /** 订单服务 */
    @Resource
    private OrderService orderService;

    /**
     * 定时执行自动确认。
     *
     * <p>使用 fixedDelay 避免任务重叠；首次延迟 30 秒，等应用完全启动。</p>
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void autoConfirm() {
        try {
            orderService.autoConfirm();
        } catch (Exception e) {
            log.error("自动确认任务执行失败", e);
        }
        try {
            orderService.cancelExpired();
        } catch (Exception e) {
            log.error("超时未支付订单取消失败", e);
        }
    }
}
