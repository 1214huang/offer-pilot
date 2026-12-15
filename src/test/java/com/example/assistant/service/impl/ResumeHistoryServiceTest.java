package com.example.assistant.service.impl;

import com.example.assistant.dto.ResumeHistoryItem;
import com.example.assistant.dto.ResumeOptimizeResponse;
import com.example.assistant.entity.ResumeRecord;
import com.example.assistant.mapper.ResumeRecordMapper;
import com.example.assistant.service.SkillMatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeHistoryServiceTest {

    @Mock
    private SkillMatcher skillMatcher;

    @Mock
    private ResumeRecordMapper resumeRecordMapper;

    private ObjectMapper objectMapper;
    private ResumeServiceImpl resumeService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        resumeService = new ResumeServiceImpl(skillMatcher, resumeRecordMapper, objectMapper);
    }

    @Test
    void historyShowsScoreDeltaComparedWithPreviousReview() {
        LocalDateTime now = LocalDateTime.now();
        ResumeRecord newer = record(2L, 81, now);
        ResumeRecord older = record(1L, 78, now.minusDays(1));
        when(resumeRecordMapper.selectList(any())).thenReturn(List.of(newer, older));

        List<ResumeHistoryItem> history = resumeService.history(1L);

        assertThat(history).hasSize(2);
        assertThat(history.get(0).id()).isEqualTo(2L);
        assertThat(history.get(0).score()).isEqualTo(81);
        assertThat(history.get(0).scoreDelta()).isEqualTo(3);
        assertThat(history.get(1).id()).isEqualTo(1L);
        assertThat(history.get(1).score()).isEqualTo(78);
        assertThat(history.get(1).scoreDelta()).isZero();
    }

    @Test
    void detailReturnsSavedResponseForOwner() {
        ResumeOptimizeResponse saved = new ResumeOptimizeResponse(
                81, 520, List.of("Java"), List.of("Java", "Docker"),
                List.of("Java"), List.of("Docker"), List.of("Java"), List.of("Docker"),
                List.of(), List.of("补 Docker 项目"), "Java 后端方向的总结草稿"
        );
        ResumeRecord record = record(3L, 81, LocalDateTime.now());
        record.setResultJson(objectMapper.writeValueAsString(saved));
        when(resumeRecordMapper.selectById(3L)).thenReturn(record);

        ResumeOptimizeResponse detail = resumeService.detail(1L, 3L);

        assertThat(detail.score()).isEqualTo(81);
        assertThat(detail.missingSkills()).containsExactly("Docker");
        assertThat(detail.optimizedSummary()).isEqualTo("Java 后端方向的总结草稿");
    }

    @Test
    void detailRejectsAnotherUsersRecord() {
        ResumeRecord record = record(9L, 70, LocalDateTime.now());
        record.setUserId(2L);
        when(resumeRecordMapper.selectById(9L)).thenReturn(record);

        assertThatThrownBy(() -> resumeService.detail(1L, 9L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("诊断记录不存在");
    }

    private ResumeRecord record(Long id, int score, LocalDateTime createdAt) {
        ResumeRecord record = new ResumeRecord();
        record.setId(id);
        record.setUserId(1L);
        record.setTargetTitle("Java 后端实习");
        record.setScore(score);
        record.setMatchedCount(3);
        record.setMissingCount(1);
        record.setResultJson("{}");
        record.setCreatedAt(createdAt);
        return record;
    }
}
