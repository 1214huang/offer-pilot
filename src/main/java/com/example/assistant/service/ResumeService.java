package com.example.assistant.service;

import com.example.assistant.dto.ResumeHistoryItem;
import com.example.assistant.dto.ResumeOptimizeRequest;
import com.example.assistant.dto.ResumeOptimizeResponse;

import java.util.List;

/** 简历诊断与优化建议 */
public interface ResumeService {

    /** 诊断简历，并自动保存一条历史记录 */
    ResumeOptimizeResponse optimize(Long userId, ResumeOptimizeRequest request);

    /** 查询当前用户的诊断历史，带与上一次的分数变化 */
    List<ResumeHistoryItem> history(Long userId);

    /** 查看某次诊断的完整结果 */
    ResumeOptimizeResponse detail(Long userId, Long id);

    /** 删除某次诊断记录 */
    void delete(Long userId, Long id);
}
