package com.example.assistant.service;

import com.example.assistant.dto.AuthResponse;
import com.example.assistant.dto.LoginRequest;
import com.example.assistant.dto.RegisterRequest;
import com.example.assistant.dto.UserProfile;

public interface UserService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserProfile getProfile(Long userId);
}
