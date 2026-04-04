package com.example.transfer.controller;

import com.alibaba.fastjson2.JSON;
import com.example.transfer.dto.AnthropicMessageRequest;
import com.example.transfer.dto.AnthropicMessageResponse;
import com.example.transfer.service.AnthropicService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/v1/messages")
@RequiredArgsConstructor
public class AnthropicController {

    private static final Logger log = LoggerFactory.getLogger(AnthropicController.class);

    private final AnthropicService anthropicService;

    @PostMapping
    public ResponseEntity<AnthropicMessageResponse> message(@RequestBody AnthropicMessageRequest request) throws IOException {
        log.info("收到 Anthropic Messages 请求 - request: {}", JSON.toJSONString(request));
        AnthropicMessageResponse response = anthropicService.message(request);
        log.info("Anthropic Messages 请求完成 - response: {}", JSON.toJSONString(response));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/stream")
    public ResponseEntity<String> messageStream(@RequestBody AnthropicMessageRequest request) throws IOException {
        log.info("收到 Anthropic 流式请求 - Model: {}", request.getModel());
        String response = anthropicService.messageStream(request);
        log.info("Anthropic 流式请求完成");
        return ResponseEntity.ok(response);
    }
}
