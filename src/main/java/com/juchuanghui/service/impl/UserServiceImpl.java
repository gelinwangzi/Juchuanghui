package com.juchuanghui.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.Constant;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.UserEntity;
import com.juchuanghui.mapper.UserMapper;
import com.juchuanghui.service.UserService;
import com.juchuanghui.util.JwtUtil;
import com.juchuanghui.util.SMSUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户Service实现
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, UserEntity> implements UserService {

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SMSUtils smsUtils;

    @Override
    public void sendCode(String phone) {
        // 生成6位验证码
        String code = RandomUtil.randomNumbers(6);

        // 验证码必须存Redis，Redis不可用直接抛异常
        if (redisTemplate == null) {
            throw new BusinessException("短信服务暂不可用，请稍后重试");
        }
        try {
            redisTemplate.opsForValue().set(Constant.USER_PHONE_SMS_CODE + phone, code, 1, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.error("Redis写入验证码失败: {}", e.getMessage());
            throw new BusinessException("短信服务暂不可用，请稍后重试");
        }

        // 调用阿里云短信发送验证码
        Result<Map<String, Object>> result = smsUtils.sendSms(phone, code);
        if (result == null || result.getCode() == null || result.getCode() != 200) {
            log.error("短信发送失败: {}", result != null ? result.getMessage() : "未知错误");
            throw new BusinessException("短信发送失败，请稍后重试");
        }

        log.info("=== 【验证码】手机号: {}，验证码已发送 ===", phone);
    }

    @Override
    public String login(String phone, String code) {
        // 验证验证码（只从Redis获取）
        if (redisTemplate == null) {
            throw new BusinessException("系统服务异常，请稍后重试");
        }

        String cacheCode;
        try {
            cacheCode = redisTemplate.opsForValue().get(Constant.USER_PHONE_SMS_CODE + phone);
        } catch (Exception e) {
            log.error("Redis读取验证码失败: {}", e.getMessage());
            throw new BusinessException("系统服务异常，请稍后重试");
        }

        if (cacheCode == null || !cacheCode.equals(code)) {
            throw new BusinessException("验证码错误或已过期");
        }

        // 查询或创建用户
        UserEntity user = this.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getPhone, phone));

        if (user == null) {
            user = new UserEntity();
            user.setPhone(phone);
            user.setUserType(0);
            user.setStatus(1);
            this.save(user);
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("你已被禁用，请联系客服");
        }

        // 删除验证码
        try {
            redisTemplate.delete(Constant.USER_PHONE_SMS_CODE + phone);
        } catch (Exception ignored) {}

        // 生成Token
        return jwtUtil.generateToken(user.getId(), user.getPhone(), "user");
    }

    @Override
    public UserEntity getUserInfo(Long userId) {
        UserEntity user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }
}
