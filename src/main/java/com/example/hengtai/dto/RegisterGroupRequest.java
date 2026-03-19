package com.example.hengtai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 寄存器组创建/更新请求DTO
 * 用于接收前端提交的寄存器组信息，包含数据验证注解
 */
@Data
public class RegisterGroupRequest {
    @NotNull(message = "寄存器起始地址不能为空")
    private Integer mbRegIdx;
    @NotNull(message = "寄存器数量不能为空")
    private Integer mbRegNum;
    private String mbRegType;
}
