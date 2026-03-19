package com.example.hengtai.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 全局变量实体类
 * 对应数据库global_variable表，存储规则引擎使用的阈值变量
 */
@Data
public class GlobalVariable {
    private String uuid;
    private String variableName;
    private String variableValue;
    private LocalDateTime updateTime;
}
