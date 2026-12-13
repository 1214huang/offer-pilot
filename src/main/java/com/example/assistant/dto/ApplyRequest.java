package com.example.assistant.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/** 新增/修改投递记录的请求体 */
@Data
public class ApplyRequest {

    private Long jdId;

    @NotBlank(message = "公司名称不能为空")
    @Size(max = 128, message = "公司名称不能超过 128 字")
    private String company;

    @NotBlank(message = "岗位名称不能为空")
    @Size(max = 128, message = "岗位名称不能超过 128 字")
    private String position;

    @NotNull(message = "投递状态不能为空")
    @Min(value = 0, message = "状态只能是 0-4")
    @Max(value = 4, message = "状态只能是 0-4")
    private Integer status;

    @NotNull(message = "投递日期不能为空")
    private LocalDate appliedAt;

    @Size(max = 255, message = "备注不能超过 255 字")
    private String note;
}
