package com.llm.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("chat_message")
public class ChatMessage implements Serializable {

    @TableId(type = IdType.AUTO)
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
     * 当时的角色快照ID
     */
    private Long roleSnapshotId;

    /**
     * 父消息ID
     */
    private Long parentMessageId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 内容类型：text/image/file/audio/json
     */
    private String contentType;

    /**
     * 扩展信息（JSON）
     */
    private String metadata;

    /**
     * token消耗数
     */
    private Integer tokens;

    /**
     * 逻辑删除：0=未删除，1=已删除
     */
    private Integer isDeleted;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
