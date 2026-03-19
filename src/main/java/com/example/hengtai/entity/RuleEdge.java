package com.example.hengtai.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 规则边实体类（节点连接线）
 * 对应数据库rule_edge表，存储规则节点之间的连接关系
 */
@Data
public class RuleEdge {
    private Integer id;
    private String uuid;
    private String ruleUuid;
    private String sourceNodeUuid;
    private String targetNodeUuid;
    private String sourcePort;
    private String targetPort;
    private LocalDateTime createTime;
}
