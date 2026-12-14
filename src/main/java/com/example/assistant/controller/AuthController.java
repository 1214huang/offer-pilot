package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.AuthResponse;
import com.example.assistant.dto.LoginRequest;
import com.example.assistant.dto.RegisterRequest;
import com.example.assistant.dto.UpdateSkillsRequest;
import com.example.assistant.dto.UserProfile;
import com.example.assistant.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录注册接口入口。
 * Controller 只负责收请求、做参数校验、调用 Service，不写业务细节。
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /** 注册：不需要 token */
    @PostMapping("/register")
    public Result<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok(userService.register(request));
    }

    /** 登录：不需要 token，成功后返回 JWT */
    @PostMapping("/login")
    public Result<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(userService.login(request));
    }

    /** 当前用户信息：userId 由 AuthInterceptor 从 token 解析后放进 request */
    @GetMapping("/me")
    public Result<UserProfile> me(@RequestAttribute("userId") Long userId) {
        return Result.ok(userService.getProfile(userId));
    }

    /** 更新当前用户技能，后续 JD 匹配会使用新技能 */
    @PutMapping("/skills")
    public Result<UserProfile> updateSkills(@RequestAttribute("userId") Long userId,
                                            @Valid @RequestBody UpdateSkillsRequest request) {
        return Result.ok(userService.updateSkills(userId, request));
    }
}
