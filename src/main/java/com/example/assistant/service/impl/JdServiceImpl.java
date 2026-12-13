package com.example.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.assistant.dto.JdHistoryItem;
import com.example.assistant.dto.JdMatchRequest;
import com.example.assistant.dto.JdMatchResponse;
import com.example.assistant.entity.JdRecord;
import com.example.assistant.entity.User;
import com.example.assistant.mapper.JdRecordMapper;
import com.example.assistant.mapper.UserMapper;
import com.example.assistant.service.JdService;
import com.example.assistant.service.SkillMatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * JD 匹配业务实现。
 * 流程：取出用户技能 → 解析 JD 技能 → 求交集/差集 → 算分 → 保存记录。
 */
@Service
@RequiredArgsConstructor
public class JdServiceImpl implements JdService {

    private final SkillMatcher skillMatcher;
    private final JdRecordMapper jdRecordMapper;
    private final UserMapper userMapper;

    @Override
    public JdMatchResponse match(Long userId, JdMatchRequest request) {
        // 1. 找到当前用户，拿到他的技能库
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 2. 从 JD 文本里识别技能
        Set<String> jdSkills = skillMatcher.match(request.getRawText());
        Set<String> userSkills = new HashSet<>(splitSkills(user.getSkills()));

        // 3. 求交集（已掌握）和差集（待补齐）
        List<String> hit = jdSkills.stream()
                .filter(userSkills::contains)
                .toList();
        List<String> missing = jdSkills.stream()
                .filter(skill -> !userSkills.contains(skill))
                .toList();

        // 4. 匹配分 = 已掌握 / JD 要求技能数
        int score = jdSkills.isEmpty()
                ? 0
                : (int) Math.round(hit.size() * 100.0 / jdSkills.size());

        // 5. 保存这次匹配，方便历史记录和以后复盘
        JdRecord record = new JdRecord();
        record.setUserId(userId);
        record.setTitle(request.getTitle().trim());
        record.setRawText(request.getRawText());
        record.setHitSkills(joinSkills(hit));
        record.setMissingSkills(joinSkills(missing));
        record.setScore(score);
        record.setCreatedAt(LocalDateTime.now());
        jdRecordMapper.insert(record);

        return new JdMatchResponse(
                record.getId(),
                score,
                new ArrayList<>(jdSkills),
                hit,
                missing
        );
    }

    /** 查询当前用户的历史匹配记录，按时间倒序 */
    @Override
    public List<JdHistoryItem> history(Long userId) {
        List<JdRecord> records = jdRecordMapper.selectList(
                new LambdaQueryWrapper<JdRecord>()
                        .eq(JdRecord::getUserId, userId)
                        .orderByDesc(JdRecord::getCreatedAt)
        );
        return records.stream()
                .map(record -> new JdHistoryItem(
                        record.getId(),
                        record.getTitle(),
                        record.getScore() == null ? 0 : record.getScore(),
                        splitSkills(record.getHitSkills()),
                        splitSkills(record.getMissingSkills()),
                        record.getCreatedAt()
                ))
                .toList();
    }

    /** List<String> → 逗号分隔字符串 */
    private String joinSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return "";
        }
        return skills.stream().collect(Collectors.joining(","));
    }

    /** 逗号分隔字符串 → List<String> */
    private List<String> splitSkills(String skills) {
        if (skills == null || skills.isBlank()) {
            return List.of();
        }
        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .filter(skill -> !skill.isEmpty())
                .toList();
    }
}
