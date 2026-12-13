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

@RestController
@RequestMapping("/api/apply")
@RequiredArgsConstructor
public class ApplyController {

    private final ApplyService applyService;

    @PostMapping
    public Result<ApplyItem> create(@RequestAttribute("userId") Long userId,
                                    @Valid @RequestBody ApplyRequest request) {
        return Result.ok(applyService.create(userId, request));
    }

    @GetMapping("/list")
    public Result<List<ApplyItem>> list(@RequestAttribute("userId") Long userId,
                                        @RequestParam(required = false) Integer status) {
        return Result.ok(applyService.list(userId, status));
    }

    @PutMapping("/{id}")
    public Result<ApplyItem> update(@RequestAttribute("userId") Long userId,
                                    @PathVariable Long id,
                                    @Valid @RequestBody ApplyRequest request) {
        return Result.ok(applyService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        applyService.delete(userId, id);
        return Result.ok();
    }
}
