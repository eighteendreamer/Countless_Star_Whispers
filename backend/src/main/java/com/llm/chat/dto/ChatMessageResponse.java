package com.llm.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊天消息响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageResponse {

    /**
     * 消息ID
     */
    private Long id;

    /**
     * 会话ID
     */
    private Long sessionId;

    /**
     * 发送方类型：user/assistant/system
     */
    private String senderType;

    /**
     * 发送者用户ID
     */
    private Long senderUserId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 内容类型
     */
    private String contentType;

    /**
     * token消耗数
     */
    private Integer tokens;

    /**
     * 创建时间
     */
    private String createdAt;
}
