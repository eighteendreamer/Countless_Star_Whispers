package com.llm.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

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
     * 访问令牌
     */
    private String token;

    /**
     * 令牌类型
     */
    private String tokenType;

    /**
     * 过期时间（秒）
     */
    private Long expiresIn;
}
