package com.example.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 简历诊断记录表 resume_record 的实体。
 * 每次诊断保存一条，结果 JSON 直接存整份响应，方便历史回看和导出。
 */
@Data
@TableName("resume_record")
public class ResumeRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户，做数据隔离 */
    private Long userId;

    /** 目标岗位 */
    private String targetTitle;

    /** 诊断分 0-100 */
    private Integer score;

    /** 命中技能数 */
    private Integer matchedCount;

    /** 缺失技能数 */
    private Integer missingCount;

    /** 完整诊断结果，JSON 字符串 */
    private String resultJson;

    private LocalDateTime createdAt;
}
