package com.example.transfer.controller;

import com.alibaba.fastjson2.JSON;
import com.example.transfer.dto.ChatRequest;
import com.example.transfer.dto.ChatResponse;
import com.example.transfer.service.OpenAIService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final OpenAIService openAIService;

    @PostMapping("/completions")
    public ResponseEntity<ChatResponse> chatCompletions(@RequestBody ChatRequest request) throws IOException {
        String model = request.getModel();
        log.info("收到 OpenAI 聊天补全请求 - request: {}", JSON.toJSONString(request));
        ChatResponse response = openAIService.chatCompletions(request);
        log.info("OpenAI 聊天补全请求完成 - response: {}", JSON.toJSONString(response));
        return ResponseEntity.ok(response);
    }


    @PostMapping("/completions/stream")
    public String chatCompletionsStream(@RequestBody ChatRequest request) throws IOException {
        log.info("收到 OpenAI 流式请求 - Model: {}", request.getModel());
        String response = openAIService.chatCompletionsStream(request);
        log.info("OpenAI 流式请求完成");
        return response;
    }
}
