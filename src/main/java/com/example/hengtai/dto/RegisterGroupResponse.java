package com.example.hengtai.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 寄存器组响应DTO
 * 用于返回寄存器组的完整信息给前端展示
 */
@Data
public class RegisterGroupResponse {
    private Long id;
    private String uuid;
    private String deviceUuid;
    private Integer mbRegIdx;
    private Integer mbRegNum;
    private String mbRegType;
    private LocalDateTime createTime;
}
