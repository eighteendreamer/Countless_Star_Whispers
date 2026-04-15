package com.llm.chat.service;

import com.llm.chat.entity.ChatMessage;
import com.llm.chat.mapper.ChatMessageMapper;
import com.llm.chat.mapper.ChatSessionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements IChatMessageService {

    private final ChatMessageMapper messageMapper;
    private final ChatSessionMapper sessionMapper;

    @Override
    @Transactional
    public ChatMessage saveMessage(ChatMessage message) {
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);
        return message;
    }

    @Override
    public ChatMessage getMessageById(Long messageId) {
        return messageMapper.selectById(messageId);
    }

    @Override
    public List<ChatMessage> getMessagesBySessionId(Long sessionId) {
        return messageMapper.findBySessionId(sessionId);
    }

    @Override
    public List<ChatMessage> getMessagesBySessionIdPaginated(Long sessionId, int pageNum, int pageSize) {
        long offset = (long) (pageNum - 1) * pageSize;
        return messageMapper.findBySessionIdPaginated(sessionId, offset, pageSize);
    }

    @Override
    public Integer countMessagesBySessionId(Long sessionId) {
        return messageMapper.countBySessionId(sessionId);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId) {
        ChatMessage message = messageMapper.selectById(messageId);
        if (message != null) {
            message.setIsDeleted(1);
            messageMapper.updateById(message);
        }
    }

    @Override
    @Transactional
    public void saveUserMessage(Long sessionId, Long userId, Long roleId, String content) {
        ChatMessage message = ChatMessage.builder()
                .sessionId(sessionId)
                .senderType("user")
                .senderUserId(userId)
                .roleSnapshotId(roleId)
                .content(content)
                .contentType("text")
                .isDeleted(0)
                .createdAt(LocalDateTime.now())
                .build();

        messageMapper.insert(message);
        updateSessionMessageCount(sessionId);
    }

    @Override
    @Transactional
    public void saveAssistantMessage(Long sessionId, Long roleId, String content, Integer tokens) {
        ChatMessage message = ChatMessage.builder()
                .sessionId(sessionId)
                .senderType("assistant")
                .roleSnapshotId(roleId)
                .content(content)
                .contentType("text")
                .tokens(tokens)
                .isDeleted(0)
                .createdAt(LocalDateTime.now())
                .build();

        messageMapper.insert(message);
        updateSessionMessageCount(sessionId);
    }

    /**
     * 更新会话的消息数和最后消息时间
     */
    private void updateSessionMessageCount(Long sessionId) {
        Integer count = countMessagesBySessionId(sessionId);
        var session = sessionMapper.selectById(sessionId);
        if (session != null) {
            session.setMessageCount(count);
            session.setLastMessageAt(LocalDateTime.now());
            sessionMapper.updateById(session);
        }
    }
}
