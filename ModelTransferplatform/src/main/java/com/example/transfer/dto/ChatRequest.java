package com.example.transfer.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
public class ChatRequest {

    private String model;

    private List<Message> messages;

    private Double temperature;

    @JsonProperty("max_tokens")
    private Integer maxTokens;

    @JsonProperty("top_p")
    private Double topP;

    private String frequencyPenalty;

    private String presencePenalty;

    private String stop;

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
