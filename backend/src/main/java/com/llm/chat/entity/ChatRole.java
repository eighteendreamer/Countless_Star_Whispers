package com.llm.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 角色设定实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("chat_role")
public class ChatRole implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 角色创建者，NULL 表示系统角色
     */
    private Long ownerUserId;

    /**
     * 角色姓名
     */
    private String name;

    /**
     * 角色别名
     */
    private String alias;

    /**
     * 性别
     */
    private String gender;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 生日
     */
    private String birthday;

    /**
     * 身高(cm)
     */
    private Integer heightCm;

    /**
     * 角色头像URL
     */
    private String avatarUrl;

    /**
     * 外貌描述
     */
    private String appearance;

    /**
     * 性格特点
     */
    private String personality;

    /**
     * 角色所属世界观与地点
     */
    private String worldview;

    /**
     * 角色背景故事
     */
    private String backgroundStory;

    /**
     * 代表色
     */
    private String representColor;

    /**
     * 象征动物
     */
    private String representAnimal;

    /**
     * 职业
     */
    private String occupation;

    /**
     * 技能与能力
     */
    private String skills;

    /**
     * 饮食偏好与禁忌
     */
    private String preferences;

    /**
     * 声线来源
     */
    private String voiceActor;

    /**
     * AI回复语气风格
     */
    private String toneStyle;

    /**
     * 初始好感度
     */
    private Integer affinityInitial;

    /**
     * 友好阶段阈值
     */
    private Integer affinityFriendly;

    /**
     * 心动阶段阈值
     */
    private Integer affinityRomantic;

    /**
     * 热恋阈值
     */
    private Integer affinityLove;

    /**
     * 满羁绊值
     */
    private Integer affinityMax;

    /**
     * 注入LLM的系统Prompt
     */
    private String systemPrompt;

    /**
     * 角色可见性：private/public
     */
    private String visibility;

    /**
     * 角色状态：1=启用，0=禁用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
