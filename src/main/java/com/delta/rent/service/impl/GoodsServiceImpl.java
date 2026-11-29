package com.delta.rent.service.impl;

import com.delta.rent.common.BusinessException;
import com.delta.rent.common.PageResult;
import com.delta.rent.dto.GoodsAuditDTO;
import com.delta.rent.dto.GoodsCreateDTO;
import com.delta.rent.dto.GoodsQueryDTO;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.entity.GoodsEntity;
import com.delta.rent.entity.UserEntity;
import com.delta.rent.enums.GoodsStatus;
import com.delta.rent.enums.GoodsType;
import com.delta.rent.enums.UserRole;
import com.delta.rent.mapper.GoodsMapper;
import com.delta.rent.mapper.FavoriteMapper;
import com.delta.rent.mapper.UserMapper;
import com.delta.rent.service.AuditLogService;
import com.delta.rent.service.ConfigService;
import com.delta.rent.service.GoodsService;
import com.delta.rent.service.NotificationService;
import com.delta.rent.service.RedisService;
import com.delta.rent.util.JsonUtil;
import com.delta.rent.vo.GoodsVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品服务实现。
 *
 * <p>Redis 只缓存商品列表和详情，商品、库存等主数据仍以 MySQL 为准。</p>
 */
@Service
public class GoodsServiceImpl implements GoodsService {

    /** 商品列表缓存时间：60 秒 */
    private static final long LIST_CACHE_SECONDS = 60L;

    /** 商品详情缓存时间：120 秒 */
    private static final long DETAIL_CACHE_SECONDS = 120L;

    /** 商品 Mapper */
    @Resource
    private GoodsMapper goodsMapper;

    /** 用户 Mapper */
    @Resource
    private UserMapper userMapper;

    /** 收藏 Mapper */
    @Resource
    private FavoriteMapper favoriteMapper;

    /** Redis 服务 */
    @Resource
    private RedisService redisService;

    /** JSON 工具 */
    @Resource
    private ObjectMapper objectMapper;

    /** 配置服务 */
    @Resource
    private ConfigService configService;

    /** 通知服务 */
    @Resource
    private NotificationService notificationService;

    /** 审计日志服务 */
    @Resource
    private AuditLogService auditLogService;

    /**
     * 前台商品列表，只返回已上架商品，优先读 Redis 缓存。
     *
     * @param query 查询参数
     * @return 商品分页
     */
    @Override
    public PageResult<GoodsVO> list(GoodsQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        String version = getListVersion();
        String key = "goods:list:v" + version + ":" + safe(query.getType()) + ":" + safe(query.getKeyword())
                + ":" + page + ":" + size;
        String cached = redisService.get(key);
        if (cached != null && cached.length() > 0) {
            try {
                return objectMapper.readValue(cached, new TypeReference<PageResult<GoodsVO>>() {
                });
            } catch (Exception e) {
                redisService.delete(key);
            }
        }
        long total = goodsMapper.countPage(query.getType(), query.getKeyword(), GoodsStatus.ON_SALE.name(), null);
        List<GoodsEntity> goodsList = goodsMapper.selectPage(query.getType(), query.getKeyword(),
                GoodsStatus.ON_SALE.name(), null, query.offset(), size);
        List<GoodsVO> list = new ArrayList<GoodsVO>();
        for (GoodsEntity goods : goodsList) {
            list.add(toVO(goods));
        }
        PageResult<GoodsVO> result = new PageResult<GoodsVO>(total, list, page, size);
        try {
            redisService.set(key, objectMapper.writeValueAsString(result), LIST_CACHE_SECONDS);
        } catch (Exception e) {
            // 缓存失败不影响主流程
        }
        return result;
    }

    /**
     * 商品详情，优先读 Redis 缓存。
     *
     * @param id 商品 ID
     * @return 商品详情
     */
    @Override
    public GoodsVO detail(Long id) {
        String key = "goods:detail:" + id;
        String cached = redisService.get(key);
        if (cached != null && cached.length() > 0) {
            try {
                return objectMapper.readValue(cached, GoodsVO.class);
            } catch (Exception e) {
                redisService.delete(key);
            }
        }
        GoodsEntity goods = getEntity(id);
        GoodsVO vo = toVO(goods);
        try {
            redisService.set(key, objectMapper.writeValueAsString(vo), DETAIL_CACHE_SECONDS);
        } catch (Exception e) {
            // 缓存失败不影响主流程
        }
        return vo;
    }

