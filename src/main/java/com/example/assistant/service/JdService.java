package com.example.assistant.service;

import com.example.assistant.dto.JdHistoryItem;
import com.example.assistant.dto.JdMatchRequest;
import com.example.assistant.dto.JdMatchResponse;

import java.util.List;

public interface JdService {

    JdMatchResponse match(Long userId, JdMatchRequest request);

    List<JdHistoryItem> history(Long userId);
}
