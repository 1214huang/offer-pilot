package com.example.assistant.service;

import com.example.assistant.dto.AuthResponse;
import com.example.assistant.dto.LoginRequest;
import com.example.assistant.dto.RegisterRequest;
import com.example.assistant.dto.UpdateSkillsRequest;
import com.example.assistant.dto.UserProfile;

/**
 * 用户业务接口：注册、登录、查询当前用户信息。
 */
public interface UserService {

    /** 注册：校验用户名是否重复，加密密码，生成 token */
    AuthResponse register(RegisterRequest request);

    /** 登录：校验密码，生成 token */
    AuthResponse login(LoginRequest request);

    /** 根据 userId 查询用户资料 */
    UserProfile getProfile(Long userId);

    /** 更新当前用户技能，返回更新后的资料 */
    UserProfile updateSkills(Long userId, UpdateSkillsRequest request);
}
