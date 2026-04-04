package com.example.transfer.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Configuration
public class ModelMappingConfig {

    private final Map<String, List<TargetConfig>> targetsMapping = new HashMap<>();

    public ModelMappingConfig(ObjectMapper objectMapper) throws IOException {
        ClassPathResource resource = new ClassPathResource("model-mapping.json");
        MappingWrapper wrapper = objectMapper.readValue(resource.getInputStream(), MappingWrapper.class);
        if (wrapper.getMappings() != null) {
            for (MappingEntry entry : wrapper.getMappings()) {
                if (entry.getUserModel() != null && entry.getTargets() != null) {
                    targetsMapping.put(entry.getUserModel(), entry.getTargets());
                }
            }
        }
    }

    public List<TargetConfig> getTargets(String userModel) {
        return targetsMapping.get(userModel);
    }

    @Data
    public static class TargetConfig {
        private String targetModel;
        private String targetUrl;
        private String apiKey;

        public TargetConfig(String targetModel, String targetUrl, String apiKey) {
            this.targetModel = targetModel;
            this.targetUrl = targetUrl;
            this.apiKey = apiKey;
        }

        public TargetConfig() {
        }
    }

    @Data
    public static class MappingEntry {
        private String userModel;
        private List<TargetConfig> targets;
    }

    @Data
    public static class MappingWrapper {
        private List<MappingEntry> mappings;
    }
}
