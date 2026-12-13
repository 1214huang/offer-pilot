package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.ApplyStats;
import com.example.assistant.service.ApplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据看板接口。
 * 目前只提供投递统计，前端 Dashboard 页面调用它画图。
 */
@RestController
@RequestMapping("/api/stat")
@RequiredArgsConstructor
public class StatController {

    private final ApplyService applyService;

    /** 返回总投递、各状态数量、推进率 */
    @GetMapping("/summary")
    public Result<ApplyStats> summary(@RequestAttribute("userId") Long userId) {
        return Result.ok(applyService.stats(userId));
    }
}