    /**
     * 发布商品，状态为待审核。
     *
     * @param supplierId 供方 ID
     * @param dto        商品参数
     * @return 商品详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GoodsVO create(Long supplierId, GoodsCreateDTO dto) {
        GoodsType type = parseType(dto.getType());
        GoodsEntity goods = new GoodsEntity();
        goods.setSupplierId(supplierId);
        goods.setType(type.name());
        fillGoods(goods, dto, type);
        goods.setStatus(GoodsStatus.PENDING.name());
        goods.setSortWeight(0);
        goodsMapper.insert(goods);
        evictListCache();
        return detail(goods.getId());
    }

    /**
     * 管理员发布商品，可直接上架并指定供方。
     *
     * @param adminId 管理员 ID
     * @param dto     商品参数
     * @return 商品详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GoodsVO adminCreate(Long adminId, GoodsCreateDTO dto) {
        if (dto.getSupplierId() == null) {
            throw new BusinessException("请选择商品归属供方");
        }
        UserEntity supplier = userMapper.selectById(dto.getSupplierId());
        if (supplier == null || !UserRole.SUPPLIER.name().equals(supplier.getRole())) {
            throw new BusinessException("归属供方不存在或角色不正确");
        }
        GoodsType type = parseType(dto.getType());
        GoodsEntity goods = new GoodsEntity();
        goods.setSupplierId(supplier.getId());
        goods.setType(type.name());
        fillGoods(goods, dto, type);
        goods.setStatus(GoodsStatus.ON_SALE.name());
        goods.setSortWeight(0);
        goods.setAuditRemark("管理员发布，直接上架");
        goodsMapper.insert(goods);
        evictListCache();
        auditLogService.record(adminId, "ADMIN_CREATE_GOODS", "GOODS", goods.getId(), null,
                "管理员发布商品：" + goods.getTitle());
        return detail(goods.getId());
    }

    /**
     * 管理员冻结商品：前台隐藏、不能新建订单，已有订单继续履约。
     *
     * @param adminId 管理员 ID
     * @param id      商品 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freeze(Long adminId, Long id) {
        GoodsEntity goods = getEntity(id);
        String before = goods.getStatus();
        goodsMapper.updateStatus(id, GoodsStatus.FROZEN.name(), "管理员冻结：" + goods.getAuditRemark());
        evictListCache();
        redisService.delete("goods:detail:" + id);
        auditLogService.record(adminId, "FREEZE_GOODS", "GOODS", id, before, GoodsStatus.FROZEN.name());
        notificationService.send(goods.getSupplierId(), "GOODS", "商品被冻结",
                "商品「" + goods.getTitle() + "」已被平台冻结，前台不可见且不能新建订单。", id);
    }

    /**
     * 管理员强制下架商品，卖家不能自行恢复。
     *
     * @param adminId 管理员 ID
     * @param id      商品 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceOff(Long adminId, Long id) {
        GoodsEntity goods = getEntity(id);
        String before = goods.getStatus();
        goodsMapper.updateStatus(id, GoodsStatus.FORCE_OFF.name(), "管理员强制下架：" + goods.getAuditRemark());
        evictListCache();
        redisService.delete("goods:detail:" + id);
        auditLogService.record(adminId, "FORCE_OFF_GOODS", "GOODS", id, before, GoodsStatus.FORCE_OFF.name());
        notificationService.send(goods.getSupplierId(), "GOODS", "商品被强制下架",
                "商品「" + goods.getTitle() + "」已被平台强制下架，如需继续经营请修改后重新发布审核。", id);
    }

    /**
     * 编辑商品，编辑后重新进入待审核状态。
     *
     * @param supplierId 供方 ID
     * @param id         商品 ID
     * @param dto        商品参数
     * @return 商品详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GoodsVO update(Long supplierId, Long id, GoodsCreateDTO dto) {
        GoodsEntity goods = getEntity(id);
        if (!supplierId.equals(goods.getSupplierId())) {
            throw new BusinessException("只能编辑自己的商品");
        }
        if (GoodsStatus.FROZEN.name().equals(goods.getStatus())
                || GoodsStatus.FORCE_OFF.name().equals(goods.getStatus())) {
            throw new BusinessException("商品已被平台冻结/强制下架，不能编辑");
        }
        GoodsType type = parseType(dto.getType());
        fillGoods(goods, dto, type);
        goods.setStatus(GoodsStatus.PENDING.name());
        goods.setAuditRemark("");
        goodsMapper.update(goods);
        evictListCache();
        redisService.delete("goods:detail:" + id);
        return detail(id);
    }

    /**
     * 下架商品。
     *
     * @param supplierId 供方 ID
     * @param id         商品 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offShelf(Long supplierId, Long id) {
        GoodsEntity goods = getEntity(id);
        if (!supplierId.equals(goods.getSupplierId())) {
            throw new BusinessException("只能下架自己的商品");
        }
        if (GoodsStatus.FROZEN.name().equals(goods.getStatus())
                || GoodsStatus.FORCE_OFF.name().equals(goods.getStatus())) {
            throw new BusinessException("商品已被平台冻结/强制下架，不能操作");
        }
        goodsMapper.updateStatus(id, GoodsStatus.OFF_SALE.name(), goods.getAuditRemark());
        evictListCache();
        redisService.delete("goods:detail:" + id);
    }

    /**
     * 供方我的商品。
     *
     * @param supplierId 供方 ID
     * @param status     状态
     * @param query      分页
     * @return 商品分页
     */
    @Override
    public PageResult<GoodsVO> myGoods(Long supplierId, String status, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = goodsMapper.countPage(null, null, status, supplierId);
        List<GoodsEntity> goodsList = goodsMapper.selectPage(null, null, status, supplierId, query.offset(), size);
        List<GoodsVO> list = new ArrayList<GoodsVO>();
        for (GoodsEntity goods : goodsList) {
            list.add(toVO(goods));
        }
        return new PageResult<GoodsVO>(total, list, page, size);
    }

