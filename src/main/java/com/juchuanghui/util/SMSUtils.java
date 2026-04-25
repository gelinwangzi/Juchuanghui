package com.juchuanghui.util;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.*;
import com.aliyun.tea.TeaException;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.juchuanghui.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 阿里云短信工具类（Spring Bean 方式）
 */
@Component
public class SMSUtils {
    private final static Logger logger = LoggerFactory.getLogger(SMSUtils.class);

    @Value("${aliyun.sms.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.sms.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.sms.signName}")
    private String signName;

    @Value("${aliyun.sms.templateCode}")
    private String templateCode;

    @Value("${aliyun.sms.templateParam}")
    private String templateParam;

    private Client client;

    @PostConstruct
    public void init() throws Exception {
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setEndpoint("dysmsapi.aliyuncs.com");
        client = new Client(config);
    }

    /**
     * 发送短信
     * @param mobile 接受短信的手机号
     * @param code   验证码
     */
    public Result<Map<String, Object>> sendSms(String mobile, String code) {
        try {
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(mobile)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam(String.format(templateParam, code));
            SendSmsResponse sendSmsResponse = client.sendSmsWithOptions(sendSmsRequest, new RuntimeOptions());
            SendSmsResponseBody body = sendSmsResponse.getBody();
            if ("OK".equals(body.getCode())) {
                return Result.success("发送成功！", null);
            } else {
                return Result.error(body.getMessage());
            }
        } catch (TeaException error) {
            logger.error("验证码发送失败：{}", error.message);
            return Result.error(error.message);
        } catch (Exception _error) {
            TeaException error = new TeaException(_error.getMessage(), _error);
            logger.error("验证码发送失败：{}", error.message);
            return Result.error(error.message);
        }
    }

    /**
     * 批量发送短信
     * @param mobileList 接受短信的手机号列表
     * @param code   验证码
     */
    public Result<Map<String, Object>> sendBatchSms(String[] mobileList, String code) {
        try {
            SendBatchSmsRequest sendBatchSmsRequest = new SendBatchSmsRequest()
                    .setPhoneNumberJson(Arrays.toString(Arrays.stream(mobileList).map(phoneNumber -> "\"" + phoneNumber + "\"").toArray(String[]::new)))
                    .setSignNameJson(Arrays.toString(Arrays.stream(mobileList).map(sign -> "\"" + signName + "\"").toArray(String[]::new)))
                    .setTemplateCode(templateCode)
                    .setTemplateParamJson(Arrays.stream(mobileList).map(phoneNumber -> "{\"code\":\"" + code + "\"}").collect(Collectors.joining(",", "[", "]")));
            SendBatchSmsResponse sendBatchSmsResponse = client.sendBatchSmsWithOptions(sendBatchSmsRequest, new RuntimeOptions());
            SendBatchSmsResponseBody body = sendBatchSmsResponse.getBody();
            if ("OK".equals(body.getCode())) {
                return Result.success("发送成功！", null);
            } else {
                return Result.error(body.getMessage());
            }
        } catch (TeaException error) {
            logger.error("验证码发送失败：{}", error.message);
            return Result.error(error.message);
        } catch (Exception _error) {
            TeaException error = new TeaException(_error.getMessage(), _error);
            logger.error("验证码发送失败：{}", error.message);
            return Result.error(error.message);
        }
    }
}
