package com.example.transfer.service;

import com.alibaba.fastjson2.JSON;
import com.example.transfer.config.FallbackModelConfig;
import com.example.transfer.config.ModelMappingConfig;
import com.example.transfer.dto.AnthropicMessageRequest;
import com.example.transfer.dto.AnthropicMessageResponse;
import com.example.transfer.dto.ChatResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnthropicService {

    private static final Logger log = LoggerFactory.getLogger(AnthropicService.class);

    private final OkHttpClient openAIClient;
    private final FallbackModelConfig fallbackModelConfig;
    private final ObjectMapper objectMapper;
    private final ModelMappingConfig modelMappingConfig;

    public AnthropicMessageResponse message(AnthropicMessageRequest request) throws IOException {
        String userModel = request.getModel();
        List<ModelMappingConfig.TargetConfig> targets = modelMappingConfig.getTargets(userModel);

        if (targets != null && !targets.isEmpty()) {
            for (ModelMappingConfig.TargetConfig target : targets) {
                try {
                    AnthropicMessageResponse response = tryRequest(request, target);
                    log.info("Anthropic 请求成功 - Target URL: {}, response: {}", target.getTargetUrl(), JSON.toJSONString(response));
                    return response;
                } catch (IOException e) {
                    log.error("Anthropic 请求失败 - Target URL: {}, Error: {}", target.getTargetUrl(), e.getMessage());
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

    public String messageStream(AnthropicMessageRequest request) throws IOException {
        String userModel = request.getModel();
        List<ModelMappingConfig.TargetConfig> targets = modelMappingConfig.getTargets(userModel);

        if (targets != null && !targets.isEmpty()) {
            for (ModelMappingConfig.TargetConfig target : targets) {
                try {
                    String response = tryRequestStream(request, target);
                    log.info("Anthropic 流式请求成功 - Target URL: {}", target.getTargetUrl());
                    return response;
                } catch (IOException e) {
                    log.error("Anthropic 流式请求失败 - Target URL: {}, Error: {}", target.getTargetUrl(), e.getMessage());
                }
            }
            throw new IOException("All target configurations failed for model: " + userModel);
        } else {
            String targetModel = fallbackModelConfig.getTargetModel();
            String targetUrl = fallbackModelConfig.getTargetUrl();
            String apiKey = fallbackModelConfig.getApiKey();
            if(StringUtils.isEmpty(apiKey)){
                throw new IOException("All target configurations failed for model: " + userModel);
            }
            request.setModel(targetModel);
            return tryRequestStream(request, new ModelMappingConfig.TargetConfig(targetModel, targetUrl, apiKey));
        }
    }

    private AnthropicMessageResponse tryRequest(AnthropicMessageRequest request, ModelMappingConfig.TargetConfig target) throws IOException {
        request.setModel(target.getTargetModel());
        String url = target.getTargetUrl();
        String jsonBody = objectMapper.writeValueAsString(request);

        log.info("发送 Anthropic 请求 - URL: {}, Model: {}, Body: {}", url, target.getTargetModel(), JSON.toJSONString(request));

        RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));
        Request httpRequest = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + target.getApiKey())
                .post(body)
                .build();

        try (Response response = openAIClient.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                log.error("Anthropic 请求失败 - Status: {}, Error: {}", response.code(), errorBody);
                throw new IOException("Anthropic API request failed: " + response.code() + ", Error: " + errorBody);
            }

            String responseBody = response.body().string();
            log.info("收到 Anthropic 响应 - Status: {}, Body: {}", response.code(), responseBody);

            // 解析 OpenAI 格式的响应
            ChatResponse openAIResponse = objectMapper.readValue(responseBody, ChatResponse.class);

            // 转换为 Anthropic 格式
            AnthropicMessageResponse anthropicResponse = new AnthropicMessageResponse();
            anthropicResponse.setId(openAIResponse.getId());
            anthropicResponse.setType("message");
            anthropicResponse.setModel(openAIResponse.getModel());

            if (openAIResponse.getChoices() != null && !openAIResponse.getChoices().isEmpty()) {
                ChatResponse.Choice openAIChoice = openAIResponse.getChoices().get(0);
                anthropicResponse.setStopReason("stop".equals(openAIChoice.getFinishReason()) ? 1 : 0);

                if (openAIChoice.getMessage() != null && openAIChoice.getMessage().getContentAsString() != null) {
                    AnthropicMessageResponse.Content content = new AnthropicMessageResponse.Content();
                    content.setType("text");
                    content.setText(openAIChoice.getMessage().getContentAsString());
                    anthropicResponse.setContent(java.util.Collections.singletonList(content));
                }
            }

            if (openAIResponse.getUsage() != null) {
                AnthropicMessageResponse.Usage usage = new AnthropicMessageResponse.Usage();
                usage.setInputTokens(openAIResponse.getUsage().getPromptTokens());
                usage.setOutputTokens(openAIResponse.getUsage().getCompletionTokens());
                anthropicResponse.setUsage(usage);
            }

            return anthropicResponse;
        }
    }

    private String tryRequestStream(AnthropicMessageRequest request, ModelMappingConfig.TargetConfig target) throws IOException {
        request.setModel(target.getTargetModel());
        String url = target.getTargetUrl();
        String jsonBody = objectMapper.writeValueAsString(request);

        log.info("发送 Anthropic 流式请求 - URL: {}, Model: {}, Body: {}", url, target.getTargetModel(), JSON.toJSONString(request));

        RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));
        Request httpRequest = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + target.getApiKey())
                .post(body)
                .build();

        try (Response response = openAIClient.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                log.error("Anthropic 流式请求失败 - Status: {}", response.code());
                throw new IOException("Anthropic API request failed: " + response.code());
            }
            String responseBody = response.body().string();
            log.info("收到 Anthropic 流式响应 - Status: {}, Body: {}", response.code(), responseBody);
            return responseBody;
        }
    }
}
