package com.example.hengtai.dto;

import lombok.Data;

/**
 * 规则动作执行详情DTO
 * 记录规则引擎中动作节点的执行结果和相关信息
 */
@Data
public class ActionDetail {
    private String nodeUuid;
    private String nodeName;
    private String actionType;
    private String message;
    private boolean triggered;
}
