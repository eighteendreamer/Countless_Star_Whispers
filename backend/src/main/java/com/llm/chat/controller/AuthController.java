package com.llm.chat.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.llm.chat.dto.ApiResponse;
import com.llm.chat.dto.LoginRequest;
import com.llm.chat.dto.LoginResponse;
import com.llm.chat.dto.RegisterRequest;
import com.llm.chat.entity.User;
import com.llm.chat.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "用户认证", description = "注册、登录、登出等")
public class AuthController {

    private final IUserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "创建新用户账号")
    public ApiResponse<User> register(@RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return ApiResponse.success(user, "注册成功");
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "使用用户名和密码登录")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ApiResponse.success(response, "登录成功");
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public ApiResponse<Void> logout() {
        userService.logout();
        return ApiResponse.success(null, "登出成功");
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前用户", description = "获取当前登录用户信息")
    @cn.dev33.satoken.annotation.SaCheckLogin
    public ApiResponse<User> getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.getUserById(userId);
        return ApiResponse.success(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/me")
    @Operation(summary = "更新用户信息")
    @cn.dev33.satoken.annotation.SaCheckLogin
    public ApiResponse<Void> updateCurrentUser(@RequestBody User user) {
        Long userId = StpUtil.getLoginIdAsLong();
        user.setId(userId);
        userService.updateUser(user);
        return ApiResponse.success(null, "更新成功");
    }

    /**
     * 更新用户头像
     */
    @PostMapping("/avatar")
    @Operation(summary = "更新用户头像")
    @cn.dev33.satoken.annotation.SaCheckLogin
    public ApiResponse<Void> updateAvatar(@RequestParam String avatarUrl) {
        Long userId = StpUtil.getLoginIdAsLong();
        userService.updateAvatar(userId, avatarUrl);
        return ApiResponse.success(null, "头像更新成功");
    }
}