    /**
     * 管理员商品列表。
     *
     * @param status  状态
     * @param keyword 关键词
     * @param query   分页
     * @return 商品分页
     */
    @Override
    public PageResult<GoodsVO> adminList(String status, String keyword, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = goodsMapper.countPage(null, keyword, status, null);
        List<GoodsEntity> goodsList = goodsMapper.selectPage(null, keyword, status, null, query.offset(), size);
        List<GoodsVO> list = new ArrayList<GoodsVO>();
        for (GoodsEntity goods : goodsList) {
            list.add(toVO(goods));
        }
        return new PageResult<GoodsVO>(total, list, page, size);
    }

    /**
     * 我的收藏商品。
     *
     * @param userId 用户 ID
     * @param type   商品类型
     * @param query  分页
     * @return 商品分页
     */
    @Override
    public PageResult<GoodsVO> favoriteGoods(Long userId, String type, PageQueryDTO query) {
        int page = query.safePage();
        int size = query.safeSize();
        long total = favoriteMapper.countGoodsPage(userId, type);
        List<GoodsEntity> goodsList = favoriteMapper.selectGoodsPage(userId, type, query.offset(), size);
        List<GoodsVO> list = new ArrayList<GoodsVO>();
        for (GoodsEntity goods : goodsList) {
            list.add(toVO(goods));
        }
        return new PageResult<GoodsVO>(total, list, page, size);
    }

    /**
     * 审核商品。
     *
     * @param id  商品 ID
     * @param dto 审核参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, GoodsAuditDTO dto) {
        GoodsEntity goods = getEntity(id);
        String status = Boolean.TRUE.equals(dto.getPass()) ? GoodsStatus.ON_SALE.name() : GoodsStatus.REJECTED.name();
        goodsMapper.updateStatus(id, status, dto.getRemark());
        evictListCache();
        redisService.delete("goods:detail:" + goods.getId());
        notificationService.send(goods.getSupplierId(), "GOODS",
                Boolean.TRUE.equals(dto.getPass()) ? "商品审核通过" : "商品审核驳回",
                "商品「" + goods.getTitle() + "」" + (Boolean.TRUE.equals(dto.getPass()) ? "已上架" : "被驳回：" + dto.getRemark()),
                goods.getId());
    }

    /**
     * 设置置顶权重。
     *
     * @param id     商品 ID
     * @param weight 权重
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void top(Long id, Integer weight) {
        getEntity(id);
        goodsMapper.updateSortWeight(id, weight == null ? 0 : weight);
        evictListCache();
        redisService.delete("goods:detail:" + id);
    }

    /**
     * 获取商品实体。
     *
     * @param id 商品 ID
     * @return 商品实体
     */
    @Override
    public GoodsEntity getEntity(Long id) {
        GoodsEntity goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        return goods;
    }

