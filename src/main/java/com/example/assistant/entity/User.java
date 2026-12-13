package com.example.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表 app_user 的实体。
 * 一条记录就是一个账号，skills 用逗号分隔保存技能。
 */
@Data
@TableName("app_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录用户名，唯一 */
    private String username;

    /** BCrypt 加密后的密码，绝对不要存明文 */
    private String passwordHash;

    /** 逗号分隔，例如：Java,Spring Boot,MySQL */
    private String skills;

    private LocalDateTime createdAt;
}
