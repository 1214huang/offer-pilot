package com.example.assistant.dto;

import java.util.List;

/** JD 匹配结果：分数、JD 要求技能、已掌握、待补齐 */
public record JdMatchResponse(
        Long recordId,
        int score,
        List<String> jdSkills,
        List<String> hit,
        List<String> missing
) {
}
