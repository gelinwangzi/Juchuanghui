package com.juchuanghui.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juchuanghui.entity.OrderEntity;
import com.juchuanghui.entity.UserEntity;
import com.juchuanghui.mapper.OrderMapper;
import com.juchuanghui.service.MemberRecordService;
import com.juchuanghui.service.OrderService;
import com.juchuanghui.service.SystemConfigService;
import com.juchuanghui.service.UserService;
import com.juchuanghui.util.WechatPayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderEntity> implements OrderService {

    @Autowired
    private UserService userService;

    @Autowired
    private MemberRecordService memberRecordService;

    @Autowired
    private SystemConfigService systemConfigService;

    @Override
    public OrderEntity createMemberOrder(Long userId, BigDecimal amount) {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("M" + IdUtil.getSnowflakeNextIdStr());
        order.setUserId(userId);
        order.setOrderType(1);
        order.setAmount(amount);
        order.setStatus(0);
        this.save(order);
        return order;
    }

    @Override
    public OrderEntity getByOrderNo(String orderNo) {
        return this.getOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getOrderNo, orderNo));
    }

    @Override
    @Transactional
    public boolean handlePayNotify(String xmlData) {
        Map<String, String> notifyMap = WechatPayUtil.parseNotify(xmlData);
        Map<String, String> config = systemConfigService.getConfig();
        String apiKey = config.getOrDefault("wechat_api_key", "");

        if (!WechatPayUtil.verifySign(notifyMap, apiKey)) {
            return false;
        }

        if (!"SUCCESS".equals(notifyMap.get("return_code")) || !"SUCCESS".equals(notifyMap.get("result_code"))) {
            return false;
        }

        String orderNo = notifyMap.get("out_trade_no");
        OrderEntity order = this.getByOrderNo(orderNo);
        if (order == null || order.getStatus() != 0) {
            return true;
        }

        // 更新订单状态
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        this.updateById(order);

        // 开通会员
        UserEntity user = userService.getById(order.getUserId());
        if (user != null) {
            user.setUserType(1);
            userService.updateById(user);

            // 记录会员开通
            memberRecordService.recordMember(user.getId(), user.getPhone(), orderNo, order.getAmount(), "微信支付开通会员");
        }

        return true;
    }
}
