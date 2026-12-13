package com.example.assistant.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
