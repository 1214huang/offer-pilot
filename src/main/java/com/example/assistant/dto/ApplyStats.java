package com.example.assistant.dto;

import java.util.List;

/** 投递看板统计：各状态数量、推进率、本周节奏和近 8 周趋势 */
public record ApplyStats(
        long total,
        long submitted,
        long written,
        long interview,
        long offer,
        long rejected,
        int progressRate,
        long thisWeek,
        int weeklyGoal,
        List<TrendPoint> trend
) {
}
