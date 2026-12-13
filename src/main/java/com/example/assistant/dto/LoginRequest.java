package com.example.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 登录接口的请求体：用户名 + 密码 */
@Data
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
