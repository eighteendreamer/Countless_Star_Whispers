package com.llm.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.llm.chat.entity.ChatRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色Mapper
 */
@Mapper
public interface ChatRoleMapper extends BaseMapper<ChatRole> {

    /**
     * 查询所有公开角色
     */
    @Select("SELECT * FROM chat_role WHERE visibility = 'public' AND status = 1 ORDER BY created_at DESC")
    List<ChatRole> findAllPublicRoles();

    /**
     * 根据用户ID查询其创建的角色
     */
    @Select("SELECT * FROM chat_role WHERE owner_user_id = #{userId} ORDER BY created_at DESC")
    List<ChatRole> findByUserId(Long userId);
}
