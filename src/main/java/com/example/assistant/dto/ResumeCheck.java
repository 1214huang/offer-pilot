package com.example.assistant.dto;

/** 一条简历检查项：是否通过 + 给用户看的具体说明 */
public record ResumeCheck(
        String label,
        boolean passed,
        String detail
) {
}
