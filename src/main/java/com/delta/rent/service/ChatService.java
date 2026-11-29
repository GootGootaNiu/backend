package com.delta.rent.service;

import com.delta.rent.common.BusinessException;
import com.delta.rent.common.PageResult;
import com.delta.rent.entity.ChatGroupEntity;
import com.delta.rent.entity.ChatMemberEntity;
import com.delta.rent.entity.ChatMessageEntity;
import com.delta.rent.entity.OrderEntity;
import com.delta.rent.entity.UserEntity;
import com.delta.rent.enums.OrderStatus;
import com.delta.rent.enums.UserRole;
import com.delta.rent.mapper.ChatGroupMapper;
import com.delta.rent.mapper.ChatMemberMapper;
import com.delta.rent.mapper.ChatMessageMapper;
import com.delta.rent.mapper.ChatReadMapper;
import com.delta.rent.mapper.GoodsMapper;
import com.delta.rent.mapper.OrderMapper;
import com.delta.rent.mapper.UserMapper;
import com.delta.rent.vo.ChatVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 订单专属会话群服务。
 *
 * <p>规则：
 * 1. 一个订单只有一个群，群成员为买家、卖家，管理员可额外加入；
 * 2. 群关闭后聊天记录永久保留，买卖双方不能发言，管理员仍可发通知；
 * 3. 附议后管理员可重新开启群，群进入仲裁中，三方均可发言；
 * 4. 不提供任何好友、私聊、搜索用户入口。</p>
 */
@Slf4j
@Service
public class ChatService {

    /** 手机号正则 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("1[3-9]\\d{9}");

    /** 敏感词 */
    private static final String[] SENSITIVE_WORDS = {
            "微信", "加我", "加好友", "QQ", "qq", "手机号", "私下", "支付宝转账", "银行卡"
    };

    /** 群 Mapper */
    @Resource
    private ChatGroupMapper chatGroupMapper;

    /** 群成员 Mapper */
    @Resource
    private ChatMemberMapper chatMemberMapper;

    /** 消息 Mapper */
    @Resource
    private ChatMessageMapper chatMessageMapper;

    /** 已读 Mapper */
    @Resource
    private ChatReadMapper chatReadMapper;

    /** 订单 Mapper */
    @Resource
    private OrderMapper orderMapper;

    /** 用户 Mapper */
    @Resource
    private UserMapper userMapper;

    /** 商品 Mapper */
    @Resource
    private GoodsMapper goodsMapper;

    /** 钱包服务 */
    @Resource
    private WalletService walletService;

    /** 通知服务 */
    @Resource
    private NotificationService notificationService;

    /** 审计日志 */
    @Resource
    private AuditLogService auditLogService;

    /**
     * 订单创建后自动建群，并拉入买家、卖家。
     *
     * @param order 订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void createForOrder(OrderEntity order) {
        ChatGroupEntity exists = chatGroupMapper.selectByOrderId(order.getId());
        if (exists != null) {
            return;
        }
        ChatGroupEntity group = new ChatGroupEntity();
        group.setOrderId(order.getId());
        group.setOrderNo(order.getOrderNo());
        group.setBuyerId(order.getBuyerId());
        group.setSupplierId(order.getSupplierId());
        group.setStatus("OPEN");
        chatGroupMapper.insert(group);
        addMemberInternal(group.getId(), order.getBuyerId(), "BUYER");
        addMemberInternal(group.getId(), order.getSupplierId(), "SUPPLIER");
        systemMessage(order.getId(), "订单群已创建，请买卖双方在群内对接交付，禁止私下转账。");
    }

    /**
     * 订单状态变更时写入系统消息。
     *
     * @param orderId 订单 ID
     * @param content 内容
     */
    public void systemMessage(Long orderId, String content) {
        ChatGroupEntity group = chatGroupMapper.selectByOrderId(orderId);
        if (group == null) {
            return;
        }
        ChatMessageEntity message = new ChatMessageEntity();
        message.setGroupId(group.getId());
        message.setSenderId(null);
        message.setSenderRole("SYSTEM");
        message.setMsgType("SYSTEM");
        message.setContent(content);
        chatMessageMapper.insert(message);
    }

