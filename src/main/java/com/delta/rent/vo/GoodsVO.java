package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品信息返回对象。
 */
@Data
public class GoodsVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 商品 ID */
    private Long id;

    /** 供方 ID */
    private Long supplierId;

    /** 供方昵称 */
    private String supplierName;

    /** 供方头像 */
    private String supplierAvatar;

    /** 商品类型 */
    private String type;

    /** 类型中文名 */
    private String typeLabel;

    /** 标题 */
    private String title;

    /** 副标题 */
    private String subtitle;

    /** 描述 */
    private String description;

    /** 单价 */
    private BigDecimal price;

    /** 单位 */
    private String unit;

    /** 库存 */
    private Integer stock;

    /** 押金 */
    private BigDecimal deposit;

    /** 最小购买量 */
    private Integer minQty;

    /** 交付说明 */
    private String deliveryDesc;

    /** 租期选项 */
    private String durationOptions;

    /** 保底说明 */
    private String guaranteeDesc;

    /** 图片列表 */
    private List<String> images;

    /** 状态 */
    private String status;

    /** 状态中文名 */
    private String statusLabel;

    /** 审核备注 */
    private String auditRemark;

    /** 置顶权重 */
    private Integer sortWeight;

    /** 哈夫币数量（万） */
    private Long coinAmount;

    /** 兑换比例：1 元 = N 万哈夫币 */
    private BigDecimal exchangeRate;

    /** 标签列表 */
    private List<String> tags;

    /** 是否可租 */
    private Boolean canRent;

    /** 是否可售 */
    private Boolean canSale;

    /** 交付时长（分钟） */
    private Integer deliveryMinutes;

    /** 分几天交付 */
    private Integer deliveryDays;

    /** KD */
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

    /** 皮肤列表 */
    private List<String> skins;

    /** 枪皮列表 */
    private List<String> gunSkins;

    /** 登录方式 */
    private String loginMethod;

    /** 任务代练类型 */
    private String missionType;

    /** 任务起始进度 */
    private String startProgress;

    /** 任务目标进度 */
    private String targetProgress;

    /** 交付周期 */
    private String deliveryCycle;

    /** 当日可接任务上限 */
    private Integer dailyLimit;

    /** 任务套餐 */
    private String taskPackages;

    /** 赔付方案 */
    private String compensationPlan;

    /** 赔付服务费率 */
    private BigDecimal compensationFeeRate;

    /** 租期套餐 JSON */
    private String rentPackages;

    /** 收藏数 */
    private Integer favoriteCount;

    /** 参考售价（后端按比例计算） */
    private BigDecimal referencePrice;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
