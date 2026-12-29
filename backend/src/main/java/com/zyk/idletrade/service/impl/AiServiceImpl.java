package com.zyk.idletrade.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zyk.idletrade.service.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final RestClient aiServiceRestClient;
    private final ObjectMapper objectMapper;

    @Override
    public Map<String, Object> estimate(Map<String, Object> request) {
        try {
            String json = objectMapper.writeValueAsString(request);
            return aiServiceRestClient.post()
                    .uri("/api/ai/estimate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(json)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
        } catch (Exception e) {
            log.error("AI 估价调用失败", e);
            return Map.of("status", "error", "error", "AI 估价服务暂不可用，请稍后再试");
        }
    }
}
