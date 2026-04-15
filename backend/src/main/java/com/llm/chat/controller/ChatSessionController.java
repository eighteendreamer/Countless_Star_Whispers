package com.llm.chat.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.llm.chat.dto.ApiResponse;
import com.llm.chat.entity.ChatSession;
import com.llm.chat.exception.BusinessException;
import com.llm.chat.service.IChatSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会话控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Tag(name = "会话管理", description = "创建、查询、更新会话")
@cn.dev33.satoken.annotation.SaCheckLogin  // 所有方法需要登录
public class ChatSessionController {

    private final IChatSessionService sessionService;

    /**
     * 创建会话
     */
    @PostMapping
    @Operation(summary = "创建会话")
    public ApiResponse<ChatSession> createSession(
            @RequestParam Long roleId,
            @RequestParam(required = false) String title) {
        Long userId = StpUtil.getLoginIdAsLong();
        String sessionTitle = title != null ? title : "新会话";
        ChatSession session = sessionService.createSession(userId, roleId, sessionTitle);
        return ApiResponse.success(session, "会话创建成功");
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/{sessionId}")
    @Operation(summary = "获取会话详情")
    public ApiResponse<ChatSession> getSession(@PathVariable Long sessionId) {
        ChatSession session = sessionService.getSessionById(sessionId);
        if (session == null) {
            throw BusinessException.notFound("会话不存在");
        }
        return ApiResponse.success(session);
    }

    /**
     * 获取当前用户的所有活跃会话
     */
    @GetMapping
    @Operation(summary = "获取我的会话列表")
    public ApiResponse<List<ChatSession>> getMySessions() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<ChatSession> sessions = sessionService.getActiveSessionsByUserId(userId);
        return ApiResponse.success(sessions);
    }

    /**
     * 更新会话
     */
    @PutMapping("/{sessionId}")
    @Operation(summary = "更新会话")
    public ApiResponse<Void> updateSession(
            @PathVariable Long sessionId,
            @RequestBody ChatSession session) {
        ChatSession existSession = sessionService.getSessionById(sessionId);
        if (existSession == null) {
            throw BusinessException.notFound("会话不存在");
        }

        Long userId = StpUtil.getLoginIdAsLong();
        if (!existSession.getUserId().equals(userId)) {
            throw BusinessException.forbidden("无权限修改此会话");
        }

        session.setId(sessionId);
        sessionService.updateSession(session);
        return ApiResponse.success(null, "会话更新成功");
    }

    /**
     * 存档会话
     */
    @PostMapping("/{sessionId}/archive")
    @Operation(summary = "存档会话")
    public ApiResponse<Void> archiveSession(@PathVariable Long sessionId) {
        ChatSession session = sessionService.getSessionById(sessionId);
        if (session == null) {
            throw BusinessException.notFound("会话不存在");
        }

        Long userId = StpUtil.getLoginIdAsLong();
        if (!session.getUserId().equals(userId)) {
            throw BusinessException.forbidden("无权限操作此会话");
        }

        sessionService.archiveSession(sessionId);
        return ApiResponse.success(null, "会话已存档");
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/{sessionId}")
    @Operation(summary = "删除会话")
    public ApiResponse<Void> deleteSession(@PathVariable Long sessionId) {
        ChatSession session = sessionService.getSessionById(sessionId);
        if (session == null) {
            throw BusinessException.notFound("会话不存在");
        }

        Long userId = StpUtil.getLoginIdAsLong();
        if (!session.getUserId().equals(userId)) {
            throw BusinessException.forbidden("无权限删除此会话");
        }

        sessionService.deleteSession(sessionId);
        return ApiResponse.success(null, "会话已删除");
    }

    /**
     * 获取角色的最新会话
     */
    @GetMapping("/role/{roleId}/latest")
    @Operation(summary = "获取角色的最新会话")
    public ApiResponse<ChatSession> getLatestSessionByRole(@PathVariable Long roleId) {
        Long userId = StpUtil.getLoginIdAsLong();
        ChatSession session = sessionService.getLatestSessionByUserAndRole(userId, roleId);
        return ApiResponse.success(session);
    }
}
