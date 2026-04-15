package com.llm.chat.service;

import com.llm.chat.entity.ChatRole;
import com.llm.chat.mapper.ChatRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatRoleServiceImpl implements IChatRoleService {

    private final ChatRoleMapper roleMapper;
    private final com.llm.chat.mapper.ChatMessageMapper messageMapper;
    private final com.llm.chat.mapper.ChatSessionMapper sessionMapper;

    @Override
    public List<ChatRole> getAllPublicRoles() {
        return roleMapper.findAllPublicRoles();
    }

    @Override
    public ChatRole getRoleById(Long roleId) {
        return roleMapper.selectById(roleId);
    }

    @Override
    @Transactional
    public ChatRole createRole(ChatRole role) {
        role.setStatus(1);
        role.setCreatedAt(LocalDateTime.now());
        role.setUpdatedAt(LocalDateTime.now());
        roleMapper.insert(role);
        log.info("角色创建成功: {}", role.getName());
        return role;
    }

    @Override
    @Transactional
    public void updateRole(ChatRole role) {
        role.setUpdatedAt(LocalDateTime.now());
        roleMapper.updateById(role);
        log.info("角色更新成功: {}", role.getName());
    }

    @Override
    @Transactional
    public void deleteRole(Long roleId) {
        roleMapper.deleteById(roleId);
        log.info("角色删除成功: {}", roleId);
    }

    @Override
    public List<ChatRole> getRolesByUserId(Long userId) {
        return roleMapper.findByUserId(userId);
    }

    @Override
    public List<com.llm.chat.dto.RoleWithTimeDTO> getAllPublicRolesWithTime(Long userId) {
        List<ChatRole> roles = roleMapper.findAllPublicRoles();
        
        return roles.stream().map(role -> {
            // 查找用户与该角色的会话
            com.llm.chat.entity.ChatSession session = sessionMapper.findLatestByUserIdAndRoleId(userId, role.getId());
            
            LocalDateTime displayTime;
            boolean hasSession = false;
            String lastMessage = null;
            
            if (session != null) {
                // 有会话，查找最新消息时间和内容
                com.llm.chat.entity.ChatMessage latestMessage = messageMapper.findLatestBySessionId(session.getId());
                if (latestMessage != null) {
                    displayTime = latestMessage.getCreatedAt();
                    hasSession = true;
                    
                    // 获取消息内容并截取前8个字
                    String content = latestMessage.getContent();
                    if (content != null && content.length() > 8) {
                        lastMessage = content.substring(0, 8) + "...";
                    } else {
                        lastMessage = content;
                    }
                } else {
                    // 有会话但没有消息，使用角色创建时间
                    displayTime = role.getCreatedAt();
                }
            } else {
                // 没有会话，使用角色创建时间
                displayTime = role.getCreatedAt();
            }
            
            return com.llm.chat.dto.RoleWithTimeDTO.builder()
                    .id(role.getId())
                    .name(role.getName())
                    .alias(role.getAlias())
                    .avatarUrl(role.getAvatarUrl())
                    .personality(role.getPersonality())
                    .toneStyle(role.getToneStyle())
                    .displayTime(displayTime)
                    .hasSession(hasSession)
                    .lastMessage(lastMessage)
                    .build();
        }).sorted((a, b) -> b.getDisplayTime().compareTo(a.getDisplayTime()))
          .collect(java.util.stream.Collectors.toList());
    }
}
