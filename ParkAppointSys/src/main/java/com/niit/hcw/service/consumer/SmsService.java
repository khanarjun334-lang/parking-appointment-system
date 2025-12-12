package com.niit.hcw.service.consumer;

import cn.hutool.core.util.RandomUtil;
import com.niit.hcw.config.RabbitMqConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsService {

    private final StringRedisTemplate redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    
    private static final String SMS_CODE_PREFIX = "sms:code:";
    private static final long CODE_EXPIRE_MINUTES = 5;

    /**
     * 发送验证码
     * @param mobile 手机号
     */
    public void sendCode(String mobile) {
        // 1. 生成验证码
        String code = RandomUtil.randomNumbers(6);
        
        // 2. 存入 Redis，设置过期时间
        String key = SMS_CODE_PREFIX + mobile;
        redisTemplate.opsForValue().set(key, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        
        // 3. 发送消息到 MQ
        Map<String, String> message = new HashMap<>();
        message.put("mobile", mobile);
        message.put("code", code);
        
        rabbitTemplate.convertAndSend(RabbitMqConfig.SMS_QUEUE, message);
        log.info("验证码已发送MQ，手机号: {}, 验证码: {}", mobile, code);
    }

    /**
     * 校验验证码
     */
    public boolean verifyCode(String mobile, String code) {
        String key = SMS_CODE_PREFIX + mobile;
        String savedCode = redisTemplate.opsForValue().get(key);
        
        if (savedCode != null && savedCode.equals(code)) {
            // 验证通过后删除验证码
            redisTemplate.delete(key);
            return true;
        }
        return false;
    }
}
