package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体，对应表 t_goods。
 *
 * <p>四类业务共用该表：哈夫币出售、哈夫币出租、跑刀代肝、账号租赁。
 * 账号类字段和哈夫币字段允许为空，由 type 决定使用哪些字段。</p>
 */
@Data
public class GoodsEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 供方用户 ID */
    private Long supplierId;

    /** 商品类型：COIN_SALE/MISSION/BOOST/ACCOUNT_RENT */
    private String type;

    /** 商品标题 */
    private String title;

    /** 副标题 */
    private String subtitle;

    /** 详细描述 */
    private String description;

    /** 参考售价/租金 */
    private BigDecimal price;

    /** 计价单位 */
    private String unit;

    /** 库存/可接单数 */
    private Integer stock;

    /** 押金 */
    private BigDecimal deposit;

    /** 最小购买量 */
    private Integer minQty;

    /** 交付说明 */
    private String deliveryDesc;

    /** 租期选项，格式：1小时:1,3小时:3,包夜:8 */
    private String durationOptions;

    /** 保底/包赔说明 */
    private String guaranteeDesc;

    /** 图片地址 JSON 数组字符串 */
    private String images;

    /** 状态：PENDING/ON_SALE/FROZEN/FORCE_OFF/OFF_SALE/REJECTED */
    private String status;

    /** 审核备注 */
    private String auditRemark;

    /** 置顶权重 */
    private Integer sortWeight;

    /** 哈夫币数量（单位：万） */
    private Long coinAmount;

    /** 发布时兑换比例：1 元 = N 万哈夫币 */
    private BigDecimal exchangeRate;

    /** 标签 CSV */
    private String tags;

    /** 是否可租 */
    private Integer canRent;

    /** 是否可售 */
    private Integer canSale;

    /** 交付时长（分钟） */
    private Integer deliveryMinutes;

    /** 分几天交付 */
    private Integer deliveryDays;

    /** KD 值 */
    private String kd;

    /** 段位 */
    private String rankName;

    /** 游戏等级 */
    private Integer gameLevel;

    /** 特勤处 */
    private String specialForces;

    /** 保险格 */
    private String insuranceGrid;

    /** 头盔等级 */
    private String helmetLevel;

    /** 护甲等级 */
    private String armorLevel;

    /** 红蛋 */
    private String redEgg;

    /** 皮肤 CSV */
    private String skins;

    /** 枪皮 CSV */
    private String gunSkins;

    /** 登录方式 */
    private String loginMethod;

    /** 任务代练类型：保险箱/部门/通行证/命运契约/烽火等级/排位上分 */
    private String missionType;

    /** 任务起始进度 */
    private String startProgress;

    /** 任务目标进度 */
    private String targetProgress;

    /** 交付周期：普通/加急 */
    private String deliveryCycle;

    /** 当日可接任务上限 */
    private Integer dailyLimit;

    /** 任务套餐配置 */
    private String taskPackages;

    /** 赔付方案 */
    private String compensationPlan;

    /** 赔付服务费率（百分比） */
    private BigDecimal compensationFeeRate;

    /** 租期套餐 JSON */
    private String rentPackages;

    /** 收藏数 */
    private Integer favoriteCount;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 供方昵称（关联查询字段，非表字段） */
    private String supplierName;

    /** 供方头像（关联查询字段，非表字段） */
    private String supplierAvatar;
}
