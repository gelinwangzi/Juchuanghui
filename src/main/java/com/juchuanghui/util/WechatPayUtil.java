package com.juchuanghui.util;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.XmlUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.http.HttpRequest;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

/**
 * 微信支付工具类
 */
public class WechatPayUtil {

    private static final String UNIFIED_ORDER_URL = "https://api.mch.weixin.qq.com/pay/unifiedorder";

    /**
     * 微信H5统一下单
     */
    public static String unifiedOrder(Map<String, String> config, String orderNo, BigDecimal amount,
                                      String ip, String body, String attach) {
        TreeMap<String, String> params = new TreeMap<>();
        params.put("appid", config.get("wechat_app_id"));
        params.put("mch_id", config.get("wechat_mch_id"));
        params.put("nonce_str", IdUtil.simpleUUID());
        params.put("body", body);
        params.put("attach", attach);
        params.put("out_trade_no", orderNo);
        params.put("total_fee", String.valueOf(amount.multiply(new BigDecimal("100")).intValue()));
        params.put("spbill_create_ip", ip);
        params.put("notify_url", config.get("wechat_notify_url"));
        params.put("trade_type", "MWEB");
        params.put("scene_info", "{\"h5_info\":{\"type\":\"Wap\",\"wap_url\":\"https://juchuanghui.com\",\"wap_name\":\"聚创汇\"}}");

        String sign = generateSign(params, config.get("wechat_api_key"));
        params.put("sign", sign);

        String xml = mapToXml(params);
        String response = HttpRequest.post(UNIFIED_ORDER_URL)
                .header("Content-Type", "application/xml")
                .body(xml)
                .execute()
                .body();

        Map<String, Object> result = XmlUtil.xmlToMap(response);
        if ("SUCCESS".equals(result.get("return_code")) && "SUCCESS".equals(result.get("result_code"))) {
            return (String) result.get("mweb_url");
        }
        throw new RuntimeException("微信支付下单失败: " + result.get("return_msg"));
    }

    /**
     * 解析微信支付回调XML
     */
    public static Map<String, String> parseNotify(String xmlData) {
        Map<String, Object> map = XmlUtil.xmlToMap(xmlData);
        TreeMap<String, String> result = new TreeMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            result.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        return result;
    }

    /**
     * 验证签名
     */
    public static boolean verifySign(Map<String, String> params, String apiKey) {
        String sign = params.get("sign");
        if (sign == null) return false;
        String calculatedSign = generateSign(params, apiKey);
        return sign.equals(calculatedSign);
    }

    /**
     * 生成签名
     */
    public static String generateSign(Map<String, String> params, String apiKey) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value != null && !value.isEmpty() && !"sign".equals(key)) {
                sb.append(key).append("=").append(value).append("&");
            }
        }
        sb.append("key=").append(apiKey);
        return DigestUtil.md5Hex(sb.toString()).toUpperCase();
    }

    private static String mapToXml(Map<String, String> params) {
        StringBuilder xml = new StringBuilder("<xml>");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            xml.append("<").append(entry.getKey()).append(">");
            xml.append("<![CDATA[").append(entry.getValue()).append("]]>");
            xml.append("</").append(entry.getKey()).append(">");
        }
        xml.append("</xml>");
        return xml.toString();
    }
}
