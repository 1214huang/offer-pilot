package com.example.assistant.dto;

import java.time.LocalDateTime;
import java.util.List;

public record JdHistoryItem(
        Long id,
        String title,
        int score,
        List<String> hit,
        List<String> missing,
        LocalDateTime createdAt
) {
}
