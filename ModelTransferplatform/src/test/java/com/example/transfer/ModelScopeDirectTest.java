package com.example.transfer;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 直接测试 ModelScope API
 * 用于诊断 API 调用问题
 */
public class ModelScopeDirectTest {

    private static final String MODELSCOPE_API_URL = "https://api-inference.modelscope.cn/v1/chat/completions";
    private static final String API_KEY = "ms-eefba3af-7b81-4ebf-a5ed-c638de41569f";

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build();

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
        try {
            System.out.println("======================================");
            System.out.println("ModelScope API 直接测试");
            System.out.println("======================================\n");

            testSimpleRequest();
            testRequestWithSystemPrompt();
            testAlternativeFormat();

            System.out.println("\n测试完成！");

        } catch (Exception e) {
            System.err.println("测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试最简单的请求格式
     */
    private static void testSimpleRequest() throws Exception {
        System.out.println("1. 测试最简单的请求格式");
        System.out.println("--------------------------------------");

        Map<String, Object> request = new HashMap<>();
        request.put("model", "Qwen/Qwen3.5-35B-A3B");

        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", "你好");
        request.put("messages", Collections.singletonList(message));
        request.put("max_tokens", 50);

        sendRequest(request);
    }

    /**
     * 测试带有 system prompt 的请求
     */
    private static void testRequestWithSystemPrompt() throws Exception {
        System.out.println("\n2. 测试带有 system prompt 的请求");
        System.out.println("--------------------------------------");

        Map<String, Object> request = new HashMap<>();
        request.put("model", "Qwen/Qwen3.5-35B-A3B");

        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个有帮助的助手。");

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", "你好");

        request.put("messages", Arrays.asList(systemMessage, userMessage));
        request.put("max_tokens", 50);

        sendRequest(request);
    }

    /**
     * 测试另一种格式（使用 qwen3.5 作为 model 名称）
     */
    private static void testAlternativeFormat() throws Exception {
        System.out.println("\n3. 测试使用 qwen3.5 作为 model 名称");
        System.out.println("--------------------------------------");

        Map<String, Object> request = new HashMap<>();
        request.put("model", "qwen3.5");

        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", "你好");
        request.put("messages", Collections.singletonList(message));
        request.put("max_tokens", 50);

        sendRequest(request);
    }

    /**
     * 发送请求到 ModelScope API
     */
    private static void sendRequest(Map<String, Object> request) throws Exception {
        String jsonBody = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request);
        System.out.println("请求体:");
        System.out.println(jsonBody);
        System.out.println();

        RequestBody body = RequestBody.create(
                objectMapper.writeValueAsString(request),
                MediaType.parse("application/json")
        );

        Request httpRequest = new Request.Builder()
                .url(MODELSCOPE_API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = client.newCall(httpRequest).execute()) {
            System.out.println("响应状态码: " + response.code());
            System.out.println("响应头:");
            for (String name : response.headers().names()) {
                System.out.println("  " + name + ": " + response.header(name));
            }

            String responseBody = response.body() != null ? response.body().string() : "Empty response";
            System.out.println("\n响应体:");
            if (responseBody.isEmpty()) {
                System.out.println("[空响应]");
            } else {
                try {
                    Object jsonObj = objectMapper.readValue(responseBody, Object.class);
                    System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObj));
                } catch (Exception e) {
                    System.out.println(responseBody);
                }
            }
        }
        System.out.println();
    }
}
