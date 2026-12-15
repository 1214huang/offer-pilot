package com.example.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.assistant.entity.ResumeRecord;
import org.apache.ibatis.annotations.Mapper;

/** 简历诊断记录表的数据库操作接口 */
@Mapper
public interface ResumeRecordMapper extends BaseMapper<ResumeRecord> {
}
