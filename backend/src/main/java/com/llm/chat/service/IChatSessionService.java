package com.llm.chat.service;

import com.llm.chat.entity.ChatSession;
import java.util.List;

/**
 * 会话服务接口
 */
public interface IChatSessionService {

    /**
     * 创建会话
     */
    ChatSession createSession(Long userId, Long roleId, String title);

    /**
     * 根据ID获取会话
     */
    ChatSession getSessionById(Long sessionId);

    /**
     * 根据用户ID获取所有活跃会话
     */
    List<ChatSession> getActiveSessionsByUserId(Long userId);

    /**
     * 根据用户ID和角色ID查询会话
     */
    ChatSession getSessionByUserAndRole(Long userId, Long roleId);

    /**
     * 更新会话
     */
    void updateSession(ChatSession session);

    /**
     * 存档会话
     */
    void archiveSession(Long sessionId);

    /**
     * 删除会话
     */
    void deleteSession(Long sessionId);

    /**
     * 获取用户和角色的最新会话
     */
    ChatSession getLatestSessionByUserAndRole(Long userId, Long roleId);
}
