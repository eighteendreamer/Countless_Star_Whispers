package com.llm.chat.llm;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * LLM API 响应对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LLMResponse {

    /**
     * 模型名称
     */
    private String model;

    /**
     * 完成选项
     */
    private List<Choice> choices;

    /**
     * 使用的tokens
     */
    private Usage usage;

    /**
     * 创建时间
     */
    private Long created;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Choice {
        /**
         * 消息内容（非流式响应）
         */
        private Message message;

        /**
         * 增量内容（流式响应）
         */
        private Message delta;

        /**
         * 完成原因
         */
        @JsonProperty("finish_reason")
        private String finishReason;

        /**
         * 索引
         */
        private Integer index;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Message {
        /**
         * 角色
         */
        private String role;

        /**
         * 消息内容
         */
        private String content;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Usage {
        /**
         * 提示词tokens
         */
        @JsonProperty("prompt_tokens")
        private Integer promptTokens;

        /**
         * 完成tokens
         */
        @JsonProperty("completion_tokens")
        private Integer completionTokens;

        /**
         * 总tokens
         */
        @JsonProperty("total_tokens")
        private Integer totalTokens;
    }
}
