package com.juchuanghui.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juchuanghui.entity.MemberRecordEntity;
import com.juchuanghui.mapper.MemberRecordMapper;
import com.juchuanghui.service.MemberRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class MemberRecordServiceImpl extends ServiceImpl<MemberRecordMapper, MemberRecordEntity> implements MemberRecordService {

    @Override
    public void recordMember(Long userId, String userPhone, String orderNo, BigDecimal amount, String remark) {
        // 一个用户只能有一条记录，先检查是否已存在
        MemberRecordEntity exist = this.getOne(new LambdaQueryWrapper<MemberRecordEntity>()
                .eq(MemberRecordEntity::getUserId, userId));
        if (exist != null) {
            return;
        }
        MemberRecordEntity record = new MemberRecordEntity();
        record.setUserId(userId);
        record.setUserPhone(userPhone);
        record.setOrderNo(orderNo);
        record.setAmount(amount);
        record.setRemark(remark);
        this.save(record);
    }

    @Override
    public void removeByUserId(Long userId) {
        this.remove(new LambdaQueryWrapper<MemberRecordEntity>()
                .eq(MemberRecordEntity::getUserId, userId));
    }
}
