package com.example.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public class AnthropicMessageResponse {

    private String id;

    private String type;

    private String model;

    private Integer stopReason;

    private String stopSequence;

    private Usage usage;

    private List<Content> content;

    @Data
    public static class Usage {
        @JsonProperty("input_tokens")
        private Integer inputTokens;

        @JsonProperty("output_tokens")
        private Integer outputTokens;
    }

    @Data
    public static class Content {
        private String type;
        private String text;
    }
}
