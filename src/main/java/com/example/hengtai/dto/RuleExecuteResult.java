package com.example.hengtai.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 规则执行结果DTO
 * 用于返回规则引擎执行后的完整结果，包括条件判断和动作触发详情
 */
@Data
public class RuleExecuteResult {
    private boolean success;
    private String errorMessage;
    private Map<String, Double> variables;
    private Boolean conditionResult;
    private List<ConditionDetail> conditionDetails;
    private boolean actionTriggered;
    private String actionType;
    private String actionMessage;
    private List<ActionDetail> actionDetails;

    public static RuleExecuteResult error(String message) {
        RuleExecuteResult result = new RuleExecuteResult();
        result.success = false;
        result.errorMessage = message;
        return result;
    }
}
