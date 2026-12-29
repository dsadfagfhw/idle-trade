package com.zyk.idletrade.controller;

import com.zyk.idletrade.common.result.Result;
import com.zyk.idletrade.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/estimate")
    public Result<Map<String, Object>> estimate(@RequestBody Map<String, Object> request) {
        return Result.ok(aiService.estimate(request));
    }
}
