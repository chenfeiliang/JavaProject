package com.example.transfer.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.List;

@Data
@Configuration
public class ClientConfig {
    private final List<String> apiKeys;

    public ClientConfig(ObjectMapper objectMapper) throws IOException {
        ClassPathResource resource = new ClassPathResource("client-keys.json");
        KeysWrapper wrapper = objectMapper.readValue(resource.getInputStream(), KeysWrapper.class);
        this.apiKeys = wrapper.getApiKeys();
    }

    public boolean isValidKey(String key) {
        return apiKeys != null && apiKeys.contains(key);
    }

    @Data
    public static class KeysWrapper {
        private List<String> apiKeys;
    }
}
