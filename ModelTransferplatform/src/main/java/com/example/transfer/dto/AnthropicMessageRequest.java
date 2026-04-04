package com.example.transfer.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
public class AnthropicMessageRequest {

    private String model;

    @JsonProperty("max_tokens")
    private Integer maxTokens;

    private List<Message> messages;

    private Map<String, Object> metadata;

    private Double temperature;

    @JsonProperty("top_p")
    private Double topP;

    @JsonProperty("top_k")
    private Integer topK;

    private String stream;

    @Data
    public static class Message {
        private String role;
        private Object content;

        public Message() {
        }

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        @JsonIgnore
        public String getContentAsString() {
            if (content == null) {
                return null;
            }
            if (content instanceof String) {
                return (String) content;
            }
            return content.toString();
        }
    }
}
