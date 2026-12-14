package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.ApplyItem;
import com.example.assistant.dto.ApplyRequest;
import com.example.assistant.service.ApplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 投递记录接口入口。
 * 增删改查都从 token 里取 userId，不信任前端传用户 id。
 */
@RestController
@RequestMapping("/api/apply")
@RequiredArgsConstructor
public class ApplyController {

    private final ApplyService applyService;

    /** 新增投递 */
    @PostMapping
    public Result<ApplyItem> create(@RequestAttribute("userId") Long userId,
                                    @Valid @RequestBody ApplyRequest request) {
        return Result.ok(applyService.create(userId, request));
    }

    /** 查询列表，status 可选，keyword 可搜公司/岗位/备注 */
    @GetMapping("/list")
    public Result<List<ApplyItem>> list(@RequestAttribute("userId") Long userId,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(required = false) String keyword) {
        return Result.ok(applyService.list(userId, status, keyword));
    }

    /** 修改投递 */
    @PutMapping("/{id}")
    public Result<ApplyItem> update(@RequestAttribute("userId") Long userId,
                                    @PathVariable Long id,
                                    @Valid @RequestBody ApplyRequest request) {
        return Result.ok(applyService.update(userId, id, request));
    }

    /** 删除投递 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        applyService.delete(userId, id);
        return Result.ok();
    }
}
