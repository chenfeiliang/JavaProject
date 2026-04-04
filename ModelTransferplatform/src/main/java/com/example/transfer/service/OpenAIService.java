package com.example.transfer.service;

import com.alibaba.fastjson2.JSON;
import com.example.transfer.config.FallbackModelConfig;
import com.example.transfer.config.ModelMappingConfig;
import com.example.transfer.dto.ChatRequest;
import com.example.transfer.dto.ChatResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OpenAIService {

    private static final Logger log = LoggerFactory.getLogger(OpenAIService.class);

    private final OkHttpClient openAIClient;
    private final FallbackModelConfig fallbackModelConfig;
    private final ObjectMapper objectMapper;
    private final ModelMappingConfig modelMappingConfig;

    public ChatResponse chatCompletions(ChatRequest request) throws IOException {
        String userModel = request.getModel();
        List<ModelMappingConfig.TargetConfig> targets = modelMappingConfig.getTargets(userModel);

        if (targets != null && !targets.isEmpty()) {
            for (ModelMappingConfig.TargetConfig target : targets) {
                try {
                    ChatResponse response = tryRequest(request, target);
                    log.info("请求成功 - Target URL: {}, response: {}", target.getTargetUrl(), JSON.toJSONString(response));
                    return response;
                } catch (IOException e) {
                    log.error("请求失败 - Target URL: {}, Error: {}", target.getTargetUrl(), e.getMessage());
                }
            }
            throw new IOException("All target configurations failed for model: " + userModel);
        } else {
            String targetModel = fallbackModelConfig.getTargetModel();
            String targetUrl = fallbackModelConfig.getTargetUrl();
            String apiKey = fallbackModelConfig.getApiKey();
            request.setModel(targetModel);
            return tryRequest(request, new ModelMappingConfig.TargetConfig(targetModel, targetUrl, apiKey));
        }
    }

    public String chatCompletionsStream(ChatRequest request) throws IOException {
        String userModel = request.getModel();
        List<ModelMappingConfig.TargetConfig> targets = modelMappingConfig.getTargets(userModel);

        if (targets != null && !targets.isEmpty()) {
            for (ModelMappingConfig.TargetConfig target : targets) {
                try {
                    String response = tryRequestStream(request, target);
                    log.info("流式请求成功 - Target URL: {}", target.getTargetUrl());
                    return response;
                } catch (IOException e) {
                    log.error("流式请求失败 - Target URL: {}, Error: {}", target.getTargetUrl(), e.getMessage());
                }
            }
            throw new IOException("All target configurations failed for model: " + userModel);
        } else {
            String targetModel = fallbackModelConfig.getTargetModel();
            String targetUrl = fallbackModelConfig.getTargetUrl();
            String apiKey = fallbackModelConfig.getApiKey();
            request.setModel(targetModel);
            return tryRequestStream(request, new ModelMappingConfig.TargetConfig(targetModel, targetUrl, apiKey));
        }
    }

    private ChatResponse tryRequest(ChatRequest request, ModelMappingConfig.TargetConfig target) throws IOException {
        request.setModel(target.getTargetModel());
        String url = target.getTargetUrl();
        String jsonBody = objectMapper.writeValueAsString(request);

        log.info("发送请求 - URL: {}, Model: {}, Body: {}", url, target.getTargetModel(), jsonBody);
        log.info("请求体长度: {}", jsonBody.length());

        RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));
        Request httpRequest = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + target.getApiKey())
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .post(body)
                .build();

        try (Response response = openAIClient.newCall(httpRequest).execute()) {
            log.info("收到响应 - Status: {}, Headers: {}", response.code(), response.headers());

            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                log.error("请求失败 - Status: {}, Error: {}", response.code(), errorBody);
                throw new IOException("OpenAI API request failed: " + response.code() + ", Error: " + errorBody);
            }

            String responseBody = response.body().string();
            log.info("收到原始响应 - Status: {}, Body: {}", response.code(), responseBody);

            try {
                ChatResponse chatResponse = objectMapper.readValue(responseBody, ChatResponse.class);
                log.info("解析后的响应 - ID: {}, Choices数量: {}, Choices: {}, Usage: {}",
                    chatResponse.getId(),
                    chatResponse.getChoices() != null ? chatResponse.getChoices().size() : "null",
                    chatResponse.getChoices() != null ? JSON.toJSONString(chatResponse.getChoices()) : "null",
                    chatResponse.getUsage());
                return chatResponse;
            } catch (Exception e) {
                log.error("解析响应失败: {}", e.getMessage(), e);
                throw new IOException("Failed to parse response: " + e.getMessage(), e);
            }
        }
    }

    private String tryRequestStream(ChatRequest request, ModelMappingConfig.TargetConfig target) throws IOException {
        request.setModel(target.getTargetModel());
        String url = target.getTargetUrl();
        String jsonBody = objectMapper.writeValueAsString(request);

        log.info("发送流式请求 - URL: {}, Model: {}, Body: {}", url, target.getTargetModel(), JSON.toJSONString(request));

        RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));
        Request httpRequest = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + target.getApiKey())
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .post(body)
                .build();

        try (Response response = openAIClient.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                log.error("流式请求失败 - Status: {}", response.code());
                throw new IOException("OpenAI API request failed: " + response.code());
            }
            String responseBody = response.body().string();
            log.info("收到流式响应 - Status: {}, Body: {}", response.code(), responseBody);
            return responseBody;
        }
    }
}
