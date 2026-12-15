package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.ResumeHistoryItem;
import com.example.assistant.dto.ResumeOptimizeRequest;
import com.example.assistant.dto.ResumeOptimizeResponse;
import com.example.assistant.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 简历诊断接口入口 */
@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    /** 诊断简历，并自动保存一条历史 */
    @PostMapping("/optimize")
    public Result<ResumeOptimizeResponse> optimize(@RequestAttribute("userId") Long userId,
                                                   @Valid @RequestBody ResumeOptimizeRequest request) {
        return Result.ok(resumeService.optimize(userId, request));
    }

    /** 查询当前用户的诊断历史 */
    @GetMapping("/history")
    public Result<List<ResumeHistoryItem>> history(@RequestAttribute("userId") Long userId) {
        return Result.ok(resumeService.history(userId));
    }

    /** 回看某次诊断的完整结果 */
    @GetMapping("/history/{id}")
    public Result<ResumeOptimizeResponse> detail(@RequestAttribute("userId") Long userId,
                                                 @PathVariable Long id) {
        return Result.ok(resumeService.detail(userId, id));
    }

    /** 删除某次诊断记录 */
    @DeleteMapping("/history/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        resumeService.delete(userId, id);
        return Result.ok();
    }
}
