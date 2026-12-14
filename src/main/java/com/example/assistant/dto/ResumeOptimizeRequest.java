package com.example.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 简历优化请求：简历正文 + 可选的目标岗位描述 */
@Data
public class ResumeOptimizeRequest {

    @NotBlank(message = "简历内容不能为空")
    @Size(max = 20000, message = "简历内容不能超过 20000 字")
    private String resumeText;

    @Size(max = 128, message = "目标岗位不能超过 128 字")
    private String targetTitle;

    @Size(max = 20000, message = "岗位描述不能超过 20000 字")
    private String jobDescription;

    @Size(max = 20000, message = "招聘要求不能超过 20000 字")
    private String jobRequirements;
}
