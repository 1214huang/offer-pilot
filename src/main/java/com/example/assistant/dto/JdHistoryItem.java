package com.example.assistant.dto;

import java.time.LocalDateTime;
import java.util.List;

/** JD 匹配历史列表中的一条记录 */
public record JdHistoryItem(
        Long id,
        String title,
        int score,
        List<String> hit,
        List<String> missing,
        LocalDateTime createdAt
) {
}
