package com.example.hengtai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 设备创建/更新请求DTO
 * 用于接收前端提交的设备信息，包含数据验证注解
 */
@Data
public class DeviceRequest {
    @NotBlank(message = "设备名称不能为空")
    private String name;
    private String description;
    private String protocol;
    private String host;
    private Integer port;
    private Integer slaveId;
}
