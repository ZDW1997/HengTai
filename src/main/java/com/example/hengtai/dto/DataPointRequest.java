package com.example.hengtai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 数据点创建/更新请求DTO
 * 用于接收前端提交的数据点信息，包含数据验证注解
 */
@Data
public class DataPointRequest {
    @NotBlank(message = "数据点名称不能为空")
    private String name;
    private String type;
    @NotNull(message = "寄存器地址不能为空")
    private Integer regIdx;
    private Integer bitStart;
    private Integer bitLength;
}
