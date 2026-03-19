package com.example.hengtai.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 规则节点实体类
 * 对应数据库rule_node表，存储规则引擎中的节点配置信息
 */
@Data
public class RuleNode {
    private Integer id;
    private String uuid;
    private String ruleUuid;
    private String nodeType;
    private String nodeName;
    private Integer posX;
    private Integer posY;
    private String config;
    private LocalDateTime createTime;
}
