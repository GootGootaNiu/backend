package com.delta.rent.service;

import com.delta.rent.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 支付宝电脑网站支付（沙箱）适配器。
 *
 * <p>只依赖 JDK RSA，不额外引入 SDK；配置 appId、应用私钥、支付宝公钥后即可生成真实沙箱收银台。</p>
 */
@Slf4j
@Service
public class AlipayService {

    /** 是否启用 */
    @Value("${alipay.enabled:false}")
    private boolean enabled;

    /** 网关 */
    @Value("${alipay.gateway:https://openapi-sandbox.dl.alipaydev.com/gateway.do}")
    private String gateway;

    /** APPID */
    @Value("${alipay.app-id:}")
    private String appId;

    /** 应用私钥 */
    @Value("${alipay.app-private-key:}")
    private String appPrivateKey;

    /** 支付宝公钥 */
    @Value("${alipay.alipay-public-key:}")
    private String alipayPublicKey;

    /** 异步通知地址 */
    @Value("${alipay.notify-url:}")
    private String notifyUrl;

    /** 同步返回地址 */
    @Value("${alipay.return-url:http://127.0.0.1:5173/wallet}")
    private String returnUrl;

    /** 商品标题 */
    @Value("${alipay.subject:三角洲担保平台充值}")
    private String subject;

    /**
     * 是否已正确配置沙箱。
     *
     * @return true 已配置
     */
    public boolean isEnabled() {
        return enabled && notBlank(appId) && notBlank(appPrivateKey) && notBlank(alipayPublicKey)
                && notBlank(notifyUrl);
    }

    /**
     * 生成支付宝电脑网站支付地址。
     *
     * @param outTradeNo 平台充值单号
     * @param amount     金额
     * @return 收银台 URL
     */
    public String createPageUrl(String outTradeNo, BigDecimal amount) {
        if (!isEnabled()) {
            throw new BusinessException("支付宝沙箱未配置：请填写 ALIPAY_APP_ID、ALIPAY_APP_PRIVATE_KEY、ALIPAY_PUBLIC_KEY、ALIPAY_NOTIFY_URL");
        }
        try {
            TreeMap<String, String> params = new TreeMap<String, String>();
            params.put("app_id", appId);
            params.put("method", "alipay.trade.page.pay");
            params.put("format", "JSON");
            params.put("charset", "utf-8");
            params.put("sign_type", "RSA2");
            params.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            params.put("version", "1.0");
            params.put("notify_url", notifyUrl);
            params.put("return_url", returnUrl);
            String biz = "{\"out_trade_no\":\"" + outTradeNo + "\",\"total_amount\":\""
                    + amount.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString()
                    + "\",\"subject\":\"" + subject + "\",\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}";
            params.put("biz_content", biz);
            String content = canonical(params);
            String sign = sign(content);
            StringBuilder url = new StringBuilder(gateway).append('?');
            for (Map.Entry<String, String> entry : params.entrySet()) {
                url.append(entry.getKey()).append('=').append(encode(entry.getValue())).append('&');
            }
            url.append("sign=").append(encode(sign));
            log.info("Alipay sandbox page pay created, outTradeNo={}, amount={}", outTradeNo, amount);
            return url.toString();
        } catch (Exception e) {
            log.error("create alipay page pay failed", e);
            throw new BusinessException("生成支付宝支付链接失败：请检查沙箱密钥");
        }
    }

    /**
     * 验证支付宝异步通知签名。
     *
     * @param params 通知参数
     * @return 是否合法
     */
    public boolean verifyNotify(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return false;
        }
        String sign = params.get("sign");
        if (!notBlank(sign)) {
            return false;
        }
        TreeMap<String, String> data = new TreeMap<String, String>(params);
        data.remove("sign");
        data.remove("sign_type");
        try {
            Signature verifier = Signature.getInstance("SHA256WithRSA");
            verifier.initVerify(publicKey());
            verifier.update(canonical(data).getBytes(StandardCharsets.UTF_8));
            return verifier.verify(Base64.getDecoder().decode(sign));
        } catch (Exception e) {
            log.warn("alipay notify verify failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 同步跳转地址。
     *
     * @return return url
     */
    public String getReturnUrl() {
        return returnUrl;
    }

    /**
     * 拼接验签原文。
     *
     * @param params 参数
     * @return 原文
     */
    private String canonical(Map<String, String> params) {
        List<String> parts = new ArrayList<String>();
        for (Map.Entry<String, String> entry : new TreeMap<String, String>(params).entrySet()) {
            if (entry.getKey().equals("sign") || entry.getKey().equals("sign_type")
                    || !notBlank(entry.getValue())) {
                continue;
            }
            parts.add(entry.getKey() + "=" + entry.getValue());
        }
        return String.join("&", parts);
    }

    /**
     * RSA2 签名。
     *
     * @param content 原文
     * @return Base64 签名
     */
    private String sign(String content) throws Exception {
        Signature signature = Signature.getInstance("SHA256WithRSA");
        signature.initSign(privateKey());
        signature.update(content.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    /**
     * 解析应用私钥。
     *
     * @return 私钥
     */
    private PrivateKey privateKey() throws Exception {
        String key = appPrivateKey
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(key)));
    }

    /**
     * 解析支付宝公钥。
     *
     * @return 公钥
     */
    private PublicKey publicKey() throws Exception {
        String key = alipayPublicKey
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(key)));
    }

    /**
     * URL 编码。
     *
     * @param value 值
     * @return 编码结果
     */
    private String encode(String value) throws Exception {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
    }

    /**
     * 判断非空。
     *
     * @param value 值
     * @return 是否非空
     */
    private boolean notBlank(String value) {
        return value != null && value.trim().length() > 0;
    }
}
