package com.llm.chat.service;

import com.llm.chat.entity.ChatSession;
import com.llm.chat.mapper.ChatSessionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl implements IChatSessionService {

    private final ChatSessionMapper sessionMapper;

    @Override
    @Transactional
    public ChatSession createSession(Long userId, Long roleId, String title) {
        ChatSession session = ChatSession.builder()
                .userId(userId)
                .roleId(roleId)
                .title(title)
                .status("active")
                .messageCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sessionMapper.insert(session);
        log.info("会话创建成功: userId={}, roleId={}", userId, roleId);
        return session;
    }

    @Override
    public ChatSession getSessionById(Long sessionId) {
        return sessionMapper.selectById(sessionId);
    }

    @Override
    public List<ChatSession> getActiveSessionsByUserId(Long userId) {
        return sessionMapper.findActiveSessionsByUserId(userId);
    }

    @Override
    public ChatSession getSessionByUserAndRole(Long userId, Long roleId) {
        return sessionMapper.findByUserIdAndRoleId(userId, roleId);
    }

    @Override
    @Transactional
    public void updateSession(ChatSession session) {
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.updateById(session);
    }

    @Override
    @Transactional
    public void archiveSession(Long sessionId) {
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session != null) {
            session.setStatus("archived");
            session.setUpdatedAt(LocalDateTime.now());
            sessionMapper.updateById(session);
            log.info("会话已存档: {}", sessionId);
        }
    }

    @Override
    @Transactional
    public void deleteSession(Long sessionId) {
        sessionMapper.deleteById(sessionId);
        log.info("会话已删除: {}", sessionId);
    }

    @Override
    public ChatSession getLatestSessionByUserAndRole(Long userId, Long roleId) {
        return sessionMapper.findLatestByUserIdAndRoleId(userId, roleId);
    }
}
