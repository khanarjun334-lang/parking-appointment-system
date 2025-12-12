package com.niit.hcw.service.consumer;

import com.niit.hcw.config.RabbitMqConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class SmsConsumer {

    @RabbitListener(queues = RabbitMqConfig.SMS_QUEUE)
    public void receiveSms(Map<String, String> message) {
        String mobile = message.get("mobile");
        String code = message.get("code");
        
        // 模拟调用第三方短信接口
        log.info("【短信消费者】开始发送短信... 目标: {}, 内容: 您的验证码是: {}", mobile, code);
        try {
            // 模拟网络延迟
            Thread.sleep(100);
            log.info("【短信消费者】短信发送成功！");
        } catch (InterruptedException e) {
            log.error("【短信消费者】短信发送失败", e);
        }
    }
}
