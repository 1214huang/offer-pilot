package com.example.assistant.dto;

import java.util.List;

public record JdMatchResponse(
        Long recordId,
        int score,
        List<String> jdSkills,
        List<String> hit,
        List<String> missing
) {
}