    /**
     * 用户发起附议时，把已关闭的群重新置为仲裁中。
     *
     * @param orderId 订单 ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void markArbitration(Long orderId) {
        ChatGroupEntity group = chatGroupMapper.selectByOrderId(orderId);
        if (group == null) {
            return;
        }
        if (!"ARBITRATION".equals(group.getStatus())) {
            chatGroupMapper.updateStatus(group.getId(), "ARBITRATION", "用户发起附议", null);
        }
        systemMessage(orderId, "用户已发起附议，群进入仲裁中，管理员、买家、卖家可继续发言。");
    }

    /**
     * 获取订单群会话。
     *
     * @param userId  当前用户 ID
     * @param role    当前角色
     * @param orderId 订单 ID
     * @return 会话
     */
    public ChatVO getByOrder(Long userId, String role, Long orderId) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        boolean admin = isAdmin(role);
        if (!admin && !userId.equals(order.getBuyerId()) && !userId.equals(order.getSupplierId())) {
            throw new BusinessException("无权进入该订单群");
        }
        ChatGroupEntity group = chatGroupMapper.selectByOrderId(orderId);
        if (group == null) {
            createForOrder(order);
            group = chatGroupMapper.selectByOrderId(orderId);
        }
        ChatVO vo = new ChatVO();
        vo.setGroup(group);
        vo.setMembers(chatMemberMapper.selectByGroup(group.getId()));
        vo.setMessages(chatMessageMapper.selectByGroup(group.getId()));
        vo.setCurrentRole(currentRole(userId, role, order));
        vo.setCanSend(admin || (!"CLOSED".equals(group.getStatus())
                && chatMemberMapper.countMember(group.getId(), userId) > 0));
        if (!admin) {
            chatReadMapper.markRead(group.getId(), userId);
        }
        return vo;
    }

    /**
     * 用户发消息。
     *
     * @param userId  用户 ID
     * @param role    角色
     * @param orderId 订单 ID
     * @param content 内容
     * @return 消息
     */
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageEntity send(Long userId, String role, Long orderId, String content) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        ChatGroupEntity group = chatGroupMapper.selectByOrderId(orderId);
        if (group == null) {
            throw new BusinessException("订单群不存在");
        }
        boolean admin = isAdmin(role);
        if (!admin && chatMemberMapper.countMember(group.getId(), userId) == 0) {
            throw new BusinessException("你不在该订单群内");
        }
        if (!admin && "CLOSED".equals(group.getStatus())) {
            throw new BusinessException("会话群已关闭，如有异议请发起附议");
        }
        checkSensitive(content);
        ChatMessageEntity message = new ChatMessageEntity();
        message.setGroupId(group.getId());
        message.setSenderId(userId);
        message.setSenderRole(currentRole(userId, role, order));
        message.setMsgType("TEXT");
        String trimmed = content.trim();
        if (trimmed.matches("(?i).*\\.(png|jpe?g|webp|gif|svg)(\\?.*)?$")) {
            message.setMsgType("IMAGE");
        }
        message.setContent(trimmed);
        chatMessageMapper.insert(message);
        return message;
    }

    /**
     * 用户参与的订单群。
     *
     * @param userId 用户 ID
     * @return 群列表
     */
    public List<ChatGroupEntity> myGroups(Long userId) {
        return chatGroupMapper.selectByUser(userId);
    }

    /**
     * 管理端群列表。
     *
     * @param status 状态
     * @param page   页码
     * @param size   条数
     * @return 分页
     */
    public PageResult<ChatGroupEntity> adminGroups(String status, int page, int size) {
        int safePage = page < 1 ? 1 : page;
        int safeSize = size < 1 ? 10 : Math.min(size, 50);
        long total = chatGroupMapper.countPage(status);
        List<ChatGroupEntity> list = chatGroupMapper.selectPage(status, (safePage - 1) * safeSize, safeSize);
        return new PageResult<ChatGroupEntity>(total, list, safePage, safeSize);
    }

    /**
     * 管理员查看群消息。
     *
     * @param groupId 群 ID
     * @return 消息列表
     */
    public List<ChatMessageEntity> adminMessages(Long groupId) {
        return chatMessageMapper.selectByGroup(groupId);
    }

    /**
     * 管理员关闭群：群关闭后订单完成，聊天记录保留。
     *
     * @param adminId 管理员 ID
     * @param groupId 群 ID
     * @param reason  关闭原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void close(Long adminId, Long groupId, String reason) {
        ChatGroupEntity group = chatGroupMapper.selectByIdForUpdate(groupId);
        if (group == null) {
            throw new BusinessException("订单群不存在");
        }
        if ("CLOSED".equals(group.getStatus())) {
            throw new BusinessException("群已关闭");
        }
        OrderEntity order = orderMapper.selectByIdForUpdate(group.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (OrderStatus.WAIT_PAY.name().equals(order.getStatus())) {
            order.setStatus(OrderStatus.CLOSED.name());
            order.setCloseReason(reason);
            orderMapper.update(order);
            goodsMapper.restoreStock(order.getGoodsId(), order.getQuantity());
        } else if (!OrderStatus.COMPLETED.name().equals(order.getStatus())
                && !OrderStatus.REFUNDED.name().equals(order.getStatus())
                && !OrderStatus.CLOSED.name().equals(order.getStatus())) {
            walletService.settleOrder(order, true);
            order.setCloseReason(reason);
            orderMapper.update(order);
        }
        chatGroupMapper.updateStatus(groupId, "CLOSED", reason, LocalDateTime.now());
        systemMessage(group.getOrderId(), "管理员已关闭订单群，订单状态更新为已完成。聊天记录永久保留。");
        auditLogService.record(adminId, "CLOSE_CHAT", "CHAT", groupId, group.getStatus(), "CLOSED");
        notificationService.send(group.getBuyerId(), "CHAT", "订单群已关闭",
                "订单 " + group.getOrderNo() + " 的会话群已关闭，订单已完成。如有异议可发起附议。", group.getOrderId());
        notificationService.send(group.getSupplierId(), "CHAT", "订单群已关闭",
                "订单 " + group.getOrderNo() + " 的会话群已关闭，订单已完成。", group.getOrderId());
    }

    /**
     * 管理员重新开启群：进入仲裁中，三方均可发言。
     *
     * @param adminId 管理员 ID
     * @param groupId 群 ID
     * @param reason  重开原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void reopen(Long adminId, Long groupId, String reason) {
        ChatGroupEntity group = chatGroupMapper.selectByIdForUpdate(groupId);
        if (group == null) {
            throw new BusinessException("订单群不存在");
        }
        chatGroupMapper.updateStatus(groupId, "ARBITRATION", reason, null);
        OrderEntity order = orderMapper.selectByIdForUpdate(group.getOrderId());
        if (order != null) {
            order.setStatus(OrderStatus.ARBITRATION.name());
            orderMapper.update(order);
        }
        systemMessage(group.getOrderId(), "管理员已重新开启订单群，进入仲裁协商，买卖双方可继续发言。");
        auditLogService.record(adminId, "REOPEN_CHAT", "CHAT", groupId, group.getStatus(), "ARBITRATION");
        notificationService.send(group.getBuyerId(), "CHAT", "订单群已重新开启",
                "订单 " + group.getOrderNo() + " 已重新开启群聊，请与卖家/管理员协商。", group.getOrderId());
        notificationService.send(group.getSupplierId(), "CHAT", "订单群已重新开启",
                "订单 " + group.getOrderNo() + " 已重新开启群聊，请与买家/管理员协商。", group.getOrderId());
    }

    /**
     * 管理员拉人进群，只允许拉管理员/客服，避免买卖双方互加好友。
     *
     * @param adminId 管理员 ID
     * @param groupId 群 ID
     * @param userId  目标用户 ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void addMember(Long adminId, Long groupId, Long userId) {
        ChatGroupEntity group = chatGroupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException("订单群不存在");
        }
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!UserRole.ADMIN.name().equals(user.getRole()) && !UserRole.CS.name().equals(user.getRole())) {
            throw new BusinessException("只能拉管理员或客服进群");
        }
        addMemberInternal(groupId, userId, user.getRole());
        systemMessage(group.getOrderId(), "管理员 " + user.getNickname() + " 已加入订单群。");
        auditLogService.record(adminId, "ADD_CHAT_MEMBER", "CHAT", groupId, null, "用户 " + userId);
    }

    /**
     * 写入群成员。
     *
     * @param groupId 群 ID
     * @param userId  用户 ID
     * @param role    角色
     */
    private void addMemberInternal(Long groupId, Long userId, String role) {
        ChatMemberEntity member = new ChatMemberEntity();
        member.setGroupId(groupId);
        member.setUserId(userId);
        member.setMemberRole(role);
        chatMemberMapper.insert(member);
    }

    /**
     * 判断当前用户角色。
     *
     * @param userId 用户 ID
     * @param role   登录角色
     * @param order  订单
     * @return 群内角色
     */
    private String currentRole(Long userId, String role, OrderEntity order) {
        if (isAdmin(role)) {
            return role;
        }
        return userId.equals(order.getBuyerId()) ? "BUYER" : "SUPPLIER";
    }

    /**
     * 判断是否管理员/客服。
     *
     * @param role 角色
     * @return 是否
     */
    private boolean isAdmin(String role) {
        return UserRole.ADMIN.name().equals(role) || UserRole.CS.name().equals(role);
    }

    /**
     * 敏感词校验。
     *
     * @param content 内容
     */
    private void checkSensitive(String content) {
        String text = content == null ? "" : content;
        if (PHONE_PATTERN.matcher(text).find()) {
            throw new BusinessException("消息包含手机号，已被拦截，请通过平台沟通");
        }
        for (String word : SENSITIVE_WORDS) {
            if (text.contains(word)) {
                throw new BusinessException("消息包含敏感联系方式，已被拦截");
            }
        }
    }
}
