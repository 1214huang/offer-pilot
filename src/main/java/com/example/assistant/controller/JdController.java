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

/**
 * JD 匹配接口入口。
 * 两个接口都需要登录，token 由 AuthInterceptor 统一校验。
 */
@RestController
@RequestMapping("/api/jd")
@RequiredArgsConstructor
public class JdController {

    private final JdService jdService;

    /** 粘贴 JD 做匹配，返回分数、命中技能、缺失技能 */
    @PostMapping("/match")
    public Result<JdMatchResponse> match(@RequestAttribute("userId") Long userId,
                                         @Valid @RequestBody JdMatchRequest request) {
        return Result.ok(jdService.match(userId, request));
    }

    /** 查询当前用户的匹配历史 */
    @GetMapping("/history")
    public Result<List<JdHistoryItem>> history(@RequestAttribute("userId") Long userId) {
        return Result.ok(jdService.history(userId));
    }
}
