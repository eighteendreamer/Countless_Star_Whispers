package com.llm.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.llm.chat.entity.ChatRoleHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色操作历史Mapper
 */
@Mapper
public interface ChatRoleHistoryMapper extends BaseMapper<ChatRoleHistory> {

    /**
     * 根据用户ID查询操作历史
     */
    @Select("SELECT * FROM chat_role_history WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<ChatRoleHistory> findByUserId(Long userId);

    /**
     * 根据角色ID查询操作历史
     */
    @Select("SELECT * FROM chat_role_history WHERE role_id = #{roleId} ORDER BY created_at DESC")
    List<ChatRoleHistory> findByRoleId(Long roleId);
}
