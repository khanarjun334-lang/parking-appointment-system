package com.niit.hcw.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Jackson 配置类
 * 用于正确序列化和反序列化 Java 8 时间类型
 * 支持多种日期时间格式
 */
@Configuration
public class JacksonConfig {

    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final String TIME_FORMAT = "HH:mm:ss";
    private static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String DATETIME_FORMAT_ISO = "yyyy-MM-dd'T'HH:mm:ss";

    /**
     * 自定义 LocalDateTime 反序列化器
     * 支持多种格式: "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss", ISO_LOCAL_DATE_TIME
     */
    public static class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {
        
        private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ofPattern(DATETIME_FORMAT),           // yyyy-MM-dd HH:mm:ss
            DateTimeFormatter.ofPattern(DATETIME_FORMAT_ISO),       // yyyy-MM-dd'T'HH:mm:ss
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,                  // ISO 标准格式
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),      // 不带秒
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),        // 不带秒（空格分隔）
        };

        @Override
        public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            String value = p.getValueAsString();
            if (value == null || value.trim().isEmpty()) {
                return null;
            }
            
            value = value.trim();
            
            // 尝试所有支持的格式
            for (DateTimeFormatter formatter : FORMATTERS) {
                try {
                    return LocalDateTime.parse(value, formatter);
                } catch (DateTimeParseException ignored) {
                    // 继续尝试下一个格式
                }
            }
            
            // 如果所有格式都失败，抛出异常
            throw new IOException("无法解析日期时间: " + value + 
                "，支持的格式: yyyy-MM-dd HH:mm:ss, yyyy-MM-dd'T'HH:mm:ss");
        }
    }

    /**
     * 自定义 LocalTime 反序列化器
     * 支持多种格式: "HH:mm:ss", "HH:mm"
     */
    public static class FlexibleLocalTimeDeserializer extends JsonDeserializer<LocalTime> {
        
        private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ofPattern(TIME_FORMAT),    // HH:mm:ss
            DateTimeFormatter.ofPattern("HH:mm"),        // HH:mm
            DateTimeFormatter.ISO_LOCAL_TIME,            // ISO 标准格式
        };

        @Override
        public LocalTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            String value = p.getValueAsString();
            if (value == null || value.trim().isEmpty()) {
                return null;
            }
            
            value = value.trim();
            
            // 尝试所有支持的格式
            for (DateTimeFormatter formatter : FORMATTERS) {
                try {
                    return LocalTime.parse(value, formatter);
                } catch (DateTimeParseException ignored) {
                    // 继续尝试下一个格式
                }
            }
            
            // 如果所有格式都失败，抛出异常
            throw new IOException("无法解析时间: " + value + "，支持的格式: HH:mm:ss, HH:mm");
        }
    }

    /**
     * 自定义 Jackson ObjectMapper 配置
     * 使用 Jackson2ObjectMapperBuilderCustomizer 确保配置应用于 Spring MVC
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jsonCustomizer() {
        return builder -> {
            // 配置日期时间格式
            builder.simpleDateFormat(DATETIME_FORMAT);
            
            // 配置 LocalDate（标准格式）
            builder.serializers(new LocalDateSerializer(DateTimeFormatter.ofPattern(DATE_FORMAT)));
            builder.deserializers(new LocalDateDeserializer(DateTimeFormatter.ofPattern(DATE_FORMAT)));
            
            // 配置 LocalTime（使用灵活的反序列化器）
            builder.serializers(new LocalTimeSerializer(DateTimeFormatter.ofPattern(TIME_FORMAT)));
            builder.deserializerByType(LocalTime.class, new FlexibleLocalTimeDeserializer());
            
            // 配置 LocalDateTime（使用灵活的反序列化器，序列化使用空格分隔格式）
            builder.serializers(new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATETIME_FORMAT)));
            builder.deserializerByType(LocalDateTime.class, new FlexibleLocalDateTimeDeserializer());
            
            // 禁用时间戳格式
            builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            
            // 忽略未知属性
            builder.featuresToDisable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        };
    }
}
