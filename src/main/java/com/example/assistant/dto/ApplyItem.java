package com.example.assistant.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 投递列表中的一条记录；statusText 是状态的中文说明 */
public record ApplyItem(
        Long id,
        Long jdId,
        String company,
        String position,
        Integer status,
        String statusText,
        LocalDate appliedAt,
        String note,
        LocalDateTime createdAt
) {
}
