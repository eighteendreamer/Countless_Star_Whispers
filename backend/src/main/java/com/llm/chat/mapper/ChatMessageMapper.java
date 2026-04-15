package com.llm.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.llm.chat.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 消息Mapper
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    /**
     * 根据会话ID查询消息（按创建时间升序）
     */
    @Select("SELECT * FROM chat_message WHERE session_id = #{sessionId} AND is_deleted = 0 ORDER BY created_at ASC")
    List<ChatMessage> findBySessionId(Long sessionId);

    /**
     * 根据会话ID分页查询消息
     */
    @Select("SELECT * FROM chat_message WHERE session_id = #{sessionId} AND is_deleted = 0 ORDER BY created_at ASC LIMIT #{offset}, #{limit}")
    List<ChatMessage> findBySessionIdPaginated(Long sessionId, long offset, long limit);

    /**
     * 统计会话的消息数
     */
    @Select("SELECT COUNT(*) FROM chat_message WHERE session_id = #{sessionId} AND is_deleted = 0")
    Integer countBySessionId(Long sessionId);

    /**
     * 查询会话的最新消息
     */
    @Select("SELECT * FROM chat_message WHERE session_id = #{sessionId} AND is_deleted = 0 ORDER BY created_at DESC LIMIT 1")
    ChatMessage findLatestBySessionId(Long sessionId);
}
