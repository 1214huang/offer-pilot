package com.example.assistant.service.impl;

import com.example.assistant.dto.ResumeCheck;
import com.example.assistant.dto.ResumeOptimizeRequest;
import com.example.assistant.dto.ResumeOptimizeResponse;
import com.example.assistant.entity.ResumeRecord;
import com.example.assistant.mapper.ResumeRecordMapper;
import com.example.assistant.service.SkillMatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeServiceImplTest {

    private static final String RESUME = """
            陈某
            邮箱：test@example.com 电话：13800138000
            教育背景
            某大学 软件工程 本科
            专业技能
            Java、Spring Boot、MySQL、Redis
            项目经历
            OfferPilot 实习投递助手
            负责后端接口开发与联调。
            开发投递记录模块，支持筛选与统计。
            优化看板查询，响应从 180ms 降到 45ms，效率提升 60%。
            实习经历
            某公司 后端实习生
            接口文档与测试用例维护，服务 200 人。
            自我评价
            做事踏实，愿意从基础开发做起，能够快速理解需求并按节点交付。在项目中负责接口联调、数据核对和问题记录，习惯把复杂问题拆成小步骤逐项验证，也愿意持续补齐基础知识和工程能力。平时会主动整理文档和复盘问题，遇到不熟悉的技术先查清楚再动手，注重代码可读性和结果可验证。希望在实际项目中积累更多后端开发和测试经验，保持稳定输出，认真完成每一个分配到的任务。
            """;

    @Mock
    private SkillMatcher skillMatcher;

    @Mock
    private ResumeRecordMapper resumeRecordMapper;

    private ResumeServiceImpl resumeService;

    @BeforeEach
    void setUp() {
        resumeService = new ResumeServiceImpl(skillMatcher, resumeRecordMapper, new ObjectMapper());
    }

    @Test
    void scoresResumeByRequirementsMetricsStructureAndActions() {
        when(skillMatcher.match(anyString())).thenAnswer(invocation -> {
            String text = invocation.getArgument(0);
            if (text.contains("硬性要求") && text.contains("加分项")) {
                return new LinkedHashSet<>(List.of("Java", "Spring Boot", "MySQL", "Docker"));
            }
            if (text.startsWith("硬性要求")) {
                return new LinkedHashSet<>(List.of("Java", "Spring Boot", "MySQL"));
            }
            if (text.startsWith("加分项")) {
                return new LinkedHashSet<>(List.of("Docker"));
            }
            return new LinkedHashSet<>(List.of("Java", "Spring Boot", "MySQL"));
        });

        ResumeOptimizeRequest request = new ResumeOptimizeRequest();
        request.setResumeText(RESUME);
        request.setTargetTitle("Java 后端实习");
        request.setJobRequirements("硬性要求：熟悉 Java、Spring Boot、MySQL\n加分项：了解 Docker");

        ResumeOptimizeResponse response = resumeService.optimize(1L, request);

        // 关键词 28 + 数字成果 20 + 结构 15 + 篇幅 10 + 动词 12 + 联系信息 10 = 95
        assertThat(response.score()).isEqualTo(95);
        assertThat(response.matchedSkills()).containsExactly("Java", "Spring Boot", "MySQL");
        assertThat(response.missingSkills()).containsExactly("Docker");
        assertThat(response.checks())
                .filteredOn(check -> check.label().equals("量化成果"))
                .singleElement()
                .extracting(ResumeCheck::passed)
                .isEqualTo(true);

        ArgumentCaptor<ResumeRecord> captor = ArgumentCaptor.forClass(ResumeRecord.class);
        verify(resumeRecordMapper).insert(captor.capture());
        ResumeRecord saved = captor.getValue();
        assertThat(saved.getScore()).isEqualTo(95);
        assertThat(saved.getTargetTitle()).isEqualTo("Java 后端实习");
        assertThat(saved.getMatchedCount()).isEqualTo(3);
        assertThat(saved.getMissingCount()).isEqualTo(1);
        assertThat(saved.getResultJson()).contains("\"score\":95");
    }

    @Test
    void fillsDefaultTitleWhenTargetIsBlank() {
        when(skillMatcher.match(anyString())).thenReturn(Set.of("Java"));
        ResumeOptimizeRequest request = new ResumeOptimizeRequest();
        request.setResumeText("邮箱：test@example.com\n技能\nJava");
        request.setTargetTitle("  ");

        resumeService.optimize(1L, request);

        ArgumentCaptor<ResumeRecord> captor = ArgumentCaptor.forClass(ResumeRecord.class);
        verify(resumeRecordMapper).insert(captor.capture());
        assertThat(captor.getValue().getTargetTitle()).isEqualTo("未填写目标岗位");
    }
}
