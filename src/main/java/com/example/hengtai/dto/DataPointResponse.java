package com.example.hengtai.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据点响应DTO
 * 用于返回数据点的完整信息给前端展示
 */
@Data
public class DataPointResponse {
    private Long id;
    private String uuid;
    private String registerGroupUuid;
    private String name;
    private String type;
    private Integer regIdx;
    private Integer bitStart;
    private Integer bitLength;
    private LocalDateTime createTime;
}
