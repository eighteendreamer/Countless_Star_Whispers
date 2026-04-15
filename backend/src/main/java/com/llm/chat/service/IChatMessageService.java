package com.llm.chat.service;

import com.llm.chat.entity.ChatMessage;
import com.llm.chat.dto.ChatMessageRequest;
import java.util.List;

/**
 * 消息服务接口
 */
public interface IChatMessageService {

    /**
     * 保存消息
     */
    ChatMessage saveMessage(ChatMessage message);

    /**
     * 根据ID获取消息
     */
    ChatMessage getMessageById(Long messageId);

    /**
     * 根据会话ID获取所有消息
     */
    List<ChatMessage> getMessagesBySessionId(Long sessionId);

    /**
     * 根据会话ID分页获取消息
     */
    List<ChatMessage> getMessagesBySessionIdPaginated(Long sessionId, int pageNum, int pageSize);

    /**
     * 统计会话的消息数
     */
    Integer countMessagesBySessionId(Long sessionId);

    /**
     * 删除消息
     */
    void deleteMessage(Long messageId);

    /**
     * 用户消息和AI回复消息
     */
    void saveUserMessage(Long sessionId, Long userId, Long roleId, String content);

    void saveAssistantMessage(Long sessionId, Long roleId, String content, Integer tokens);
}
