package com.llm.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 角色带时间信息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleWithTimeDTO {
    
    private Long id;
    private String name;
    private String alias;
    private String avatarUrl;
    private String personality;
    private String toneStyle;
    
    /**
     * 显示时间：最后会话时间或角色创建时间
     */
    private LocalDateTime displayTime;
    
    /**
     * 是否有会话记录
     */
    private Boolean hasSession;
    
    /**
     * 最后一条消息内容（预览，最多8个字）
     */
    private String lastMessage;
}
