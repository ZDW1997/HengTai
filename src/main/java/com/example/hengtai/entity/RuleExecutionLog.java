package com.example.hengtai.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 规则执行日志实体类
 * 对应数据库rule_execution_log表，记录规则每次执行的详细日志
 */
@Data
public class RuleExecutionLog {
    private Integer id;
    private String ruleUuid;
    private LocalDateTime triggeredAt;
    private String inputData;
    private String outputResult;
    private String status;
    private String errorMsg;
}
