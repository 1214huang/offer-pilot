package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.ResumeOptimizeRequest;
import com.example.assistant.dto.ResumeOptimizeResponse;
import com.example.assistant.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 简历诊断接口入口 */
@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/optimize")
    public Result<ResumeOptimizeResponse> optimize(@Valid @RequestBody ResumeOptimizeRequest request) {
        return Result.ok(resumeService.optimize(request));
    }
}
