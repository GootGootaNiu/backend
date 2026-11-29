package com.delta.rent.service;

import com.delta.rent.entity.SysConfigEntity;
import com.delta.rent.mapper.SysConfigMapper;
import com.delta.rent.vo.ConfigVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * 系统配置服务。
 *
 * <p>配置存放在 MySQL，读取频繁但数据量小，这里直接查库；如追求极致性能可加 Redis 缓存。</p>
 */
@Service
public class ConfigService {

    /** 系统配置 Mapper */
    @Resource
    private SysConfigMapper sysConfigMapper;

    /**
     * 读取字符串配置。
     *
     * @param key          配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    public String getString(String key, String defaultValue) {
        SysConfigEntity config = sysConfigMapper.selectByKey(key);
        if (config == null || config.getConfigValue() == null) {
            return defaultValue;
        }
        return config.getConfigValue();
    }

    /**
     * 读取平台抽佣比例。
     *
     * @return 抽佣比例，默认 0.02
     */
    public BigDecimal getCommissionRate() {
        String value = getString("commission.rate", "0.02");
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return new BigDecimal("0.02");
        }
    }

    /**
     * 按业务类型读取抽佣比例，售卖和租赁分开配置。
     *
     * @param bizType 业务类型
     * @return 抽佣比例
     */
    public BigDecimal getCommissionRate(String bizType) {
        String key = "COIN_SALE".equals(bizType) ? "commission.sale.rate" : "commission.rent.rate";
        String value = getString(key, null);
        if (value == null || value.length() == 0) {
            return getCommissionRate();
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return getCommissionRate();
        }
    }

    /**
     * 读取哈夫币兑换比例：1 元 = N 万哈夫币。
     *
     * @return 兑换比例
     */
    public BigDecimal getExchangeRate() {
        String value = getString("coin.exchange.rate", "40");
        try {
            BigDecimal rate = new BigDecimal(value);
            return rate.compareTo(BigDecimal.ZERO) > 0 ? rate : new BigDecimal("40");
        } catch (NumberFormatException e) {
            return new BigDecimal("40");
        }
    }

    /**
     * 读取待支付锁单分钟数。
     *
     * @return 分钟数
     */
    public int getLockMinutes() {
        try {
            return Integer.parseInt(getString("order.lock.minutes", "3"));
        } catch (NumberFormatException e) {
            return 3;
        }
    }

    /**
     * 读取哈夫币上架最低数量（万）。
     *
     * @return 最低数量
     */
    public long getMinCoinAmount() {
        try {
            return Long.parseLong(getString("goods.min.coin", "20"));
        } catch (NumberFormatException e) {
            return 20L;
        }
    }

    /**
     * 读取最低提现金额。
     *
     * @return 金额
     */
    public BigDecimal getMinWithdraw() {
        try {
            return new BigDecimal(getString("withdraw.min", "10"));
        } catch (NumberFormatException e) {
            return new BigDecimal("10");
        }
    }

    /**
     * 读取单日提现上限。
     *
     * @return 金额
     */
    public BigDecimal getDailyWithdrawLimit() {
        try {
            return new BigDecimal(getString("withdraw.daily.max", "5000"));
        } catch (NumberFormatException e) {
            return new BigDecimal("5000");
        }
    }

    /**
     * 读取提现手续费率。
     *
     * @return 费率，默认 0.01
     */
    public BigDecimal getWithdrawFeeRate() {
        try {
            return new BigDecimal(getString("withdraw.fee.rate", "0.01"));
        } catch (NumberFormatException e) {
            return new BigDecimal("0.01");
        }
    }

    /**
     * 读取自动确认分钟数。
     *
     * @return 分钟数，默认 15
     */
    public int getAutoConfirmMinutes() {
        String value = getString("order.auto.confirm.minutes", "15");
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 15;
        }
    }

    /**
     * 读取风险提示文案。
     *
     * @return 风险提示
     */
    public String getRiskNotice() {
        return getString("risk.notice",
                "游戏官方禁止账号、虚拟币交易，存在封号风险；平台仅提供担保撮合，不承担封号损失。请勿私下转账。");
    }

    /**
     * 获取前端公开配置。
     *
     * @return 公开配置
     */
    public ConfigVO getPublicConfig() {
        ConfigVO vo = new ConfigVO();
        vo.setCommissionRate(getCommissionRate());
        vo.setSaleCommissionRate(getCommissionRate("COIN_SALE"));
        vo.setRentCommissionRate(getCommissionRate("ACCOUNT_RENT"));
        vo.setAutoConfirmMinutes(getAutoConfirmMinutes());
        vo.setLockMinutes(getLockMinutes());
        vo.setExchangeRate(getExchangeRate());
        vo.setMinCoinAmount(getMinCoinAmount());
        vo.setMinWithdraw(getMinWithdraw());
        vo.setDailyWithdrawLimit(getDailyWithdrawLimit());
        vo.setRiskNotice(getRiskNotice());
        return vo;
    }

    /**
     * 查询全部配置。
     *
     * @return 配置列表
     */
    public List<SysConfigEntity> listAll() {
        return sysConfigMapper.selectAll();
    }

    /**
     * 更新配置，不存在时新增。
     *
     * @param key   配置键
     * @param value 配置值
     */
    public void update(String key, String value) {
        SysConfigEntity config = sysConfigMapper.selectByKey(key);
        if (config == null) {
            SysConfigEntity insert = new SysConfigEntity();
            insert.setConfigKey(key);
            insert.setConfigValue(value);
            insert.setRemark("后台新增配置");
            sysConfigMapper.insert(insert);
            return;
        }
        config.setConfigValue(value);
        sysConfigMapper.update(config);
    }
}
