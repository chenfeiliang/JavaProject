package com.example.transfer;

import com.example.transfer.dto.AnthropicMessageRequest;
import com.example.transfer.dto.ChatRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;

/**
 * API 测试类
 * 支持 OpenAI 和 Anthropic 两种格式的测试
 */
public class ApiTest {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String API_KEY = "sk-OTc2LTExMjM0NTY3LTE3NzM3NjY4MDQzMzc=";
    private static final OkHttpClient client = new OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
        try {
            System.out.println("======================================");
            System.out.println("OpenAI 格式接口测试");
            System.out.println("======================================\n");

            testOpenAINonStream();
            testOpenAIStream();

            System.out.println("\n======================================");
            System.out.println("Anthropic 格式接口测试");
            System.out.println("======================================\n");

            testAnthropicNonStream();
            testAnthropicStream();

            System.out.println("\n测试完成！");

        } catch (Exception e) {
            System.err.println("测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试 OpenAI 非流式接口
     */
    private static void testOpenAINonStream() throws IOException {
        System.out.println("1. 测试 OpenAI 非流式接口");
        System.out.println("--------------------------------------");

        ChatRequest request = new ChatRequest();
        request.setModel("qwen3.5");
        request.setMessages(java.util.Collections.singletonList(
            new ChatRequest.Message("user", "你好，请介绍一下你自己")
        ));
        request.setTemperature(0.7);
        request.setMaxTokens(100);

        RequestBody body = RequestBody.create(
            objectMapper.writeValueAsString(request),
            MediaType.parse("application/json")
        );

        Request httpRequest = new Request.Builder()
            .url(BASE_URL + "/v1/chat/completions")
            .addHeader("Authorization", "Bearer " + API_KEY)
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build();

        try (Response response = client.newCall(httpRequest).execute()) {
            System.out.println("Status: " + response.code());
            String responseBody = response.body() != null ? response.body().string() : "Empty response";
            System.out.println("Response: " + prettyPrintJson(responseBody));
        }
    }

    /**
     * 测试 OpenAI 流式接口
     */
    private static void testOpenAIStream() throws IOException {
        System.out.println("\n2. 测试 OpenAI 流式接口");
        System.out.println("--------------------------------------");

        ChatRequest request = new ChatRequest();
        request.setModel("qwen3.5");
        request.setMessages(java.util.Collections.singletonList(
            new ChatRequest.Message("user", "写一首关于春天的诗")
        ));
        request.setTemperature(0.7);
        request.setMaxTokens(100);

        RequestBody body = RequestBody.create(
            objectMapper.writeValueAsString(request),
            MediaType.parse("application/json")
        );

        Request httpRequest = new Request.Builder()
            .url(BASE_URL + "/v1/chat/completions/stream")
            .addHeader("Authorization", "Bearer " + API_KEY)
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build();

        try (Response response = client.newCall(httpRequest).execute()) {
            System.out.println("Status: " + response.code());
            String responseBody = response.body() != null ? response.body().string() : "Empty response";
            System.out.println("Response: " + prettyPrintJson(responseBody));
        }
    }

    /**
     * 测试 Anthropic 非流式接口
     */
    private static void testAnthropicNonStream() throws IOException {
        System.out.println("3. 测试 Anthropic 非流式接口");
        System.out.println("--------------------------------------");

        AnthropicMessageRequest request = new AnthropicMessageRequest();
        request.setModel("qwen3.5");
        request.setMaxTokens(100);
        request.setMessages(java.util.Collections.singletonList(
            new AnthropicMessageRequest.Message("user", "你好，请介绍一下你自己")
        ));
        request.setTemperature(0.7);

        RequestBody body = RequestBody.create(
            objectMapper.writeValueAsString(request),
            MediaType.parse("application/json")
        );

        Request httpRequest = new Request.Builder()
            .url(BASE_URL + "/v1/messages")
            .addHeader("Authorization", "Bearer " + API_KEY)
            .addHeader("Content-Type", "application/json")
            .addHeader("x-api-key", API_KEY)
            .addHeader("anthropic-version", "2023-06-01")
            .post(body)
            .build();

        try (Response response = client.newCall(httpRequest).execute()) {
            System.out.println("Status: " + response.code());
            String responseBody = response.body() != null ? response.body().string() : "Empty response";
            System.out.println("Response: " + prettyPrintJson(responseBody));
        }
    }

    /**
     * 测试 Anthropic 流式接口
     */
    private static void testAnthropicStream() throws IOException {
        System.out.println("\n4. 测试 Anthropic 流式接口");
        System.out.println("--------------------------------------");

        AnthropicMessageRequest request = new AnthropicMessageRequest();
        request.setModel("qwen3.5");
        request.setMaxTokens(100);
        request.setMessages(java.util.Collections.singletonList(
            new AnthropicMessageRequest.Message("user", "写一首关于春天的诗")
        ));
        request.setTemperature(0.7);

        RequestBody body = RequestBody.create(
            objectMapper.writeValueAsString(request),
            MediaType.parse("application/json")
        );

        Request httpRequest = new Request
.Builder()
            .url(BASE_URL + "/v1/messages/stream")
            .addHeader("Authorization", "Bearer " + API_KEY)
            .addHeader("Content-Type", "application/json")
            .addHeader("x-api-key", API_KEY)
            .addHeader("anthropic-version", "2023-06-01")
            .post(body)
            .build();

        try (Response response = client.newCall(httpRequest).execute()) {
            System.out.println("Status: " + response.code());
            String responseBody = response.body() != null ? response.body().string() : "Empty response";
            System.out.println("Response: " + prettyPrintJson(responseBody));
        }
    }

    /**
     * 格式化 JSON 输出
     */
    private static String prettyPrintJson(String json) {
        try {
            Object jsonObj = objectMapper.readValue(json, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObj);
        } catch (Exception e) {
            return json;
        }
    }
}
