package com.example.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("jd_record")
public class JdRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String title;

    private String rawText;

    /** 命中的技能，逗号分隔 */
    private String hitSkills;

    /** 缺失的技能，逗号分隔 */
    private String missingSkills;

    private Integer score;

    private LocalDateTime createdAt;
}
