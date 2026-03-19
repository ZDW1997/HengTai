package com.example.hengtai.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 设备响应DTO
 * 用于返回设备的完整信息给前端展示
 */
@Data
public class DeviceResponse {
    private Long id;
    private String uuid;
    private String name;
    private String description;
    private String protocol;
    private String host;
    private Integer port;
    private Integer slaveId;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
