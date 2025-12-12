package com.niit.hcw.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String SMS_QUEUE = "sms.queue";

    @Bean
    public Queue smsQueue() {
        return new Queue(SMS_QUEUE, true);
    }
}
