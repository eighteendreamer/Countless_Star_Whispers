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
 * 用户实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")
public class User implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 登录用户名（唯一）
     */
    private String username;

    /**
     * 邮箱（唯一，可为空）
     */
    private String email;

    /**
     * 密码哈希
     */
    private String passwordHash;

    /**
     * 展示昵称
     */
    private String displayName;

    /**
     * 当前头像URL
     */
    private String currentAvatarUrl;

    /**
     * 个性签名
     */
    private String bio;

    /**
     * 出生日期
     */
    private java.time.LocalDate birthday;

    /**
     * 性别：0=保密 1=男 2=女
     */
    private Integer gender;

    /**
     * 国家
     */
    private String country;

    /**
     * 省份/州
     */
    private String province;

    /**
     * 城市/地区
     */
    private String region;

    /**
     * 用户默认聊天角色ID
     */
    private Long defaultRoleId;

    /**
     * 全局背景图URL（除登录页外）
     */
    private String chatBackgroundUrl;

    /**
     * 全局背景透明度 (0-100)
     */
    private Integer chatBackgroundOpacity;

    /**
     * 主题色（HEX格式，如 #667eea）
     */
    private String themeColor;

    /**
     * 输入框透明度 (0-100)
     */
    private Integer inputOpacity;

    /**
     * AI消息框透明度 (0-100)
     */
    private Integer aiMessageOpacity;

    /**
     * 用户消息框透明度 (0-100)
     */
    private Integer userMessageOpacity;

    /**
     * 账号状态：1=启用，0=禁用
     */
    private Integer status;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
