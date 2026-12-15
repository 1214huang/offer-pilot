package com.example.assistant.dto;

import java.time.LocalDateTime;

/** 简历诊断历史列表中的一条记录 */
public record ResumeHistoryItem(
        Long id,
        String targetTitle,
        int score,
        /** 与上一次诊断相比的分数变化；首次诊断传 0 */
        int scoreDelta,
        int matchedCount,
        int missingCount,
        LocalDateTime createdAt
) {
}
