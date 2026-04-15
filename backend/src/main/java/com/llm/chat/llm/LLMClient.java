package com.llm.chat.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * LLM 客户端 - 用于调用大模型API（如通义千问）
 */
@Slf4j
@Component
public class LLMClient {

    @Value("${llm.base-url:https://api.ppinfra.com/openai}")
    private String baseUrl;

    @Value("${llm.api-key}")
    private String apiKey;

    @Value("${llm.model:qwen/qwen3-vl-235b-a22b-instruct}")
    @Getter
    private String model;

    @Value("${llm.timeout:60}")
    private long timeout;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public LLMClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(timeout, TimeUnit.SECONDS)
                .readTimeout(timeout, TimeUnit.SECONDS)
                .writeTimeout(timeout, TimeUnit.SECONDS)
                .build();
    }

    /**
     * 同步调用LLM API
     */
    public LLMResponse chat(String systemPrompt, String userMessage) throws IOException {
        List<LLMRequest.Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            messages.add(LLMRequest.Message.builder()
                    .role("system")
                    .content(systemPrompt)
                    .build());
        }
        messages.add(LLMRequest.Message.builder()
                .role("user")
                .content(userMessage)
                .build());

        LLMRequest request = LLMRequest.builder()
                .model(model)
                .messages(messages)
                .temperature(0.7)
                .maxTokens(2000)
                .stream(false)
                .build();

        return executeRequest(request);
    }

    /**
     * 同步调用LLM API（带历史消息）
     */
    public LLMResponse chat(String systemPrompt, List<LLMRequest.Message> historyMessages, String userMessage) throws IOException {
        List<LLMRequest.Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            messages.add(LLMRequest.Message.builder()
                    .role("system")
                    .content(systemPrompt)
                    .build());
        }
        messages.addAll(historyMessages);
        messages.add(LLMRequest.Message.builder()
                .role("user")
                .content(userMessage)
                .build());

        LLMRequest request = LLMRequest.builder()
                .model(model)
                .messages(messages)
                .temperature(0.7)
                .maxTokens(2000)
                .stream(false)
                .build();

        return executeRequest(request);
    }

    /**
     * 流式调用LLM API（SSE）
     */
    public void chatStream(String systemPrompt, String userMessage, Consumer<String> onChunk, Consumer<Exception> onError, Runnable onComplete) {
        List<LLMRequest.Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            messages.add(LLMRequest.Message.builder()
                    .role("system")
                    .content(systemPrompt)
                    .build());
        }
        messages.add(LLMRequest.Message.builder()
                .role("user")
                .content(userMessage)
                .build());

        LLMRequest request = LLMRequest.builder()
                .model(model)
                .messages(messages)
                .temperature(0.7)
                .maxTokens(2000)
                .stream(true)
                .build();

        executeStreamRequest(request, onChunk, onError, onComplete);
    }

    /**
     * 流式调用LLM API（SSE，带历史消息）
     */
    public void chatStream(String systemPrompt, List<LLMRequest.Message> historyMessages, String userMessage, 
                          Consumer<String> onChunk, Consumer<Exception> onError, Runnable onComplete) {
        List<LLMRequest.Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            messages.add(LLMRequest.Message.builder()
                    .role("system")
                    .content(systemPrompt)
                    .build());
        }
        messages.addAll(historyMessages);
        messages.add(LLMRequest.Message.builder()
                .role("user")
                .content(userMessage)
                .build());

        LLMRequest request = LLMRequest.builder()
                .model(model)
                .messages(messages)
                .temperature(0.7)
                .maxTokens(2000)
                .stream(true)
                .build();

        executeStreamRequest(request, onChunk, onError, onComplete);
    }

    /**
     * 执行同步请求
     */
    private LLMResponse executeRequest(LLMRequest request) throws IOException {
        String requestBody = objectMapper.writeValueAsString(request);
        RequestBody body = RequestBody.create(requestBody, MediaType.parse("application/json"));

        Request httpRequest = new Request.Builder()
                .url(baseUrl + "/v1/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = httpClient.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                throw new IOException("LLM API error: " + response.code() + " " + errorBody);
            }

            String responseBody = response.body().string();
            return objectMapper.readValue(responseBody, LLMResponse.class);
        }
    }

    /**
     * 执行流式请求
     */
    private void executeStreamRequest(LLMRequest request, Consumer<String> onChunk, Consumer<Exception> onError, Runnable onComplete) {
        try {
            String requestBody = objectMapper.writeValueAsString(request);
            RequestBody body = RequestBody.create(requestBody, MediaType.parse("application/json"));

            Request httpRequest = new Request.Builder()
                    .url(baseUrl + "/v1/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .post(body)
                    .build();

            httpClient.newCall(httpRequest).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    log.error("LLM stream request failed", e);
                    onError.accept(e);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        onError.accept(new IOException("LLM API error: " + response.code()));
                        return;
                    }

                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(response.body().byteStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6);
                                if (!data.equals("[DONE]")) {
                                    try {
                                        LLMResponse streamResponse = objectMapper.readValue(data, LLMResponse.class);
                                        if (streamResponse.getChoices() != null && !streamResponse.getChoices().isEmpty()) {
                                            LLMResponse.Choice choice = streamResponse.getChoices().get(0);
                                            String content = null;
                                            
                                            // 流式响应使用delta字段
                                            if (choice.getDelta() != null && choice.getDelta().getContent() != null) {
                                                content = choice.getDelta().getContent();
                                            }
                                            // 非流式响应使用message字段
                                            else if (choice.getMessage() != null && choice.getMessage().getContent() != null) {
                                                content = choice.getMessage().getContent();
                                            }
                                            
                                            if (content != null && !content.isEmpty()) {
                                                onChunk.accept(content);
                                            }
                                        }
                                    } catch (Exception e) {
                                        log.error("Failed to parse stream response: {}", data, e);
                                    }
                                }
                            }
                        }
                        // 流式响应完成
                        if (onComplete != null) {
                            onComplete.run();
                        }
                    }
                }
            });
        } catch (Exception e) {
            log.error("LLM stream request error", e);
            onError.accept(e);
        }
    }
}
