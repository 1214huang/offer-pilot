package com.example.assistant.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/** 更新当前用户技能的请求体 */
@Data
public class UpdateSkillsRequest {

    @NotNull(message = "技能列表不能为空")
    private List<String> skills;
}
