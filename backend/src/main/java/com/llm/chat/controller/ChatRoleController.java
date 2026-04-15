package com.llm.chat.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.llm.chat.dto.ApiResponse;
import com.llm.chat.entity.ChatRole;
import com.llm.chat.exception.BusinessException;
import com.llm.chat.service.IChatRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "角色的创建、查询、更新等")
@cn.dev33.satoken.annotation.SaCheckLogin  // 默认所有方法需要登录
public class ChatRoleController {

    private final IChatRoleService roleService;
    private final com.llm.chat.service.IChatSessionService sessionService;

    /**
     * 获取所有公开角色
     */
    @GetMapping("/public")
    @Operation(summary = "获取所有公开角色")
    @cn.dev33.satoken.annotation.SaIgnore  // 公开接口，不需要登录
    public ApiResponse<List<ChatRole>> getPublicRoles() {
        List<ChatRole> roles = roleService.getAllPublicRoles();
        return ApiResponse.success(roles);
    }

    /**
     * 获取所有公开角色（带时间信息）
     */
    @GetMapping("/public/with-time")
    @Operation(summary = "获取所有公开角色（带时间信息）")
    public ApiResponse<List<com.llm.chat.dto.RoleWithTimeDTO>> getPublicRolesWithTime() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<com.llm.chat.dto.RoleWithTimeDTO> roles = roleService.getAllPublicRolesWithTime(userId);
        return ApiResponse.success(roles);
    }

    /**
     * 根据ID获取角色
     */
    @GetMapping("/{roleId}")
    @Operation(summary = "获取角色详情")
    public ApiResponse<ChatRole> getRoleById(@PathVariable Long roleId) {
        ChatRole role = roleService.getRoleById(roleId);
        if (role == null) {
            throw BusinessException.notFound("角色不存在");
        }
        return ApiResponse.success(role);
    }

    /**
     * 获取当前用户的角色
     */
    @GetMapping("/user/my-roles")
    @Operation(summary = "获取我的角色")
    public ApiResponse<List<ChatRole>> getMyRoles() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<ChatRole> roles = roleService.getRolesByUserId(userId);
        return ApiResponse.success(roles);
    }

    /**
     * 创建角色
     */
    @PostMapping
    @Operation(summary = "创建角色")
    public ApiResponse<ChatRole> createRole(@RequestBody ChatRole role) {
        Long userId = StpUtil.getLoginIdAsLong();
        role.setOwnerUserId(userId);
        ChatRole createdRole = roleService.createRole(role);
        
        // 自动为当前用户创建一个会话
        try {
            sessionService.createSession(userId, createdRole.getId(), "与" + createdRole.getName() + "的对话");
            log.info("为新角色自动创建会话: roleId={}, userId={}", createdRole.getId(), userId);
        } catch (Exception e) {
            log.error("自动创建会话失败", e);
            // 不影响角色创建，继续返回成功
        }
        
        return ApiResponse.success(createdRole, "角色创建成功");
    }

    /**
     * 更新角色
     */
    @PutMapping("/{roleId}")
    @Operation(summary = "更新角色")
    public ApiResponse<Void> updateRole(@PathVariable Long roleId, @RequestBody ChatRole role) {
        ChatRole existRole = roleService.getRoleById(roleId);
        if (existRole == null) {
            throw BusinessException.notFound("角色不存在");
        }

        Long userId = StpUtil.getLoginIdAsLong();
        // 检查权限：只能编辑自己的角色
        // 如果角色的ownerUserId为null（公共角色），或者不等于当前用户，则无权限
        if (existRole.getOwnerUserId() != null && !existRole.getOwnerUserId().equals(userId)) {
            throw BusinessException.forbidden("无权限编辑此角色");
        }

        role.setId(roleId);
        // 保持原有的ownerUserId
        role.setOwnerUserId(existRole.getOwnerUserId());
        roleService.updateRole(role);
        return ApiResponse.success(null, "角色更新成功");
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{roleId}")
    @Operation(summary = "删除角色")
    public ApiResponse<Void> deleteRole(@PathVariable Long roleId) {
        ChatRole role = roleService.getRoleById(roleId);
        if (role == null) {
            throw BusinessException.notFound("角色不存在");
        }

        Long userId = StpUtil.getLoginIdAsLong();
        // 只能删除自己的角色
        if (!role.getOwnerUserId().equals(userId)) {
            throw BusinessException.forbidden("无权限删除此角色");
        }

        roleService.deleteRole(roleId);
        return ApiResponse.success(null, "角色删除成功");
    }
}
