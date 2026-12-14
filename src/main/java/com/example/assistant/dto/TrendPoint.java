package com.example.assistant.dto;

/** 近几周投递趋势的一个点：周起始日期标签 + 当周投递数 */
public record TrendPoint(
        String label,
        long count
) {
}
