package com.example.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.assistant.dto.AuthResponse;
import com.example.assistant.dto.LoginRequest;
import com.example.assistant.dto.RegisterRequest;
import com.example.assistant.dto.UpdateSkillsRequest;
import com.example.assistant.dto.UserProfile;
import com.example.assistant.entity.User;
import com.example.assistant.mapper.UserMapper;
import com.example.assistant.security.JwtUtil;
import com.example.assistant.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户业务实现。
 * 负责注册、登录、查询资料，以及密码加密和 JWT 签发。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** 注册：先查重，再加密密码，最后写入数据库并返回 token */
    @Override
    public AuthResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        // 用户名必须唯一
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (count != null && count > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        // 只存 BCrypt 哈希，不存明文密码
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setSkills(joinSkills(request.getSkills()));
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);

        return buildAuthResponse(user);
    }

    /** 登录：按用户名查用户，再用 BCrypt 比对密码 */
    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername().trim())
        );
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return buildAuthResponse(user);
    }

    /** 根据 token 里的 userId 查当前用户资料 */
    @Override
    public UserProfile getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return new UserProfile(user.getId(), user.getUsername(), splitSkills(user.getSkills()));
    }

    /** 更新技能：只改技能列，不动用户名和密码 */
    @Override
    public UserProfile updateSkills(Long userId, UpdateSkillsRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setSkills(joinSkills(request.getSkills()));
        userMapper.updateById(user);
        return new UserProfile(user.getId(), user.getUsername(), splitSkills(user.getSkills()));
    }

    /** 生成 token，并组装返回给前端的数据 */
    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtil.generate(user.getId(), user.getUsername());
        return new AuthResponse(token, user.getId(), user.getUsername(), splitSkills(user.getSkills()));
    }

    /** 把 List<String> 技能转成逗号分隔字符串，方便存一列 */
    private String joinSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return "";
        }
        return skills.stream()
                .map(String::trim)
                .filter(skill -> !skill.isEmpty())
                .distinct()
                .collect(Collectors.joining(","));
    }

    /** 把数据库里的逗号分隔技能还原成 List */
    private List<String> splitSkills(String skills) {
        if (skills == null || skills.isBlank()) {
            return List.of();
        }
        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .filter(skill -> !skill.isEmpty())
                .toList();
    }
}