    /**
     * 填充商品字段。
     *
     * @param goods 商品
     * @param dto   参数
     * @param type  类型
     */
    private void fillGoods(GoodsEntity goods, GoodsCreateDTO dto, GoodsType type) {
        if (dto.getImages() != null && dto.getImages().size() > 8) {
            throw new BusinessException("商品图片最多 8 张");
        }
        goods.setType(type.name());
        goods.setTitle(dto.getTitle());
        goods.setSubtitle(dto.getSubtitle());
        goods.setDescription(dto.getDescription());
        BigDecimal rate = configService.getExchangeRate();
        long coinAmount = dto.getCoinAmount() == null ? 0L : dto.getCoinAmount();
        BigDecimal price = dto.getPrice().setScale(2, RoundingMode.HALF_UP);
        if (coinAmount > 0) {
            if (coinAmount < configService.getMinCoinAmount()) {
                throw new BusinessException("哈夫币数量不能低于 " + configService.getMinCoinAmount() + " 万");
            }
            if (type == GoodsType.COIN_SALE) {
                price = new BigDecimal(coinAmount).divide(rate, 2, RoundingMode.HALF_UP);
            }
        }
        goods.setCoinAmount(coinAmount);
        goods.setExchangeRate(rate);
        goods.setPrice(price);
        goods.setUnit(dto.getUnit() == null || dto.getUnit().length() == 0 ? type.getDefaultUnit() : dto.getUnit());
        goods.setStock(dto.getStock());
        goods.setDeposit(dto.getDeposit() == null ? BigDecimal.ZERO : dto.getDeposit().setScale(2, RoundingMode.HALF_UP));
        goods.setMinQty(dto.getMinQty() == null ? 1 : dto.getMinQty());
        goods.setDeliveryDesc(dto.getDeliveryDesc());
        goods.setDurationOptions(dto.getDurationOptions());
        goods.setGuaranteeDesc(dto.getGuaranteeDesc());
        goods.setImages(JsonUtil.toJson(dto.getImages()));
        goods.setTags(joinCsv(dto.getTags()));
        goods.setSkins(joinCsv(dto.getSkins()));
        goods.setGunSkins(joinCsv(dto.getGunSkins()));
        goods.setCanRent(toInt(dto.getCanRent(), type == GoodsType.ACCOUNT_RENT));
        goods.setCanSale(toInt(dto.getCanSale(), type == GoodsType.COIN_SALE));
        goods.setDeliveryMinutes(dto.getDeliveryMinutes() == null ? 5 : dto.getDeliveryMinutes());
        goods.setDeliveryDays(dto.getDeliveryDays() == null ? 1 : dto.getDeliveryDays());
        goods.setKd(dto.getKd());
        goods.setRankName(dto.getRankName());
        goods.setGameLevel(dto.getGameLevel() == null ? 0 : dto.getGameLevel());
        goods.setSpecialForces(dto.getSpecialForces());
        goods.setInsuranceGrid(dto.getInsuranceGrid());
        goods.setHelmetLevel(dto.getHelmetLevel());
        goods.setArmorLevel(dto.getArmorLevel());
        goods.setRedEgg(dto.getRedEgg());
        goods.setLoginMethod(dto.getLoginMethod());
        goods.setMissionType(dto.getMissionType());
        goods.setStartProgress(dto.getStartProgress());
        goods.setTargetProgress(dto.getTargetProgress());
        goods.setDeliveryCycle(dto.getDeliveryCycle() == null ? "普通" : dto.getDeliveryCycle());
        goods.setDailyLimit(dto.getDailyLimit() == null ? 0 : dto.getDailyLimit());
        goods.setTaskPackages(dto.getTaskPackages());
        String plan = dto.getCompensationPlan() == null ? "普通赔付" : dto.getCompensationPlan();
        goods.setCompensationPlan(plan);
        BigDecimal feeRate = dto.getCompensationFeeRate();
        if (feeRate == null) {
            feeRate = "全额包赔".equals(plan) ? new BigDecimal("8") : BigDecimal.ZERO;
        }
        goods.setCompensationFeeRate(feeRate);
        goods.setRentPackages(dto.getRentPackages());
        goods.setFavoriteCount(0);
    }

