package com.example.assistant.dto;

public record ApplyStats(
        long total,
        long submitted,
        long written,
        long interview,
        long offer,
        long rejected,
        int progressRate
) {
}
