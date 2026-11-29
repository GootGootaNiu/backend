package com.delta.rent.config;

import com.delta.rent.entity.BannerEntity;
import com.delta.rent.entity.GoodsEntity;
import com.delta.rent.entity.SysConfigEntity;
import com.delta.rent.entity.TagEntity;
import com.delta.rent.entity.UserEntity;
import com.delta.rent.entity.WalletEntity;
import com.delta.rent.mapper.BannerMapper;
import com.delta.rent.mapper.GoodsMapper;
import com.delta.rent.mapper.SysConfigMapper;
import com.delta.rent.mapper.TagMapper;
import com.delta.rent.mapper.UserMapper;
import com.delta.rent.mapper.WalletMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 演示数据初始化器。
 *
 * <p>首次启动时自动创建默认账号、钱包、示例商品和系统配置。
 * 账号密码使用 BCrypt 加密，不在 SQL 中硬编码。</p>
 */
@Slf4j
@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    /** 用户 Mapper */
    @Resource
    private UserMapper userMapper;

    /** 钱包 Mapper */
    @Resource
    private WalletMapper walletMapper;

    /** 商品 Mapper */
    @Resource
    private GoodsMapper goodsMapper;

    /** 配置 Mapper */
    @Resource
    private SysConfigMapper sysConfigMapper;

    /** 标签 Mapper */
    @Resource
    private TagMapper tagMapper;

    /** 轮播图 Mapper */
    @Resource
    private BannerMapper bannerMapper;

    /** 密码加密器 */
    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 应用启动后执行初始化。
     *
     * @param args 启动参数
     * @throws Exception 初始化异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) throws Exception {
        if (userMapper.countAll() > 0) {
            log.info("数据库已存在用户，跳过演示数据初始化");
            return;
        }
        UserEntity admin = createUser("admin", "123456", "平台管理员", "ADMIN", 0);
        UserEntity buyer = createUser("buyer", "buyer123", "三角洲老兵", "BUYER", 20000);
        UserEntity supplier = createUser("supplier", "supplier123", "靠谱币商", "SUPPLIER", 5000);
        UserEntity supplier2 = createUser("supplier2", "supplier123", "王牌打手", "SUPPLIER", 5000);
        createUser("cs", "cs123", "客服小助手", "CS", 0);

        createTag("保险9格", "保险", "#22c55e", 10);
        createTag("黑鹰段位", "段位", "#f59e0b", 9);
        createTag("低价急租", "特色", "#ef4444", 8);
        createTag("纯币号", "特色", "#22d3ee", 7);
        createTag("实名认证", "特色", "#3b82f6", 6);
        createTag("秒发", "特色", "#22c55e", 5);
        createTag("押金可退", "特色", "#a78bfa", 4);
        createTag("全额包赔", "赔付", "#f97316", 3);

        BannerEntity banner = new BannerEntity();
        banner.setTitle("三角洲资产 安全撮合平台");
        banner.setSubtitle("哈夫币出售 / 任务代练 / 跑刀代肝 / 账号租赁，平台担保资金");
        banner.setButtonText("立即选购");
        banner.setLinkUrl("/goods?type=COIN_SALE");
        banner.setImageUrl("/uploads/demo/banner.svg");
        banner.setSort(1);
        banner.setStatus(1);
        bannerMapper.insert(banner);

        createGoods(supplier, "COIN_SALE", "哈夫币 1000 万 秒发",
                "纯手工跑刀，5 分钟内游戏内转账", new BigDecimal("25.00"), "份", 100,
                BigDecimal.ZERO, 1, "下单后 5 分钟内交付，全程录屏",
                "",
                "1000万哈夫币，纯绿跑刀，支持小额试单",
                "/uploads/demo/coin.svg");
        createGoods(supplier, "COIN_SALE", "哈夫币 5000 万 大额优惠",
                "大额批量，价格可谈，老客优先", new BigDecimal("125.00"), "份", 50,
                BigDecimal.ZERO, 1, "大额订单 15 分钟内交付",
                "",
                "5000万哈夫币，适合冲仓库、做任务",
                "/uploads/demo/coin.svg");
        createGoods(supplier, "COIN_SALE", "哈夫币 2000 万 稳定供货",
                "工作室稳定供货，支持分批交付", new BigDecimal("50.00"), "份", 80,
                BigDecimal.ZERO, 1, "10 分钟内交付", "", "全程录屏，支持小额试单",
                "/uploads/demo/coin.svg");
        createGoods(supplier, "COIN_SALE", "哈夫币 3000 万 急单秒发",
                "急单优先，夜班可交付", new BigDecimal("75.00"), "份", 60,
                BigDecimal.ZERO, 1, "5 分钟内交付", "", "急单秒发，超时赔付",
                "/uploads/demo/coin.svg");
        createGoods(supplier, "COIN_SALE", "哈夫币 1000 万 新手试单",
                "新人试单专用，小额友好", new BigDecimal("25.00"), "份", 120,
                BigDecimal.ZERO, 1, "10 分钟内交付", "", "新手友好，支持分次交付",
                "/uploads/demo/coin.svg");
        createGoods(supplier, "COIN_SALE", "哈夫币 10000 万 大额批发",
                "大额批发，专属客服对接", new BigDecimal("250.00"), "份", 20,
                BigDecimal.ZERO, 1, "30 分钟内交付", "", "大额专属通道，全程录屏",
                "/uploads/demo/coin.svg");
        createGoods(supplier, "MISSION", "任务代练 保险箱收集 3×3 全包",
                "账号托管式代肝，完成保险箱收集者任务", new BigDecimal("68.00"), "单", 20,
                BigDecimal.ZERO, 1, "接单后 24 小时内完成，阶段性上传进度截图",
                "",
                "未完成按进度退款，全程录屏留痕",
                "/uploads/demo/mission.svg");
        createGoods(supplier, "MISSION", "任务代练 赛季通行证满级",
                "通行证周任务、挑战任务全包", new BigDecimal("128.00"), "单", 10,
                BigDecimal.ZERO, 1, "接单后 3 天内完成，每日同步进度",
                "",
                "按目标等级结算，未达标补单",
                "/uploads/demo/mission.svg");
        createGoods(supplier2, "BOOST", "跑刀刷币 1000 万保底",
                "专业打手，效率稳定，未达标补单", new BigDecimal("88.00"), "单", 20,
                BigDecimal.ZERO, 1, "接单后 24 小时内完成，定时同步进度",
                "",
                "未达到保底数量免费补单，封号包赔需另购",
                "/uploads/demo/boost.svg");
        createGoods(supplier2, "BOOST", "通行证代肝 本周满级",
                "每日进度截图，支持指定任务", new BigDecimal("128.00"), "单", 10,
                BigDecimal.ZERO, 1, "每周日 22:00 前完成",
                "",
                "按约定任务量结算，未完成按比例退款",
                "/uploads/demo/boost.svg");
        createGoods(supplier2, "ACCOUNT_RENT", "高仓库成品号 7 天",
                "满级仓库，主流皮肤齐全，押金可退", new BigDecimal("45.00"), "天", 5,
                new BigDecimal("300.00"), 1, "下单后 10 分钟内发号",
                "3天:3,7天:7,14天:14",
                "租期内禁止开挂，违规扣除押金",
                "/uploads/demo/account.svg");
        createGoods(supplier2, "ACCOUNT_RENT", "全皮肤体验号 3 天",
                "稀有皮肤体验，支持扫码登录", new BigDecimal("30.00"), "天", 5,
                new BigDecimal("200.00"), 1, "扫码登录，免密码",
                "1天:1,3天:3,7天:7",
                "账号损坏、道具消失按平台规则从押金赔付",
                "/uploads/demo/account.svg");

        createConfig("commission.rate", "0.02", "平台抽佣比例，兼容旧配置");
        createConfig("commission.sale.rate", "0.02", "哈夫币出售抽佣比例");
        createConfig("commission.rent.rate", "0.02", "租赁/代肝抽佣比例");
        createConfig("order.auto.confirm.minutes", "15", "卖家交付后自动确认收货分钟数");
        createConfig("order.lock.minutes", "3", "待支付订单锁单分钟数");
        createConfig("coin.exchange.rate", "40", "哈夫币兑换比例：1 元 = N 万哈夫币");
        createConfig("goods.min.coin", "20", "哈夫币商品最低上架数量（万）");
        createConfig("withdraw.min", "10", "最低提现金额");
        createConfig("withdraw.daily.max", "5000", "单日提现上限");
        createConfig("risk.notice",
                "游戏官方禁止账号、虚拟币交易，存在封号风险；平台仅提供担保撮合，不承担封号损失。所有交易必须走平台担保，禁止私下转账。",
                "首页强制风险提示");
        log.info("演示数据初始化完成：默认账号 admin/123456、buyer/buyer123、supplier/supplier123");
    }

    /**
     * 创建用户及钱包。
     *
     * @param username 账号
     * @param password 明文密码
     * @param nickname 昵称
     * @param role     角色
     * @param balance  初始余额
     * @return 用户
     */
    private UserEntity createUser(String username, String password, String nickname, String role, double balance) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setPhone("");
        user.setRole(role);
        user.setStatus(1);
        user.setRealNameStatus(0);
        user.setAvatar("");
        userMapper.insert(user);
        createWallet(user, new BigDecimal(String.valueOf(balance)));
        return user;
    }

    /**
     * 创建钱包。
     *
     * @param user    用户
     * @param balance 初始余额
     */
    private void createWallet(UserEntity user, BigDecimal balance) {
        WalletEntity wallet = new WalletEntity();
        wallet.setUserId(user.getId());
        wallet.setBalance(balance);
        wallet.setFrozen(BigDecimal.ZERO);
        wallet.setDepositFrozen(BigDecimal.ZERO);
        wallet.setWithdrawFrozen(BigDecimal.ZERO);
        walletMapper.insert(wallet);
    }

    /**
     * 创建示例商品。
     *
     * @param supplier        供方
     * @param type            类型
     * @param title           标题
     * @param subtitle        副标题
     * @param price           单价
     * @param unit            单位
     * @param stock           库存
     * @param deposit         押金
     * @param minQty          最小购买量
     * @param deliveryDesc    交付说明
     * @param durationOptions 租期选项
     * @param guaranteeDesc   保底说明
     * @param image           图片地址
     */
    private void createGoods(UserEntity supplier, String type, String title, String subtitle, BigDecimal price,
                             String unit, int stock, BigDecimal deposit, int minQty, String deliveryDesc,
                             String durationOptions, String guaranteeDesc, String image) {
        GoodsEntity goods = new GoodsEntity();
        goods.setSupplierId(supplier.getId());
        goods.setType(type);
        goods.setTitle(title);
        goods.setSubtitle(subtitle);
        goods.setDescription(subtitle + "。" + guaranteeDesc);
        goods.setPrice(price);
        goods.setUnit(unit);
        goods.setStock(stock);
        goods.setDeposit(deposit);
        goods.setMinQty(minQty);
        goods.setDeliveryDesc(deliveryDesc);
        goods.setDurationOptions(durationOptions);
        goods.setGuaranteeDesc(guaranteeDesc);
        goods.setImages("[\"" + image + "\"]");
        goods.setStatus("ON_SALE");
        goods.setAuditRemark("初始化示例商品");
        goods.setSortWeight(0);
        goods.setExchangeRate(new BigDecimal("40"));
        goods.setDeliveryMinutes(5);
        goods.setDeliveryDays(1);
        goods.setCanRent(0);
        goods.setCanSale(0);
        goods.setFavoriteCount(0);
        goods.setCoinAmount(0L);
        goods.setGameLevel(0);
        goods.setDailyLimit(0);
        goods.setCompensationFeeRate(BigDecimal.ZERO);
        goods.setTags("");
        if ("COIN_SALE".equals(type)) {
            long coin = 1000L;
            if (title.contains("10000")) coin = 10000L;
            else if (title.contains("5000")) coin = 5000L;
            else if (title.contains("3000")) coin = 3000L;
            else if (title.contains("2000")) coin = 2000L;
            goods.setCoinAmount(coin);
            goods.setTags("秒发,纯币号,实名认证");
            goods.setCanSale(1);
        } else if ("MISSION".equals(type)) {
            goods.setTags("全额包赔,实名认证,秒发");
            goods.setMissionType(title.contains("保险箱") ? "保险箱收集" : "赛季通行证");
            goods.setStartProgress(title.contains("保险箱") ? "未开始" : "当前 30 级");
            goods.setTargetProgress(title.contains("保险箱") ? "收集者一轮完成" : "通行证满级");
            goods.setDeliveryCycle("普通");
            goods.setDailyLimit(10);
            goods.setTaskPackages(title.contains("保险箱") ? "一轮:1,全包:1" : "30级:1,满级:1");
            goods.setCompensationPlan("全额包赔");
            goods.setCompensationFeeRate(new BigDecimal("8"));
        } else if ("BOOST".equals(type)) {
            goods.setTags("全额包赔,实名认证");
            goods.setCompensationPlan("全额包赔");
            goods.setCompensationFeeRate(new BigDecimal("8"));
        } else {
            goods.setTags("保险9格,黑鹰段位,实名认证");
            goods.setCanRent(1);
            goods.setKd("1.8");
            goods.setRankName("黑鹰");
            goods.setGameLevel(60);
            goods.setSpecialForces("7体7负");
            goods.setInsuranceGrid("9格");
            goods.setHelmetLevel("11头");
            goods.setArmorLevel("15甲");
            goods.setRedEgg("40AW + 200");
            goods.setSkins("威龙-凌霄戍卫,坠星者,处刑者");
            goods.setGunSkins("M7-棱镜攻势,MK47-电玩高手,ASVal-突击步枪");
            goods.setLoginMethod("QQ");
            goods.setCompensationPlan("全额包赔");
            goods.setCompensationFeeRate(new BigDecimal("8"));
            goods.setRentPackages(durationOptions);
        }
        goodsMapper.insert(goods);
    }

    /**
     * 创建标签。
     *
     * @param name  名称
     * @param group 分组
     * @param color 颜色
     * @param sort  排序
     */
    private void createTag(String name, String group, String color, int sort) {
        TagEntity tag = new TagEntity();
        tag.setName(name);
        tag.setGroupName(group);
        tag.setColor(color);
        tag.setEnabled(1);
        tag.setSort(sort);
        tagMapper.insert(tag);
    }

    /**
     * 创建系统配置。
     *
     * @param key   配置键
     * @param value 配置值
     * @param remark 说明
     */
    private void createConfig(String key, String value, String remark) {
        SysConfigEntity config = new SysConfigEntity();
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setRemark(remark);
        sysConfigMapper.insert(config);
    }
}
