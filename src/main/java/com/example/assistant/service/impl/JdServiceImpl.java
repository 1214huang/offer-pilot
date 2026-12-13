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

@Service
@RequiredArgsConstructor
public class JdServiceImpl implements JdService {

    private final SkillMatcher skillMatcher;
    private final JdRecordMapper jdRecordMapper;
    private final UserMapper userMapper;

    @Override
    public JdMatchResponse match(Long userId, JdMatchRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        Set<String> jdSkills = skillMatcher.match(request.getRawText());
        Set<String> userSkills = new HashSet<>(splitSkills(user.getSkills()));

        List<String> hit = jdSkills.stream()
                .filter(userSkills::contains)
                .toList();
        List<String> missing = jdSkills.stream()
                .filter(skill -> !userSkills.contains(skill))
                .toList();
        int score = jdSkills.isEmpty()
                ? 0
                : (int) Math.round(hit.size() * 100.0 / jdSkills.size());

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

    private String joinSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return "";
        }
        return skills.stream().collect(Collectors.joining(","));
    }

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
