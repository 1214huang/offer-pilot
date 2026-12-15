package com.example.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.assistant.dto.ResumeCheck;
import com.example.assistant.dto.ResumeHistoryItem;
import com.example.assistant.dto.ResumeOptimizeRequest;
import com.example.assistant.dto.ResumeOptimizeResponse;
import com.example.assistant.entity.ResumeRecord;
import com.example.assistant.mapper.ResumeRecordMapper;
import com.example.assistant.service.ResumeService;
import com.example.assistant.service.SkillMatcher;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 简历诊断：基于技能词典和简历结构做规则分析。
 * 不调用大模型，不会编造经历；先把“缺什么、怎么改”说清楚。
 */
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private static final Pattern METRIC_PATTERN = Pattern.compile(
            "\\d+(?:\\.\\d+)?\\s*(?:%|％|万|千|人|次|个|天|小时|分钟|ms|qps|w|gb|mb)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern CONTACT_PATTERN = Pattern.compile(
            "[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}|1[3-9]\\d{9}|github\\.com|gitee\\.com|https?://",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern ACTION_START_PATTERN = Pattern.compile(
            "^\\s*[•\\-*·]?\\s*(负责|参与|主导|设计|开发|实现|优化|重构|搭建|部署|排查|推动|完成|编写|维护|落地|上线)"
    );

    private static final Map<String, Pattern> SECTION_PATTERNS = new LinkedHashMap<>();

    static {
        SECTION_PATTERNS.put("教育", Pattern.compile("教育|学校|学历|本科|硕士|大学"));
        SECTION_PATTERNS.put("技能", Pattern.compile("技能|技术栈|专业技能|掌握"));
        SECTION_PATTERNS.put("项目", Pattern.compile("项目经历|项目经验|项目"));
        SECTION_PATTERNS.put("实习/工作", Pattern.compile("实习经历|工作经历|实习|工作"));
        SECTION_PATTERNS.put("荣誉", Pattern.compile("荣誉|奖项|获奖|证书"));
    }

    private final SkillMatcher skillMatcher;
    private final ResumeRecordMapper resumeRecordMapper;
    private final ObjectMapper objectMapper;

    @Override
    public ResumeOptimizeResponse optimize(Long userId, ResumeOptimizeRequest request) {
        String resume = request.getResumeText().trim();
        String jobDescription = request.getJobDescription() == null ? "" : request.getJobDescription().trim();
        String jobRequirements = request.getJobRequirements() == null ? "" : request.getJobRequirements().trim();
        String targetTitle = request.getTargetTitle() == null ? "" : request.getTargetTitle().trim();

        // 岗位描述和招聘要求一起作为匹配依据；招聘要求优先用来拆硬性项/加分项
        String requirementText = (jobDescription + "\n" + jobRequirements).trim();
        String priorityText = jobRequirements.isBlank() ? jobDescription : jobRequirements;

        Set<String> resumeSkills = skillMatcher.match(resume);
        Set<String> jobSkills = skillMatcher.match(requirementText);
        List<String> coreSkills = extractPrioritySkills(priorityText, true);
        List<String> bonusSkills = extractPrioritySkills(priorityText, false);
        if (coreSkills.isEmpty()) {
            coreSkills = new ArrayList<>(jobSkills);
        }

        List<String> matched = jobSkills.stream().filter(resumeSkills::contains).toList();
        List<String> missing = jobSkills.stream().filter(skill -> !resumeSkills.contains(skill)).toList();
        long coreMatched = coreSkills.stream().filter(resumeSkills::contains).count();

        int charCount = countChars(resume);
        int metricCount = countMetrics(resume);
        int actionLines = countActionLines(resume);
        boolean hasContact = CONTACT_PATTERN.matcher(resume).find();
        List<String> sections = detectSections(resume);

        double allCoverage = jobSkills.isEmpty()
                ? Math.min(1.0, resumeSkills.size() / 5.0)
                : matched.size() * 1.0 / jobSkills.size();
        double coreCoverage = coreSkills.isEmpty()
                ? allCoverage
                : coreMatched * 1.0 / coreSkills.size();
        // 硬性要求占 70%，整体关键词占 30%，避免加分项堆出来的“虚高分”
        double coverage = coreSkills.isEmpty() ? allCoverage : coreCoverage * 0.7 + allCoverage * 0.3;

        int keywordScore = (int) Math.round(coverage * 30);
        int metricScore = Math.min(20, metricCount * 7);
        int structureScore = Math.min(15, sections.size() * 4);
        int lengthScore = charCount >= 350 && charCount <= 1800 ? 10 : charCount >= 200 ? 6 : 3;
        int actionScore = Math.min(15, actionLines * 4);
        int contactScore = hasContact ? 10 : 0;
        int score = Math.max(0, Math.min(100,
                keywordScore + metricScore + structureScore + lengthScore + actionScore + contactScore));

        List<ResumeCheck> checks = new ArrayList<>();
        checks.add(new ResumeCheck(
                "基本信息",
                hasContact,
                hasContact ? "已包含邮箱、电话或作品链接" : "补一个邮箱、电话和 GitHub/作品链接"
        ));
        checks.add(new ResumeCheck(
                "招聘要求覆盖",
                coverage >= 0.6,
                jobSkills.isEmpty()
                        ? "未填招聘要求，按简历技能数量估算"
                        : coreSkills.isEmpty()
                        ? "命中 " + matched.size() + " / " + jobSkills.size() + " 个关键词"
                        : "硬性要求命中 " + coreMatched + " / " + coreSkills.size() + " 个"
        ));
        checks.add(new ResumeCheck(
                "量化成果",
                metricCount >= 3,
                "识别到 " + metricCount + " 处数字成果"
        ));
        checks.add(new ResumeCheck(
                "结构完整",
                sections.size() >= 3,
                sections.isEmpty() ? "没有识别到明确小节" : "识别到 " + String.join("、", sections)
        ));
        checks.add(new ResumeCheck(
                "篇幅",
                charCount >= 350 && charCount <= 1800,
                charCount + " 字"
        ));
        checks.add(new ResumeCheck(
                "动词开头",
                actionLines >= 3,
                "识别到 " + actionLines + " 条动词开头的经历"
        ));

        List<String> suggestions = buildSuggestions(
                jobSkills, coreSkills, bonusSkills, resumeSkills, missing,
                metricCount, sections, actionLines, hasContact, charCount, score
        );

        ResumeOptimizeResponse response = new ResumeOptimizeResponse(
                score,
                charCount,
                new ArrayList<>(resumeSkills),
                new ArrayList<>(jobSkills),
                matched,
                missing,
                coreSkills,
                bonusSkills,
                checks,
                suggestions,
                buildSummary(targetTitle, matched, coreSkills, resumeSkills, missing)
        );

        // 每次诊断自动存档，用户可以在历史里对比分数变化
        saveHistory(userId, targetTitle, response);
        return response;
    }

    /** 保存一次诊断结果，完整响应存成 JSON */
    private void saveHistory(Long userId, String targetTitle, ResumeOptimizeResponse response) {
        try {
            ResumeRecord record = new ResumeRecord();
            record.setUserId(userId);
            record.setTargetTitle(targetTitle.isBlank() ? "未填写目标岗位" : targetTitle);
            record.setScore(response.score());
            record.setMatchedCount(response.matchedSkills().size());
            record.setMissingCount(response.missingSkills().size());
            record.setResultJson(objectMapper.writeValueAsString(response));
            record.setCreatedAt(LocalDateTime.now());
            resumeRecordMapper.insert(record);
        } catch (JacksonException e) {
            throw new IllegalStateException("保存诊断历史失败", e);
        }
    }

    /** 当前用户的诊断历史，按时间倒序，并算出与上一次的分数变化 */
    @Override
    public List<ResumeHistoryItem> history(Long userId) {
        List<ResumeRecord> records = resumeRecordMapper.selectList(
                new LambdaQueryWrapper<ResumeRecord>()
                        .eq(ResumeRecord::getUserId, userId)
                        .orderByDesc(ResumeRecord::getCreatedAt)
                        .orderByDesc(ResumeRecord::getId)
        );
        List<ResumeHistoryItem> items = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            ResumeRecord record = records.get(i);
            int score = record.getScore() == null ? 0 : record.getScore();
            int previous = i + 1 < records.size() && records.get(i + 1).getScore() != null
                    ? records.get(i + 1).getScore()
                    : score;
            items.add(new ResumeHistoryItem(
                    record.getId(),
                    record.getTargetTitle(),
                    score,
                    score - previous,
                    record.getMatchedCount() == null ? 0 : record.getMatchedCount(),
                    record.getMissingCount() == null ? 0 : record.getMissingCount(),
                    record.getCreatedAt()
            ));
        }
        return items;
    }

    /** 查看某次诊断的完整结果，先校验归属 */
    @Override
    public ResumeOptimizeResponse detail(Long userId, Long id) {
        ResumeRecord record = getOwnedRecord(userId, id);
        try {
            return objectMapper.readValue(record.getResultJson(), ResumeOptimizeResponse.class);
        } catch (JacksonException e) {
            throw new IllegalStateException("诊断记录解析失败", e);
        }
    }

    /** 删除某次诊断记录，先校验归属 */
    @Override
    public void delete(Long userId, Long id) {
        getOwnedRecord(userId, id);
        resumeRecordMapper.deleteById(id);
    }

    /** 查询记录并校验归属，防止 A 用户看 B 用户的数据 */
    private ResumeRecord getOwnedRecord(Long userId, Long id) {
        ResumeRecord record = resumeRecordMapper.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new IllegalArgumentException("诊断记录不存在");
        }
        return record;
    }

    /** 从招聘要求里拆出硬性技能或加分技能 */
    private List<String> extractPrioritySkills(String text, boolean core) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        Set<String> skills = new LinkedHashSet<>();
        for (String line : text.split("\\R")) {
            String value = line.trim();
            if (value.isEmpty()) {
                continue;
            }
            boolean bonusLine = value.contains("加分") || value.contains("优先") || value.contains("可选");
            boolean coreLine = value.contains("必须") || value.contains("要求") || value.contains("熟悉")
                    || value.contains("掌握") || value.contains("精通") || value.contains("具备")
                    || value.contains("了解");
            if (core && !bonusLine && coreLine) {
                skills.addAll(skillMatcher.match(value));
            } else if (!core && bonusLine) {
                skills.addAll(skillMatcher.match(value));
            }
        }
        return new ArrayList<>(skills);
    }

    private List<String> buildSuggestions(Set<String> jobSkills,
                                          List<String> coreSkills,
                                          List<String> bonusSkills,
                                          Set<String> resumeSkills,
                                          List<String> missing,
                                          int metricCount,
                                          List<String> sections,
                                          int actionLines,
                                          boolean hasContact,
                                          int charCount,
                                          int score) {
        List<String> suggestions = new ArrayList<>();
        List<String> coreMissing = coreSkills.stream().filter(skill -> !resumeSkills.contains(skill)).toList();
        List<String> bonusMissing = bonusSkills.stream().filter(skill -> !resumeSkills.contains(skill)).toList();

        if (jobSkills.isEmpty()) {
            suggestions.add("把招聘要求粘进来，才能按硬性项和加分项拆解匹配度。");
        }
        if (!coreMissing.isEmpty()) {
            suggestions.add("招聘要求里的硬性项「" + joinLimit(coreMissing, 5) + "」简历还没体现，这是最优先补的；没做过就先做一个小项目，不要直接写“熟练”。");
        } else if (coreSkills.size() > 0) {
            suggestions.add("硬性要求已经覆盖到了，接下来把项目里对应的经历写具体：做了什么、怎么做、结果多少。");
        } else if (!missing.isEmpty()) {
            suggestions.add("招聘要求里出现了「" + joinLimit(missing, 6) + "」，简历里没有体现。做过就补进项目，没做过别硬写。");
        }
        if (!bonusMissing.isEmpty()) {
            suggestions.add("加分项「" + joinLimit(bonusMissing, 4) + "」可以先放一放；如果做过，补一句具体结果就够，不用为了凑关键词硬写。");
        }
        if (metricCount < 3) {
            suggestions.add("项目经历至少补 3 处数字：数据量、性能提升、耗时下降、用户数或并发量。");
        }
        if (sections.size() < 4) {
            suggestions.add("补齐「教育 / 技能 / 项目 / 实习」四个小节，让 HR 10 秒能扫完。");
        }
        if (actionLines < 3) {
            suggestions.add("每条经历用动词开头：开发、优化、重构、上线、排查，而不是“负责相关业务”。");
        }
        if (!hasContact) {
            suggestions.add("顶部补邮箱、电话和 GitHub/作品链接，方便面试官直接联系。");
        }
        if (charCount > 1800) {
            suggestions.add("压缩到 1 页，删掉与岗位无关的课程、形容词和重复描述。");
        } else if (charCount < 350) {
            suggestions.add("内容偏短，每个项目补「背景 + 你的动作 + 结果」三件事。");
        }
        if (!missing.isEmpty()) {
            suggestions.add("只写真实做过的：没做过的技能先补项目，不要把“了解”写成“精通”。");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("整体结构完整，接下来只按招聘要求微调关键词，不要再堆形容词。");
        } else if (score >= 80) {
            suggestions.add("底子已经不错，优先补最相关的 1-2 个关键词和数字结果。");
        }
        return suggestions;
    }

    private String buildSummary(String targetTitle,
                                List<String> matched,
                                List<String> coreSkills,
                                Set<String> resumeSkills,
                                List<String> missing) {
        String direction = targetTitle.isBlank() ? "目标岗位" : targetTitle;
        List<String> matchedCore = coreSkills.stream().filter(matched::contains).toList();
        List<String> strengths = !matchedCore.isEmpty() ? matchedCore : !matched.isEmpty() ? matched : new ArrayList<>(resumeSkills);
        String strengthText = joinLimit(strengths, 4);
        if (strengthText.isBlank()) {
            strengthText = "相关项目实践";
        }

        StringBuilder summary = new StringBuilder()
                .append(direction)
                .append("方向候选人，简历中体现了 ")
                .append(strengthText)
                .append("相关经历，能承担基础开发、调试和文档工作。");

        String missingText = joinLimit(missing, 2);
        if (!missingText.isBlank()) {
            summary.append(" 招聘要求里的 ").append(missingText)
                    .append("还没有在简历里体现，建议先补项目再写，不要直接写成熟练掌握。");
        }
        return summary.toString();
    }

    private int countChars(String text) {
        return text.replaceAll("\\s+", "").length();
    }

    private int countMetrics(String text) {
        Matcher matcher = METRIC_PATTERN.matcher(text);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private int countActionLines(String text) {
        int count = 0;
        for (String line : text.split("\\R")) {
            if (ACTION_START_PATTERN.matcher(line.trim()).find()) {
                count++;
            }
        }
        return count;
    }

    private List<String> detectSections(String text) {
        Set<String> sections = new LinkedHashSet<>();
        for (Map.Entry<String, Pattern> entry : SECTION_PATTERNS.entrySet()) {
            if (entry.getValue().matcher(text).find()) {
                sections.add(entry.getKey());
            }
        }
        return new ArrayList<>(sections);
    }

    private String joinLimit(List<String> values, int limit) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        String joined = String.join("、", values.stream().limit(limit).toList());
        return values.size() > limit ? joined + "等" : joined;
    }
}
