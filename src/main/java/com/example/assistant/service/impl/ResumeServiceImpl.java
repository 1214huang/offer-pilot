package com.example.assistant.service.impl;

import com.example.assistant.dto.ResumeCheck;
import com.example.assistant.dto.ResumeOptimizeRequest;
import com.example.assistant.dto.ResumeOptimizeResponse;
import com.example.assistant.service.ResumeService;
import com.example.assistant.service.SkillMatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

    @Override
    public ResumeOptimizeResponse optimize(ResumeOptimizeRequest request) {
        String resume = request.getResumeText().trim();
        String jobDescription = request.getJobDescription() == null ? "" : request.getJobDescription().trim();
        String targetTitle = request.getTargetTitle() == null ? "" : request.getTargetTitle().trim();

        Set<String> resumeSkills = skillMatcher.match(resume);
        Set<String> jobSkills = skillMatcher.match(jobDescription);
        List<String> matched = jobSkills.stream().filter(resumeSkills::contains).toList();
        List<String> missing = jobSkills.stream().filter(skill -> !resumeSkills.contains(skill)).toList();

        int charCount = countChars(resume);
        int metricCount = countMetrics(resume);
        int actionLines = countActionLines(resume);
        boolean hasContact = CONTACT_PATTERN.matcher(resume).find();
        List<String> sections = detectSections(resume);

        double coverage = jobSkills.isEmpty()
                ? Math.min(1.0, resumeSkills.size() / 5.0)
                : matched.size() * 1.0 / jobSkills.size();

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
                "岗位关键词",
                coverage >= 0.6,
                jobSkills.isEmpty()
                        ? "未填岗位描述，按简历技能数量估算"
                        : "命中 " + matched.size() + " / " + jobSkills.size() + " 个岗位关键词"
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
                jobSkills, missing, metricCount, sections, actionLines, hasContact, charCount, score, targetTitle
        );

        return new ResumeOptimizeResponse(
                score,
                charCount,
                new ArrayList<>(resumeSkills),
                new ArrayList<>(jobSkills),
                matched,
                missing,
                checks,
                suggestions,
                buildSummary(targetTitle, matched, resumeSkills, missing)
        );
    }

    private List<String> buildSuggestions(Set<String> jobSkills,
                                          List<String> missing,
                                          int metricCount,
                                          List<String> sections,
                                          int actionLines,
                                          boolean hasContact,
                                          int charCount,
                                          int score,
                                          String targetTitle) {
        List<String> suggestions = new ArrayList<>();

        if (jobSkills.isEmpty()) {
            suggestions.add("粘贴目标岗位描述，才能做关键词覆盖和缺失技能分析。");
        }
        if (!missing.isEmpty()) {
            suggestions.add("岗位要求里出现了「" + joinLimit(missing, 6) + "」，简历里没有体现。做过就补进项目，没做过别硬写。");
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
        if (jobSkills.isEmpty()) {
            suggestions.add("目标岗位可以先写「" + (targetTitle.isBlank() ? "后端开发实习生" : targetTitle) + "」，再补岗位描述。");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("整体结构完整，接下来只按岗位微调关键词，不要再堆形容词。");
        } else if (score >= 80) {
            suggestions.add("底子已经不错，优先补最相关的 1-2 个关键词和数字结果。");
        }
        return suggestions;
    }

    private String buildSummary(String targetTitle,
                                List<String> matched,
                                Set<String> resumeSkills,
                                List<String> missing) {
        String direction = targetTitle.isBlank() ? "目标岗位" : targetTitle;
        List<String> strengths = matched.isEmpty() ? new ArrayList<>(resumeSkills) : matched;
        String strengthText = joinLimit(strengths, 4);
        if (strengthText.isBlank()) {
            strengthText = "相关项目实践";
        }

        StringBuilder summary = new StringBuilder()
                .append(direction)
                .append("方向候选人，熟悉 ")
                .append(strengthText)
                .append("，有相关项目实践，能承担基础开发、调试和文档工作。");

        String missingText = joinLimit(missing, 2);
        if (!missingText.isBlank()) {
            summary.append(" 正在补齐 ").append(missingText).append("，希望在实际业务中继续提升。");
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
