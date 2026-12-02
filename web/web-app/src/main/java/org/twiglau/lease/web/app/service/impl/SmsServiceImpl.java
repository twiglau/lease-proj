package org.twiglau.lease.web.app.service.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.twiglau.lease.exception.LeaseException;
import org.twiglau.lease.result.ResultCodeEnum;
import org.twiglau.lease.web.app.service.ISmsService;

/**
 * 短信服务接口实现
 *
 * @author 朱俊伟
 * @since 2024/06/16 10:24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsServiceImpl implements ISmsService {

    private final Client client;

    /**
     * 发送验证码
     *
     * @param phone      手机号
     * @param verifyCode 验证码
     */
    @Override
    public void sendCode(String phone, String verifyCode) {
        SendSmsRequest smsRequest = new SendSmsRequest();
        smsRequest.setPhoneNumbers(phone);
        smsRequest.setSignName("阿里云短信测试");
        smsRequest.setTemplateCode("SMS_154950909");
        smsRequest.setTemplateParam("{\"code\":\"" + verifyCode + "\"}");
        try {
            SendSmsResponse response = client.sendSms(smsRequest);
            String responseCode = response.getBody().getCode();
            if (!"OK".equals(responseCode)) {
                log.error("短信发送失败，phone={}, code={}, message={}",
                        phone, responseCode, response.getBody().getMessage());
                throw new LeaseException(ResultCodeEnum.APP_SEND_SMS_FAILED.getCode(),
                        "短信发送失败：" + response.getBody().getMessage());
            }
            log.info("短信发送成功，phone={}, requestId={}", phone, response.getBody().getRequestId());
        } catch (LeaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用阿里云短信接口异常，phone={}", phone, e);
            throw new LeaseException(ResultCodeEnum.APP_SEND_SMS_FAILED.getCode(),
                    "短信发送异常：" + e.getMessage());
        }
    }
}
