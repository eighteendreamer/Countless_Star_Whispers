package com.llm.chat.service;

import cn.dev33.satoken.stp.StpUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.llm.chat.dto.LoginRequest;
import com.llm.chat.dto.RegisterRequest;
import com.llm.chat.dto.LoginResponse;
import com.llm.chat.entity.User;
import com.llm.chat.entity.UserAvatarHistory;
import com.llm.chat.exception.BusinessException;
import com.llm.chat.mapper.UserMapper;
import com.llm.chat.mapper.UserAvatarHistoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final UserMapper userMapper;
    private final UserAvatarHistoryMapper avatarHistoryMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User register(RegisterRequest request) {
        // 检查用户名是否存在
        User existUser = userMapper.findByUsername(request.getUsername());
        if (existUser != null) {
            throw BusinessException.badRequest("用户名已存在");
        }

        // 检查邮箱是否存在
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            User existEmail = userMapper.findByEmail(request.getEmail());
            if (existEmail != null) {
                throw BusinessException.badRequest("邮箱已存在");
            }
        }

        // 创建新用户
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .displayName(request.getDisplayName() != null ? request.getDisplayName() : request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .status(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        userMapper.insert(user);
        log.info("用户注册成功: {}", request.getUsername());
        return user;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw BusinessException.badRequest("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            throw BusinessException.badRequest("账号已禁用");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw BusinessException.badRequest("用户名或密码错误");
        }

        // 更新最后登录时间
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

        // 生成Sa-Token
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();
        long expiresIn = StpUtil.getTokenTimeout();

        log.info("用户登录成功: {}", request.getUsername());

        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .currentAvatarUrl(user.getCurrentAvatarUrl())
                .bio(user.getBio())
                .birthday(user.getBirthday())
                .gender(user.getGender())
                .country(user.getCountry())
                .province(user.getProvince())
                .region(user.getRegion())
                .token(token)
                .tokenType("") // Sa-Token不需要Bearer前缀，直接发送token即可
                .expiresIn(expiresIn)
                .build();
    }

    @Override
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    @Transactional
    public void updateUser(User user) {
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    public void logout() {
        StpUtil.logout();
        log.info("用户登出成功");
    }

    @Override
    @Transactional
    public void updateAvatar(Long userId, String avatarUrl) {
        // 更新当前头像URL
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        user.setCurrentAvatarUrl(avatarUrl);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        // 将旧头像的is_current设置为0
        UserAvatarHistory oldCurrent = avatarHistoryMapper.findCurrentByUserId(userId);
        if (oldCurrent != null) {
            oldCurrent.setIsCurrent(0);
            avatarHistoryMapper.updateById(oldCurrent);
        }

        // 添加新的头像记录
        UserAvatarHistory history = UserAvatarHistory.builder()
                .userId(userId)
                .avatarUrl(avatarUrl)
                .uploadedAt(LocalDateTime.now())
                .isCurrent(1)
                .build();

        avatarHistoryMapper.insert(history);
    }
}
