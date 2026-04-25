package com.juchuanghui.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juchuanghui.entity.OrderEntity;

import java.math.BigDecimal;

/**
 * 订单Service
 */
public interface OrderService extends IService<OrderEntity> {

    /**
     * 创建会员充值订单
     */
    OrderEntity createMemberOrder(Long userId, BigDecimal amount);

    /**
     * 根据订单号查询
     */
    OrderEntity getByOrderNo(String orderNo);

    /**
     * 处理微信支付回调
     */
    boolean handlePayNotify(String xmlData);
}
