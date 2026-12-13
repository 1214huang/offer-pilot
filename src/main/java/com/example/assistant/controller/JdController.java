package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.JdHistoryItem;
import com.example.assistant.dto.JdMatchRequest;
import com.example.assistant.dto.JdMatchResponse;
import com.example.assistant.service.JdService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jd")
@RequiredArgsConstructor
public class JdController {

    private final JdService jdService;

    @PostMapping("/match")
    public Result<JdMatchResponse> match(@RequestAttribute("userId") Long userId,
                                         @Valid @RequestBody JdMatchRequest request) {
        return Result.ok(jdService.match(userId, request));
    }

    @GetMapping("/history")
    public Result<List<JdHistoryItem>> history(@RequestAttribute("userId") Long userId) {
        return Result.ok(jdService.history(userId));
    }
}
