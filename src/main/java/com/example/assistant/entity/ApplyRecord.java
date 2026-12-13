package com.example.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("apply_record")
public class ApplyRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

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
