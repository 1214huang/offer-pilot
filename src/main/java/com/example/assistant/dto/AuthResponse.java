package com.example.assistant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/** 登录/注册成功后返回给前端的数据：token + 用户基本信息 */
@Data
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private Long userId;
    private String username;
    private List<String> skills;
}
