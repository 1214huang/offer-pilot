package com.example.assistant.dto;

import java.util.List;

/** 当前用户信息，用于 GET /api/auth/me */
public record UserProfile(Long id, String username, List<String> skills) {
}
