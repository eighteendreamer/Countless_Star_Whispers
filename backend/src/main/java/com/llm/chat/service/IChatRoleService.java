package com.llm.chat.service;

import com.llm.chat.entity.ChatRole;
import java.util.List;

/**
 * 角色服务接口
 */
public interface IChatRoleService {

    /**
     * 获取所有公开角色
     */
    List<ChatRole> getAllPublicRoles();

    /**
     * 根据ID获取角色
     */
    ChatRole getRoleById(Long roleId);

    /**
     * 创建角色
     */
    ChatRole createRole(ChatRole role);

    /**
     * 更新角色
     */
    void updateRole(ChatRole role);

    /**
     * 删除角色
     */
    void deleteRole(Long roleId);

    /**
     * 根据用户ID查询其创建的角色
     */
    List<ChatRole> getRolesByUserId(Long userId);

    /**
     * 获取所有公开角色（带时间信息）
     */
    List<com.llm.chat.dto.RoleWithTimeDTO> getAllPublicRolesWithTime(Long userId);
}
