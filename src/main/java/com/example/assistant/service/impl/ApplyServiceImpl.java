package com.example.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.assistant.dto.ApplyItem;
import com.example.assistant.dto.ApplyRequest;
import com.example.assistant.dto.ApplyStats;
import com.example.assistant.entity.ApplyRecord;
import com.example.assistant.mapper.ApplyRecordMapper;
import com.example.assistant.service.ApplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplyServiceImpl implements ApplyService {

    private final ApplyRecordMapper applyRecordMapper;

    @Override
    public ApplyItem create(Long userId, ApplyRequest request) {
        ApplyRecord record = new ApplyRecord();
        record.setUserId(userId);
        record.setJdId(request.getJdId());
        record.setCompany(request.getCompany().trim());
        record.setPosition(request.getPosition().trim());
        record.setStatus(request.getStatus());
        record.setAppliedAt(request.getAppliedAt());
        record.setNote(request.getNote() == null ? "" : request.getNote().trim());
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        applyRecordMapper.insert(record);
        return toItem(record);
    }

    @Override
    public List<ApplyItem> list(Long userId, Integer status) {
        LambdaQueryWrapper<ApplyRecord> query = new LambdaQueryWrapper<ApplyRecord>()
                .eq(ApplyRecord::getUserId, userId)
                .eq(status != null, ApplyRecord::getStatus, status)
                .orderByDesc(ApplyRecord::getAppliedAt)
                .orderByDesc(ApplyRecord::getId);
        return applyRecordMapper.selectList(query).stream()
                .map(this::toItem)
                .toList();
    }

    @Override
    public ApplyItem update(Long userId, Long id, ApplyRequest request) {
        ApplyRecord record = getOwnedRecord(userId, id);
        record.setJdId(request.getJdId());
        record.setCompany(request.getCompany().trim());
        record.setPosition(request.getPosition().trim());
        record.setStatus(request.getStatus());
        record.setAppliedAt(request.getAppliedAt());
        record.setNote(request.getNote() == null ? "" : request.getNote().trim());
        record.setUpdatedAt(LocalDateTime.now());
        applyRecordMapper.updateById(record);
        return toItem(record);
    }

    @Override
    public void delete(Long userId, Long id) {
        getOwnedRecord(userId, id);
        applyRecordMapper.deleteById(id);
    }

    @Override
    public ApplyStats stats(Long userId) {
        List<ApplyRecord> records = applyRecordMapper.selectList(
                new LambdaQueryWrapper<ApplyRecord>().eq(ApplyRecord::getUserId, userId)
        );
        long submitted = count(records, 0);
        long written = count(records, 1);
        long interview = count(records, 2);
        long offer = count(records, 3);
        long rejected = count(records, 4);
        long total = records.size();
        int progressRate = total == 0
                ? 0
                : (int) Math.round((written + interview + offer) * 100.0 / total);
        return new ApplyStats(total, submitted, written, interview, offer, rejected, progressRate);
    }

    private ApplyRecord getOwnedRecord(Long userId, Long id) {
        ApplyRecord record = applyRecordMapper.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new IllegalArgumentException("投递记录不存在");
        }
        return record;
    }

    private long count(List<ApplyRecord> records, int status) {
        return records.stream().filter(record -> record.getStatus() != null && record.getStatus() == status).count();
    }

    private ApplyItem toItem(ApplyRecord record) {
        return new ApplyItem(
                record.getId(),
                record.getJdId(),
                record.getCompany(),
                record.getPosition(),
                record.getStatus(),
                statusText(record.getStatus()),
                record.getAppliedAt(),
                record.getNote(),
                record.getCreatedAt()
        );
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "已投递";
            case 1 -> "笔试";
            case 2 -> "面试";
            case 3 -> "Offer";
            case 4 -> "已拒绝";
            default -> "未知";
        };
    }
}
