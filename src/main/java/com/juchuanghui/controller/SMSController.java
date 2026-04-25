package com.juchuanghui.controller;

import cn.hutool.core.lang.Validator;
import com.juchuanghui.common.Constant;
import com.juchuanghui.common.Result;
import com.juchuanghui.util.SMSUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author zdj
 * @version 1.0
 * @date 2023/2/17 16:18
 */
@RestController
@RequestMapping("/api/sms")
public class SMSController {

    @Autowired(required = false)
    private StringRedisTemplate redisService;

    @Autowired
    private SMSUtils smsUtils;

    /**
     * 发送短信至指定手机号
     * @param mobile 接受短信的手机号
     * @return 发送结果
     */
    @RequestMapping(value = "/sendSMS", method = RequestMethod.GET)
    public Result<Map<String, Object>> sendSMS(@RequestParam(name = "mobile") String mobile) {
        // 手机号验证
        if (ObjectUtils.isEmpty(mobile)) {
            return Result.error("手机号不能为空！");
        }
        if (!Validator.isMobile(mobile)) {
            return Result.error("手机号不正确！");
        }
        // 检查Redis服务是否可用
        if (redisService == null) {
            return Result.error("短信服务暂不可用，请稍后重试");
        }
        // 生成六位随机数字 *9是为了丰富第一位数，+1防止首位为0转int后变为五位数字
        int randomCode = (int) ((Math.random() * 9 + 1) * 100000);
        Result<Map<String, Object>> resultData = smsUtils.sendSms(mobile, String.valueOf(randomCode));
        if (resultData.getCode() == 200) {
            redisService.opsForValue().set(Constant.USER_PHONE_SMS_CODE + mobile, String.valueOf(randomCode), 1, TimeUnit.MINUTES);
            return Result.success("发送成功,请注意查收！", null);
        }
        // 返回响应
        return resultData;
    }
}