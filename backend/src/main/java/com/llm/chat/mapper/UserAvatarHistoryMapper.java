package com.llm.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.llm.chat.entity.UserAvatarHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户头像历史Mapper
 */
@Mapper
public interface UserAvatarHistoryMapper extends BaseMapper<UserAvatarHistory> {

    /**
     * 根据用户ID查询头像历史
     */
    @Select("SELECT * FROM user_avatar_history WHERE user_id = #{userId} ORDER BY uploaded_at DESC")
    List<UserAvatarHistory> findByUserId(Long userId);

    /**
     * 根据用户ID查询当前头像
     */
    @Select("SELECT * FROM user_avatar_history WHERE user_id = #{userId} AND is_current = 1 LIMIT 1")
    UserAvatarHistory findCurrentByUserId(Long userId);
}