    /**
     * 解析商品类型。
     *
     * @param type 类型字符串
     * @return 商品类型
     */
    private GoodsType parseType(String type) {
        try {
            return GoodsType.valueOf(type);
        } catch (Exception e) {
            throw new BusinessException("商品类型不合法");
        }
    }

    /**
     * 实体转 VO。
     *
     * @param goods 商品实体
     * @return 商品 VO
     */
    public GoodsVO toVO(GoodsEntity goods) {
        GoodsVO vo = new GoodsVO();
        BeanUtils.copyProperties(goods, vo);
        vo.setImages(JsonUtil.toList(goods.getImages()));
        vo.setTags(splitCsv(goods.getTags()));
        vo.setSkins(splitCsv(goods.getSkins()));
        vo.setGunSkins(splitCsv(goods.getGunSkins()));
        vo.setCanRent(goods.getCanRent() != null && goods.getCanRent() == 1);
        vo.setCanSale(goods.getCanSale() != null && goods.getCanSale() == 1);
        BigDecimal rate = goods.getExchangeRate() == null ? configService.getExchangeRate() : goods.getExchangeRate();
        if (goods.getCoinAmount() != null && goods.getCoinAmount() > 0 && rate.compareTo(BigDecimal.ZERO) > 0) {
            vo.setReferencePrice(new BigDecimal(goods.getCoinAmount()).divide(rate, 2, RoundingMode.HALF_UP));
        } else {
            vo.setReferencePrice(goods.getPrice());
        }
        try {
            vo.setTypeLabel(GoodsType.valueOf(goods.getType()).getLabel());
        } catch (Exception e) {
            vo.setTypeLabel(goods.getType());
        }
        try {
            vo.setStatusLabel(GoodsStatus.valueOf(goods.getStatus()).getLabel());
        } catch (Exception e) {
            vo.setStatusLabel(goods.getStatus());
        }
        if (goods.getSupplierName() == null) {
            UserEntity supplier = userMapper.selectById(goods.getSupplierId());
            if (supplier != null) {
                vo.setSupplierName(supplier.getNickname());
                vo.setSupplierAvatar(supplier.getAvatar());
            }
        }
        return vo;
    }

    /**
     * 集合转 CSV。
     *
     * @param values 集合
     * @return CSV
     */
    private String joinCsv(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            if (value == null || value.trim().length() == 0) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(",");
            }
            builder.append(value.trim());
        }
        return builder.toString();
    }

    /**
     * CSV 转集合。
     *
     * @param csv CSV
     * @return 集合
     */
    private List<String> splitCsv(String csv) {
        List<String> values = new ArrayList<String>();
        if (csv == null || csv.trim().length() == 0) {
            return values;
        }
        String[] parts = csv.split(",");
        for (String part : parts) {
            if (part.trim().length() > 0) {
                values.add(part.trim());
            }
        }
        return values;
    }

    /**
     * Boolean 转 0/1。
     *
     * @param value        布尔值
     * @param defaultValue 默认值
     * @return 0/1
     */
    private Integer toInt(Boolean value, boolean defaultValue) {
        boolean result = value == null ? defaultValue : value;
        return result ? 1 : 0;
    }

    /**
     * 获取商品列表缓存版本号。
     *
     * @return 版本号
     */
    private String getListVersion() {
        String version = redisService.get("goods:list:version");
        if (version == null || version.length() == 0) {
            version = "0";
            redisService.set("goods:list:version", version, 24L * 60L * 60L);
        }
        return version;
    }

    /**
     * 商品变更后切换列表缓存版本，让旧缓存自然过期。
     */
    private void evictListCache() {
        redisService.set("goods:list:version", String.valueOf(System.currentTimeMillis()), 24L * 60L * 60L);
    }

    /**
     * 将 null 转成空字符串，便于拼接缓存 key。
     *
     * @param value 字符串
     * @return 安全字符串
     */
    private String safe(String value) {
        return value == null ? "" : value;
    }
}
