package com.llm.chat.service;

import com.llm.chat.entity.User;
import com.llm.chat.dto.LoginRequest;
import com.llm.chat.dto.RegisterRequest;
import com.llm.chat.dto.LoginResponse;

/**
 * 用户服务接口
 */
public interface IUserService {

    /**
     * 用户注册
     */
    User register(RegisterRequest request);

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 根据ID获取用户
     */
    User getUserById(Long userId);

    /**
     * 根据用户名获取用户
     */
    User getUserByUsername(String username);

    /**
     * 更新用户信息
     */
    void updateUser(User user);

    /**
     * 登出
     */
    void logout();

    /**
     * 更新用户头像
     */
    void updateAvatar(Long userId, String avatarUrl);
}
