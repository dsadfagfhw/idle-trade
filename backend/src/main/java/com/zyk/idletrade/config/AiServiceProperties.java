package com.zyk.idletrade.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI 服务地址配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "idletrade.ai-service")
public class AiServiceProperties {

    private String baseUrl;
}
