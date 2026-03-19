package com.example.hengtai.dto;

import lombok.Data;

/**
 * 规则条件判断详情DTO
 * 记录规则引擎中条件节点的判断结果和比较信息
 */
@Data
public class ConditionDetail {
    private String variable;
    private Double value;
    private String condition;
    private Double threshold;
    private Boolean result;
}
