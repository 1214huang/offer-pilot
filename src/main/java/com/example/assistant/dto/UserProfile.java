package com.example.assistant.dto;

import java.util.List;

public record UserProfile(Long id, String username, List<String> skills) {
}
