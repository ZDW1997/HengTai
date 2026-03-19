package com.example.hengtai.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备实体类
 * 对应数据库device表，存储Modbus设备的基本信息和连接参数
 */
@Data
public class Device {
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
    
    // 非数据库字段，用于关联查询
    private List<RegisterGroup> registerGroups;
}
