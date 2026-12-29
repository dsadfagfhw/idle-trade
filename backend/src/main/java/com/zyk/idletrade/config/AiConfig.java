package com.zyk.idletrade.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * AI 服务 HTTP 客户端（同步）
 * 注意：显式用 SimpleClientHttpRequestFactory（HttpURLConnection）——
 * Spring Boot 3.5 默认的 JDK HttpClient 发请求时 body 会被 uvicorn/h11 判定为
 * 无效（"Invalid HTTP request received"），导致 FastAPI 收到空 body 返回 422。
 */
@Configuration
public class AiConfig {

    @Bean
    public RestClient aiServiceRestClient(RestClient.Builder builder, AiServiceProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(120000);
        return builder
                .baseUrl(properties.getBaseUrl())
                .requestFactory(factory)
                .build();
    }
}
