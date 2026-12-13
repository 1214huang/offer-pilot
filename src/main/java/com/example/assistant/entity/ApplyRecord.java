package com.example.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 投递记录表 apply_record 的实体。
 * 一条记录 = 一次投递，status 表示当前进度。
 */
@Data
@TableName("apply_record")
public class ApplyRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 这条记录属于哪个用户 */
    private Long userId;

    /** 关联的 JD 记录，可以为空 */
    private Long jdId;

    private String company;

    private String position;

    /** 0 投递，1 笔试，2 面试，3 Offer，4 拒绝 */
    private Integer status;

    private LocalDate appliedAt;

    private String note;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
