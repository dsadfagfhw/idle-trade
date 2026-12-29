package com.zyk.idletrade.service;

import java.util.Map;

public interface AiService {

    /**
     * 调用 AI 服务做智能估价，返回结构化结果（透传）。
     */
    Map<String, Object> estimate(Map<String, Object> request);
}
