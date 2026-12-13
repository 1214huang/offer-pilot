package com.example.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * JD 匹配记录表 jd_record 的实体。
 * 每次用户粘贴 JD 做匹配，都会保存一条，方便以后回看。
 */
@Data
@TableName("jd_record")
public class JdRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 这条记录属于哪个用户 */
    private Long userId;

    /** 岗位标题，例如：Java 后端开发实习生 */
    private String title;

    /** 原始 JD 文本 */
    private String rawText;

    /** 命中的技能，逗号分隔 */
    private String hitSkills;

    /** 缺失的技能，逗号分隔 */
    private String missingSkills;

    /** 匹配分 0-100 */
    private Integer score;

    private LocalDateTime createdAt;
}
