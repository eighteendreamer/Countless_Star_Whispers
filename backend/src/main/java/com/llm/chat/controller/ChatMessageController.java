package com.llm.chat.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.llm.chat.dto.ApiResponse;
import com.llm.chat.dto.ChatMessageRequest;
import com.llm.chat.dto.ChatMessageResponse;
import com.llm.chat.entity.ChatMessage;
import com.llm.chat.entity.ChatRole;
import com.llm.chat.entity.ChatSession;
import com.llm.chat.exception.BusinessException;
import com.llm.chat.llm.LLMClient;
import com.llm.chat.llm.LLMRequest;
import com.llm.chat.llm.LLMResponse;
import com.llm.chat.service.IChatMessageService;
import com.llm.chat.service.IChatRoleService;
import com.llm.chat.service.IChatSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 聊天消息控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Tag(name = "聊天消息", description = "消息发送、查询等")
@cn.dev33.satoken.annotation.SaCheckLogin  // 所有方法需要登录
public class ChatMessageController {

    private final IChatMessageService messageService;
    private final IChatSessionService sessionService;
    private final IChatRoleService roleService;
    private final LLMClient llmClient;

    /**
     * 获取会话的消息列表
     */
    @GetMapping("/session/{sessionId}")
    @Operation(summary = "获取会话消息")
    public ApiResponse<List<ChatMessageResponse>> getSessionMessages(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "50") int pageSize) {
        Long userId = StpUtil.getLoginIdAsLong();
        ChatSession session = sessionService.getSessionById(sessionId);
        if (session == null) {
            throw BusinessException.notFound("会话不存在");
        }
        if (!session.getUserId().equals(userId)) {
            throw BusinessException.forbidden("无权限查看此会话");
        }

        List<ChatMessage> messages = messageService.getMessagesBySessionIdPaginated(sessionId, pageNum, pageSize);
        List<ChatMessageResponse> responses = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (ChatMessage msg : messages) {
            responses.add(ChatMessageResponse.builder()
                    .id(msg.getId())
                    .sessionId(msg.getSessionId())
                    .senderType(msg.getSenderType())
                    .senderUserId(msg.getSenderUserId())
                    .content(msg.getContent())
                    .contentType(msg.getContentType())
                    .tokens(msg.getTokens())
                    .createdAt(msg.getCreatedAt().format(formatter))
                    .build());
        }

        return ApiResponse.success(responses);
    }

    /**
     * 发送消息（同步，返回完整响应）
     */
    @PostMapping("/send")
    @Operation(summary = "发送消息", description = "发送用户消息并获取AI回复")
    public ApiResponse<ChatMessageResponse> sendMessage(@RequestBody ChatMessageRequest request) throws IOException {
        Long userId = StpUtil.getLoginIdAsLong();
        ChatSession session = sessionService.getSessionById(request.getSessionId());
        if (session == null) {
            throw BusinessException.notFound("会话不存在");
        }
        if (!session.getUserId().equals(userId)) {
            throw BusinessException.forbidden("无权限操作此会话");
        }

        // 保存用户消息
        messageService.saveUserMessage(request.getSessionId(), userId, session.getRoleId(), request.getContent());

        // 获取角色信息
        ChatRole role = roleService.getRoleById(session.getRoleId());
        if (role == null) {
            throw BusinessException.notFound("角色不存在");
        }

            // 获取历史消息
            List<ChatMessage> messages = messageService.getMessagesBySessionId(request.getSessionId());
            List<LLMRequest.Message> historyMessages = new ArrayList<>();
            for (ChatMessage msg : messages) {
                if (!msg.getId().equals(messages.get(messages.size() - 1).getId())) { // 排除最后一条用户消息
                    historyMessages.add(LLMRequest.Message.builder()
                            .role(msg.getSenderType())
                            .content(msg.getContent())
                            .build());
                }
            }

            // 调用LLM
            LLMResponse response = llmClient.chat(role.getSystemPrompt(), historyMessages, request.getContent());
            String aiContent = response.getChoices().get(0).getMessage().getContent();
            Integer tokens = response.getUsage().getCompletionTokens();

            // 保存AI回复
            messageService.saveAssistantMessage(request.getSessionId(), session.getRoleId(), aiContent, tokens);

        return ApiResponse.success(ChatMessageResponse.builder()
                .sessionId(request.getSessionId())
                .senderType("assistant")
                .content(aiContent)
                .contentType("text")
                .tokens(tokens)
                .build(), "消息发送成功");
    }

    /**
     * 流式发送消息（SSE）
     * 注意：EventSource 不支持自定义请求头，所以token通过URL参数传递
     */
    @GetMapping(path = "/send-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式发送消息", description = "发送消息并通过SSE流式返回AI回复")
    @cn.dev33.satoken.annotation.SaIgnore  // 忽略Sa-Token拦截，手动验证token
    public SseEmitter sendMessageStream(
            @RequestParam Long sessionId,
            @RequestParam String content,
            @RequestParam(required = false) String token) {
        SseEmitter emitter = new SseEmitter(300000L); // 5分钟超时

        // 手动验证token（因为EventSource不支持请求头）
        Long userId;
        try {
            if (token != null && !token.isEmpty()) {
                // 从URL参数中获取token并验证
                userId = Long.parseLong(StpUtil.getLoginIdByToken(token).toString());
            } else {
                // 尝试从请求头中获取（兼容其他客户端）
                userId = StpUtil.getLoginIdAsLong();
            }
        } catch (Exception e) {
            log.error("Token验证失败", e);
            try {
                emitter.send(SseEmitter.event().id("error").data("未登录或登录已过期"));
                emitter.complete();
            } catch (IOException ioException) {
                log.error("发送错误消息失败", ioException);
            }
            return emitter;
        }

        final Long finalUserId = userId;

        new Thread(() -> {
            try {
                ChatSession session = sessionService.getSessionById(sessionId);
                if (session == null) {
                    emitter.send(SseEmitter.event().id("error").data("会话不存在"));
                    emitter.complete();
                    return;
                }
                if (!session.getUserId().equals(finalUserId)) {
                    emitter.send(SseEmitter.event().id("error").data("无权限操作此会话"));
                    emitter.complete();
                    return;
                }

                // 保存用户消息
                messageService.saveUserMessage(sessionId, finalUserId, session.getRoleId(), content);

                // 获取角色信息
                ChatRole role = roleService.getRoleById(session.getRoleId());
                if (role == null) {
                    emitter.send(SseEmitter.event().id("error").data("角色不存在"));
                    emitter.complete();
                    return;
                }

                // 获取历史消息
                List<ChatMessage> messages = messageService.getMessagesBySessionId(sessionId);
                List<LLMRequest.Message> historyMessages = new ArrayList<>();
                for (ChatMessage msg : messages) {
                    if (!msg.getId().equals(messages.get(messages.size() - 1).getId())) {
                        historyMessages.add(LLMRequest.Message.builder()
                                .role(msg.getSenderType())
                                .content(msg.getContent())
                                .build());
                    }
                }

                // 流式调用LLM
                StringBuilder fullContent = new StringBuilder();
                StringBuilder processedContent = new StringBuilder();
                
                llmClient.chatStream(role.getSystemPrompt(), historyMessages, content,
                        // onChunk: 接收每个数据块
                        chunk -> {
                            try {
                                // 累积原始内容（用于保存到数据库）
                                fullContent.append(chunk);
                                
                                // 直接发送原始chunk（不处理）
                                emitter.send(SseEmitter.event().id("data").data(chunk));
                            } catch (IOException e) {
                                log.error("SSE send error", e);
                            }
                        },
                        // onError: 处理错误
                        error -> {
                            try {
                                emitter.send(SseEmitter.event().id("error").data(error.getMessage()));
                                emitter.complete();
                            } catch (IOException e) {
                                log.error("SSE error send failed", e);
                            }
                        },
                        // onComplete: 流式响应完成
                        () -> {
                            try {
                                // 保存AI回复消息（保存原始内容）
                                messageService.saveAssistantMessage(sessionId, session.getRoleId(), fullContent.toString(), null);
                                // 发送完成信号
                                emitter.send(SseEmitter.event().id("done").data("完成"));
                                emitter.complete();
                            } catch (IOException e) {
                                log.error("SSE complete error", e);
                            }
                        });
            } catch (Exception e) {
                log.error("流式消息处理失败", e);
                try {
                    emitter.send(SseEmitter.event().id("error").data(e.getMessage()));
                    emitter.complete();
                } catch (IOException ioException) {
                    log.error("emitter error", ioException);
                }
            }
        }).start();

        return emitter;
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{messageId}")
    @Operation(summary = "删除消息")
    public ApiResponse<Void> deleteMessage(@PathVariable Long messageId) {
        Long userId = StpUtil.getLoginIdAsLong();
        ChatMessage message = messageService.getMessageById(messageId);
        if (message == null) {
            throw BusinessException.notFound("消息不存在");
        }

        ChatSession session = sessionService.getSessionById(message.getSessionId());
        if (!session.getUserId().equals(userId)) {
            throw BusinessException.forbidden("无权限删除此消息");
        }

        messageService.deleteMessage(messageId);
        return ApiResponse.success(null, "消息已删除");
    }

}
