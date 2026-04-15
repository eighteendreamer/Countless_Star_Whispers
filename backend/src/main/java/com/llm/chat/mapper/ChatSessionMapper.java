package com.llm.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.llm.chat.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 会话Mapper
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

    /**
     * 根据用户ID查询其活跃会话
     */
    @Select("SELECT * FROM chat_session WHERE user_id = #{userId} AND status = 'active' ORDER BY last_message_at DESC")
    List<ChatSession> findActiveSessionsByUserId(Long userId);

    /**
     * 根据用户ID和角色ID查询会话
     */
    @Select("SELECT * FROM chat_session WHERE user_id = #{userId} AND role_id = #{roleId} ORDER BY created_at DESC LIMIT 1")
    ChatSession findByUserIdAndRoleId(Long userId, Long roleId);

    /**
     * 根据用户ID和角色ID查询最新会话（按更新时间排序）
     */
    @Select("SELECT * FROM chat_session WHERE user_id = #{userId} AND role_id = #{roleId} AND status = 'active' ORDER BY updated_at DESC LIMIT 1")
    ChatSession findLatestByUserIdAndRoleId(Long userId, Long roleId);
}
