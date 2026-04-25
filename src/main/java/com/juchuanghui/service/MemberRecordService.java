package com.juchuanghui.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juchuanghui.entity.MemberRecordEntity;

import java.math.BigDecimal;

/**
 * 会员记录Service
 */
public interface MemberRecordService extends IService<MemberRecordEntity> {

    /**
     * 记录会员开通
     */
    void recordMember(Long userId, String userPhone, String orderNo, BigDecimal amount, String remark);

    /**
     * 根据用户ID删除会员记录
     */
    void removeByUserId(Long userId);
}
