package com.llm.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊天消息请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageRequest {

    /**
     * 会话ID
     */
    private Long sessionId;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 内容类型：text/image/file等
     */
    private String contentType;
}
