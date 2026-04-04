package com.example.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public class ChatResponse {

    private String id;

    private String object;

    private Long created;

    private String model;

    private List<Choice> choices;

    private Usage usage;

    @Data
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public static class Choice {
        private Integer index;
        private Message message;

        @com.fasterxml.jackson.annotation.JsonProperty("finish_reason")
        private String finishReason;


        public Choice() {
        }

        public Choice(Integer index, Message message, String finishReason) {
            this.index = index;
            this.message = message;
            this.finishReason = finishReason;
        }
    }

    @Data
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public static class Message {
        private String role;
        private Object content;

//        @com.fasterxml.jackson.annotation.JsonProperty("reasoning_content")
//        private String reasoningContent;


        public Message() {
        }

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
//
//        public Message(String role, String content,String reasoningContent) {
//            this.role = role;
//            this.content = content;
//            this.reasoningContent = reasoningContent;
//        }

        @com.fasterxml.jackson.annotation.JsonIgnore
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

    @Data
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public static class Usage {
        @JsonProperty("prompt_tokens")
        private Integer promptTokens;

        @JsonProperty("completion_tokens")
        private Integer completionTokens;

        @JsonProperty("total_tokens")
        private Integer totalTokens;
    }
}
