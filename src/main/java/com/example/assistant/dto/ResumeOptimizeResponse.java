package com.example.assistant.dto;

import java.util.List;

/** 简历诊断结果：分数、关键词、检查项、建议和总结草稿 */
public record ResumeOptimizeResponse(
        int score,
        int charCount,
        List<String> resumeSkills,
        List<String> jobSkills,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<String> coreSkills,
        List<String> bonusSkills,
        List<ResumeCheck> checks,
        List<String> suggestions,
        String optimizedSummary
) {
}
