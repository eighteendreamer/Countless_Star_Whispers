package com.llm.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 角色操作历史记录实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("chat_role_history")
public class ChatRoleHistory implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 执行者用户ID
     */
    private Long userId;

    /**
     * 关联角色ID
     */
    private Long roleId;

    /**
     * 行为类型
     */
    private String action;

    /**
     * 操作详情（JSON）
     */
    private String detail;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
