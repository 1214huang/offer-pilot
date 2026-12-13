package com.example.assistant.service;

import com.example.assistant.dto.JdHistoryItem;
import com.example.assistant.dto.JdMatchRequest;
import com.example.assistant.dto.JdMatchResponse;

import java.util.List;

/**
 * JD 匹配业务接口：做匹配 + 查历史。
 */
public interface JdService {

    /** 解析 JD、和用户技能对比、保存记录、返回匹配结果 */
    JdMatchResponse match(Long userId, JdMatchRequest request);

    /** 查询当前用户的匹配历史 */
    List<JdHistoryItem> history(Long userId);
}
