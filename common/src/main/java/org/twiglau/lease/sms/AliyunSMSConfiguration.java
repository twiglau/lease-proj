package org.twiglau.lease.sms;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.teaopenapi.models.Config;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AliyunSMSProperties.class)
@ConditionalOnProperty(name = "aliyun.sms.endpoint")
@RequiredArgsConstructor
public class AliyunSMSConfiguration {

    private final AliyunSMSProperties properties;

    @Bean
    public Client smsClient() {
        Config config = new Config();
        config.setAccessKeyId(properties.getAccessKeyId());
        config.setAccessKeySecret(properties.getAccessKeySecret());
        config.setEndpoint(properties.getEndpoint());
        try {
            return new Client(config);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}

/**
 * @ConditionalOnProperty(name="aliyun.sms.endpoint")
 *
 * 这是 Spring Boot 的条件装配注解：
 * 只有当配置项 aliyun.sms.endpoint 存在时，被标注的 @Configuration/@Bean 才会注册到容器；
 * 不存在就整个跳过。
 * --------------------------------------------------------------------------------
 * 对应配置：
 * aliyun:
 *   sms:
 *    endpoint: dysmsapi.aliyuncs.com
 *    access-key-id: xxx
 *    access-key-secret: xxx
 * -------------------------------------
 * 为什么要这么写？
 * 短信属于可选外部依赖： 本地开发，CI环境通常不配阿里云密钥，如果无条件创建短信客户端，启动时可能因为缺少
 * AK/SK 直接失败。加上条件后：
 * -------------------------------------
 * - 配了短信参数 -> 创建Bean, 登录发验证码可用；
 * - 没配 -> 不创建，应用照常启动，只是调用短信接口时不可用；
 */