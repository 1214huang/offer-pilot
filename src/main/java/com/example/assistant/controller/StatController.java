package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.ApplyStats;
import com.example.assistant.service.ApplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stat")
@RequiredArgsConstructor
public class StatController {

    private final ApplyService applyService;

    @GetMapping("/summary")
    public Result<ApplyStats> summary(@RequestAttribute("userId") Long userId) {
        return Result.ok(applyService.stats(userId));
    }
}
