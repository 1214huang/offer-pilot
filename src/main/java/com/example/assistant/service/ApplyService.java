package com.example.assistant.service;

import com.example.assistant.dto.ApplyItem;
import com.example.assistant.dto.ApplyRequest;
import com.example.assistant.dto.ApplyStats;

import java.util.List;

public interface ApplyService {

    ApplyItem create(Long userId, ApplyRequest request);

    List<ApplyItem> list(Long userId, Integer status);

    ApplyItem update(Long userId, Long id, ApplyRequest request);

    void delete(Long userId, Long id);

    ApplyStats stats(Long userId);
}
