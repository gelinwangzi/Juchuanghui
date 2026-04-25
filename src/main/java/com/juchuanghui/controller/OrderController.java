package com.juchuanghui.controller;

import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.OrderEntity;
import com.juchuanghui.entity.UserEntity;
import com.juchuanghui.service.OrderService;
import com.juchuanghui.service.SystemConfigService;
import com.juchuanghui.service.UserService;
import com.juchuanghui.util.WechatPayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 订单Controller（用户端）
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 创建微信H5支付订单
     */
    @PostMapping("/create")
    public Result<Map<String, String>> createOrder(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserEntity user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        Map<String, String> config = systemConfigService.getConfig();
        String priceStr = config.getOrDefault("member_price", "99");
        BigDecimal amount = new BigDecimal(priceStr);

        // 创建订单
        OrderEntity order = orderService.createMemberOrder(userId, amount);

        // 调用微信统一下单
        String ip = getClientIp(request);
        String body = config.getOrDefault("wechat_body", "会员充值");
        String attach = String.valueOf(userId);

        String mwebUrl = WechatPayUtil.unifiedOrder(config, order.getOrderNo(), amount, ip, body, attach);

        Map<String, String> result = new HashMap<>();
        result.put("orderNo", order.getOrderNo());
        result.put("mwebUrl", mwebUrl);
        return Result.success(result);
    }

    /**
     * 微信支付回调
     */
    @PostMapping("/notify")
    public String payNotify(@RequestBody String xmlData) {
        boolean success = orderService.handlePayNotify(xmlData);
        if (success) {
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        }
        return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[FAIL]]></return_msg></xml>";
    }

    /**
     * 查询订单状态
     */
    @GetMapping("/status/{orderNo}")
    public Result<Map<String, Object>> getOrderStatus(@PathVariable String orderNo) {
        OrderEntity order = orderService.getByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("orderNo", order.getOrderNo());
        result.put("status", order.getStatus());
        result.put("amount", order.getAmount());
        return Result.success(result);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
