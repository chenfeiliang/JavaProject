package com.example.transfer.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

@Data
@Configuration
public class FallbackModelConfig {
    private final String targetModel;
    private final String targetUrl;
    private final String apiKey;

    public FallbackModelConfig(ObjectMapper objectMapper) throws IOException {
        ClassPathResource resource = new ClassPathResource("fallback-model.json");
        FallbackWrapper wrapper = objectMapper.readValue(resource.getInputStream(), FallbackWrapper.class);

        this.targetModel = wrapper.getTargetModel();
        this.targetUrl = wrapper.getTargetUrl();
        this.apiKey = wrapper.getApiKey();
    }

    @Data
    public static class FallbackWrapper {
        private String targetModel;
        private String targetUrl;
        private String apiKey;
    }
}
