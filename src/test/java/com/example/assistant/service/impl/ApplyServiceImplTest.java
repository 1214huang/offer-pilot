package com.example.assistant.service.impl;

import com.example.assistant.dto.ApplyStats;
import com.example.assistant.dto.TrendPoint;
import com.example.assistant.entity.ApplyRecord;
import com.example.assistant.mapper.ApplyRecordMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplyServiceImplTest {

    @Mock
    private ApplyRecordMapper applyRecordMapper;

    @InjectMocks
    private ApplyServiceImpl applyService;

    @Test
    void statsCountsStatusesProgressRateAndEightWeekTrend() {
        LocalDate monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<ApplyRecord> records = List.of(
                record(0, monday),
                record(1, monday.plusDays(1)),
                record(2, monday.minusWeeks(1)),
                record(3, monday.minusWeeks(2)),
                record(4, monday.minusWeeks(3))
        );
        when(applyRecordMapper.selectList(any())).thenReturn(records);

        ApplyStats stats = applyService.stats(1L);

        assertThat(stats.total()).isEqualTo(5);
        assertThat(stats.submitted()).isEqualTo(1);
        assertThat(stats.written()).isEqualTo(1);
        assertThat(stats.interview()).isEqualTo(1);
        assertThat(stats.offer()).isEqualTo(1);
        assertThat(stats.rejected()).isEqualTo(1);
        assertThat(stats.progressRate()).isEqualTo(60);
        assertThat(stats.thisWeek()).isEqualTo(2);
        assertThat(stats.weeklyGoal()).isEqualTo(5);
        assertThat(stats.trend()).hasSize(8);
        assertThat(stats.trend().stream().mapToLong(TrendPoint::count).sum()).isEqualTo(5);
        assertThat(stats.trend().get(7).count()).isEqualTo(2);
    }

    @Test
    void emptyStatsReturnsZeroProgressWithoutData() {
        when(applyRecordMapper.selectList(any())).thenReturn(List.of());

        ApplyStats stats = applyService.stats(1L);

        assertThat(stats.total()).isZero();
        assertThat(stats.progressRate()).isZero();
        assertThat(stats.thisWeek()).isZero();
        assertThat(stats.trend()).hasSize(8);
        assertThat(stats.trend()).allMatch(point -> point.count() == 0);
    }

    private ApplyRecord record(int status, LocalDate appliedAt) {
        ApplyRecord record = new ApplyRecord();
        record.setStatus(status);
        record.setAppliedAt(appliedAt);
        return record;
    }
}
