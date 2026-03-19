package com.example.hengtai.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 寄存器组实体类
 * 对应数据库register_group表，存储设备下的寄存器组配置信息
 */
@Data
public class RegisterGroup {
    private Long id;
    private String uuid;
    private String deviceUuid;
    private Integer mbRegIdx;
    private Integer mbRegNum;
    private String mbRegType;
    private LocalDateTime createTime;
    
    // 非数据库字段，用于关联查询
    private List<DataPoint> dataPoints;
}
