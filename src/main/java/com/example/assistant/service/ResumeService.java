package com.example.assistant.service;

import com.example.assistant.dto.ResumeOptimizeRequest;
import com.example.assistant.dto.ResumeOptimizeResponse;

/** 简历诊断与优化建议 */
public interface ResumeService {

    ResumeOptimizeResponse optimize(ResumeOptimizeRequest request);
}
