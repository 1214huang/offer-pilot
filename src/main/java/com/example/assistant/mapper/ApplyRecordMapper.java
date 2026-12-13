package com.example.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.assistant.entity.ApplyRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 投递记录表的数据库操作接口。
 * 继承 BaseMapper 后，无需手写基础 CRUD SQL。
 */
@Mapper
public interface ApplyRecordMapper extends BaseMapper<ApplyRecord> {
}
