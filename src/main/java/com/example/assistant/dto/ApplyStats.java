package com.example.assistant.dto;

/** 投递看板统计结果：各状态数量和推进率 */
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
