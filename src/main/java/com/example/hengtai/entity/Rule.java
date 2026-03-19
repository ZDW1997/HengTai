package com.example.hengtai.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 规则实体类
 * 对应数据库rule表，存储规则引擎的基本信息
 */
@Data
public class Rule {
    private Integer id;
    private String uuid;
    private String name;
    private String description;
    private Integer status;
    private String deviceUuid;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
