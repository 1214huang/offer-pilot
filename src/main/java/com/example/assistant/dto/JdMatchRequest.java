package com.example.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** JD 匹配接口的请求体：岗位标题 + 原始 JD 文本 */
@Data
public class JdMatchRequest {

    @NotBlank(message = "岗位标题不能为空")
    @Size(max = 128, message = "岗位标题不能超过 128 字")
    private String title;

    @NotBlank(message = "JD 内容不能为空")
    @Size(max = 20000, message = "JD 内容不能超过 20000 字")
    private String rawText;
}
