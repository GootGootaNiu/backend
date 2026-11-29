package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品发布/编辑请求参数。
 *
 * <p>普通供方发布后进入待审核；管理员发布可直接上架，并可指定 supplierId。</p>
 */
@Data
public class GoodsCreateDTO {

    /** 管理员发布时指定的供方 ID（普通供方忽略） */
    private Long supplierId;

    /** 商品类型：COIN_SALE/MISSION/BOOST/ACCOUNT_RENT */
    @NotBlank(message = "请选择商品类型")
    private String type;

    /** 商品标题 */
    @NotBlank(message = "请输入商品标题")
    @Size(max = 120, message = "标题最多 120 个字符")
    private String title;

    /** 副标题 */
    @Size(max = 200, message = "副标题最多 200 个字符")
    private String subtitle;

    /** 详细描述 */
    private String description;

    /** 单价/参考售价 */
    @NotNull(message = "请输入单价")
    @DecimalMin(value = "0.01", message = "单价必须大于 0")
    private BigDecimal price;

    /** 计价单位 */
    private String unit;

    /** 库存/可接单数 */
    @NotNull(message = "请输入库存")
    @Min(value = 1, message = "库存至少为 1")
    private Integer stock;

    /** 押金 */
    @DecimalMin(value = "0.00", message = "押金不能为负数")
    private BigDecimal deposit;

    /** 最小购买量 */
    @Min(value = 1, message = "最小购买量至少为 1")
    private Integer minQty;

    /** 交付说明 */
    @Size(max = 255, message = "交付说明最多 255 个字符")
    private String deliveryDesc;

    /** 租期选项，格式：1小时:1,3小时:3,包夜:8 */
    private String durationOptions;

    /** 保底/包赔说明 */
    @Size(max = 255, message = "保底说明最多 255 个字符")
    private String guaranteeDesc;

    /** 图片地址列表，最多 8 张 */
    private List<String> images;

    /** 哈夫币数量（万） */
    @Min(value = 0, message = "哈夫币数量不能为负数")
    private Long coinAmount;

    /** 标签名称列表 */
    private List<String> tags;

    /** 是否可租 */
    private Boolean canRent;

    /** 是否可售 */
    private Boolean canSale;

    /** 交付时长（分钟） */
    private Integer deliveryMinutes;

    /** 分几天交付（哈夫币可拆天交付） */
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

    /** 赔付服务费率（百分比） */
    private BigDecimal compensationFeeRate;

    /** 租期套餐 JSON 字符串 */
    private String rentPackages;
}
