package com.example.hengtai.service;

/**
 * 规则引擎服务类
 * 实现规则执行逻辑，包括条件判断、运算处理和动作触发
 */
import com.example.hengtai.dto.ActionDetail;
import com.example.hengtai.dto.ConditionDetail;
import com.example.hengtai.dto.RuleExecuteResult;
import com.example.hengtai.dto.RuleResponse;
import com.example.hengtai.entity.GlobalVariable;
import com.example.hengtai.entity.RuleExecutionLog;
import com.example.hengtai.mapper.RuleExecutionLogMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 规则引擎服务 - 执行规则逻辑
 */
@Slf4j
@Service
public class RuleEngineService {

    @Autowired
    private RuleService ruleService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RuleExecutionLogMapper logMapper;

    @Autowired
    private GlobalVariableService globalVariableService;

    /**
     * 执行规则测试
     * @param ruleUuid 规则UUID
     * @param variables 输入变量值
     * @return 执行结果
     */
    public RuleExecuteResult executeTest(String ruleUuid, Map<String, Double> variables) {
        log.info("执行规则测试: ruleUuid={}", ruleUuid);
        RuleResponse rule = ruleService.findByUuid(ruleUuid);
        if (rule == null) {
            log.warn("规则不存在: ruleUuid={}", ruleUuid);
            return RuleExecuteResult.error("规则不存在");
        }

        return executeRule(rule, variables);
    }

    /**
     * 执行规则（从实际设备数据点读取值）
     * @param ruleUuid 规则 UUID
     * @return 执行结果
     */
    public RuleExecuteResult execute(String ruleUuid) {
        log.info("执行规则: ruleUuid={}", ruleUuid);
        RuleResponse rule = ruleService.findByUuid(ruleUuid);
        if (rule == null) {
            log.warn("规则不存在: ruleUuid={}", ruleUuid);
            return RuleExecuteResult.error("规则不存在");
        }
    
        // 从源节点读取变量值（支持数据点和全局变量）
        Map<String, Double> variables = readVariablesFromSources(rule);
        log.debug("读取变量值: {}", variables);
    
        // 执行规则并记录日志
        return executeRuleAndLog(rule, variables);
    }

    /**
     * 执行规则并记录日志
     */
    private RuleExecuteResult executeRuleAndLog(RuleResponse rule, Map<String, Double> variables) {
        RuleExecuteResult result = null;
        RuleExecutionLog executionLog = new RuleExecutionLog();
        executionLog.setRuleUuid(rule.getUuid());
        executionLog.setTriggeredAt(LocalDateTime.now());
        
        try {
            // 序列化输入数据
            executionLog.setInputData(objectMapper.writeValueAsString(variables));
            
            // 执行规则
            result = executeRule(rule, variables);
            
            // 序列化输出结果
            executionLog.setOutputResult(objectMapper.writeValueAsString(result));
            executionLog.setStatus("success");
            log.info("规则执行成功: ruleUuid={}, actionTriggered={}", rule.getUuid(), result.isActionTriggered());
            
        } catch (Exception e) {
            log.error("规则执行失败: ruleUuid={}", rule.getUuid(), e);
            executionLog.setStatus("failed");
            executionLog.setErrorMsg(e.getMessage());
            result = RuleExecuteResult.error(e.getMessage());
        } finally {
            // 插入日志
            try {
                logMapper.insert(executionLog);
            } catch (Exception e) {
                log.error("规则执行日志记录失败: ruleUuid={}", rule.getUuid(), e);
            }
        }
        
        return result;
    }

    /**
     * 执行规则核心逻辑
     */
    private RuleExecuteResult executeRule(RuleResponse rule, Map<String, Double> variables) {
        RuleExecuteResult result = new RuleExecuteResult();
        result.setVariables(new HashMap<>(variables));

        // 构建节点映射
        Map<String, RuleResponse.RuleNodeDTO> nodeMap = new HashMap<>();
        for (RuleResponse.RuleNodeDTO node : rule.getNodes()) {
            nodeMap.put(node.getUuid(), node);
        }

        // 构建连接关系图
        Map<String, List<String>> outgoingMap = new HashMap<>(); // 源节点 -> [目标节点列表]
        Map<String, List<String>> incomingMap = new HashMap<>(); // 目标节点 -> [源节点列表]
        Map<String, RuleResponse.RuleEdgeDTO> edgeMap = new HashMap<>(); // edge UUID -> edge

        for (RuleResponse.RuleEdgeDTO edge : rule.getEdges()) {
            outgoingMap.computeIfAbsent(edge.getSourceNodeUuid(), k -> new ArrayList<>())
                    .add(edge.getTargetNodeUuid());
            incomingMap.computeIfAbsent(edge.getTargetNodeUuid(), k -> new ArrayList<>())
                    .add(edge.getSourceNodeUuid());
            edgeMap.put(edge.getUuid(), edge);
        }

        // 拓扑排序获取执行顺序
        List<String> executionOrder = topologicalSort(nodeMap.keySet(), incomingMap, outgoingMap);
        log.debug("规则执行顺序: {}", executionOrder);

        // 执行上下文
        Map<String, Object> context = new HashMap<>();
        context.putAll(variables);

        Boolean finalCondition = null;
        List<ConditionDetail> conditionDetails = new ArrayList<>();
        List<ActionDetail> actionDetails = new ArrayList<>();
        boolean anyActionTriggered = false;

        // 按顺序执行节点
        for (String nodeUuid : executionOrder) {
            RuleResponse.RuleNodeDTO node = nodeMap.get(nodeUuid);
            if (node == null) continue;

            JsonNode config;
            try {
                config = objectMapper.readTree(node.getConfig() != null ? node.getConfig() : "{}");
            } catch (Exception e) {
                log.warn("节点配置解析失败: nodeUuid={}, config={}", nodeUuid, node.getConfig());
                continue;
            }

            switch (node.getNodeType()) {
                case "source":
                    // 源节点值已经在 variables 中
                    String varName = config.has("variable") ? config.get("variable").asText() : null;
                    if (varName != null && variables.containsKey(varName)) {
                        context.put(varName, variables.get(varName));
                    }
                    break;

                case "condition":
                    ConditionDetail detail = executeCondition(node, config, context, incomingMap, nodeMap);
                    if (detail != null) {
                        finalCondition = detail.getResult();
                        conditionDetails.add(detail);
                        context.put("result_" + nodeUuid, finalCondition);
                        log.debug("条件节点执行: nodeUuid={}, result={}", nodeUuid, finalCondition);
                    }
                    break;

                case "operation":
                    // 运算节点逻辑
                    Boolean opResult = executeOperation(node, config, context, incomingMap, nodeMap);
                    if (opResult != null) {
                        finalCondition = opResult;
                        context.put("result_" + nodeUuid, finalCondition);
                        log.debug("运算节点执行: nodeUuid={}, result={}", nodeUuid, finalCondition);
                    }
                    break;

                case "action":
                    // 检查该报警节点的上游条件结果
                    Boolean shouldTrigger = checkActionShouldTrigger(nodeUuid, incomingMap, context, edgeMap);
                    ActionDetail actionDetail = new ActionDetail();
                    actionDetail.setNodeUuid(nodeUuid);
                    actionDetail.setNodeName(node.getNodeName());
                    actionDetail.setActionType(config.has("actionType") ? config.get("actionType").asText() : "alarm");
                    actionDetail.setMessage(config.has("message") ? config.get("message").asText() : "规则触发");
                    actionDetail.setTriggered(Boolean.TRUE.equals(shouldTrigger));
                    actionDetails.add(actionDetail);
                    
                    if (Boolean.TRUE.equals(shouldTrigger)) {
                        anyActionTriggered = true;
                        result.setActionType(actionDetail.getActionType());
                        result.setActionMessage(actionDetail.getMessage());
                        log.info("动作节点触发: nodeUuid={}, actionType={}", nodeUuid, actionDetail.getActionType());
                    }
                    break;
            }
        }

        result.setConditionResult(finalCondition);
        result.setConditionDetails(conditionDetails);
        result.setActionTriggered(anyActionTriggered);
        result.setActionDetails(actionDetails);
        result.setSuccess(true);

        return result;
    }

    /**
     * 执行条件判断节点
     * 阈值从 global_variable 表实时读取
     */
    private ConditionDetail executeCondition(RuleResponse.RuleNodeDTO node, JsonNode config,
                                             Map<String, Object> context,
                                             Map<String, List<String>> incomingMap,
                                             Map<String, RuleResponse.RuleNodeDTO> nodeMap) {
        String condition = config.has("condition") ? config.get("condition").asText() : null;
        
        if (condition == null) {
            return null;
        }

        // 从上游源节点获取变量名
        String varName = null;
        List<String> incoming = incomingMap.getOrDefault(node.getUuid(), new ArrayList<>());
        for (String sourceUuid : incoming) {
            RuleResponse.RuleNodeDTO sourceNode = nodeMap.get(sourceUuid);
            if (sourceNode != null && "source".equals(sourceNode.getNodeType())) {
                try {
                    JsonNode sourceConfig = objectMapper.readTree(
                            sourceNode.getConfig() != null ? sourceNode.getConfig() : "{}");
                    if (sourceConfig.has("variable")) {
                        varName = sourceConfig.get("variable").asText();
                        break;
                    }
                } catch (Exception e) {
                    // ignore
                }
            }
        }

        if (varName == null || !context.containsKey(varName)) {
            return null;
        }

        // 从 global_variable 表实时读取阈值
        Double threshold = readThresholdFromGlobalVariable(varName);
        if (threshold == null) {
            // 如果全局变量中没有，尝试从节点配置中读取（兼容旧数据）
            threshold = config.has("threshold") ? config.get("threshold").asDouble() : null;
        }

        if (threshold == null) {
            return null;
        }

        Double varValue = (Double) context.get(varName);
        boolean result = false;

        switch (condition) {
            case ">":
                result = varValue > threshold;
                break;
            case "<":
                result = varValue < threshold;
                break;
            case ">=":
                result = varValue >= threshold;
                break;
            case "<=":
                result = varValue <= threshold;
                break;
        }

        ConditionDetail detail = new ConditionDetail();
        detail.setVariable(varName);
        detail.setValue(varValue);
        detail.setCondition(condition);
        detail.setThreshold(threshold);
        detail.setResult(result);

        return detail;
    }

    /**
     * 从 global_variable 表读取阈值
     * @param varName 变量名
     * @return 阈值，如果不存在返回 null
     */
    private Double readThresholdFromGlobalVariable(String varName) {
        if (varName == null || varName.isEmpty()) {
            return null;
        }
        try {
            GlobalVariable gv = globalVariableService.findByVariableName(varName);
            if (gv != null && gv.getVariableValue() != null) {
                return Double.parseDouble(gv.getVariableValue());
            }
        } catch (NumberFormatException e) {
            log.warn("全局变量值不是数字: varName={}", varName);
        }
        return null;
    }

    /**
     * 执行运算节点
     * @return 运算结果
     */
    private Boolean executeOperation(RuleResponse.RuleNodeDTO node, JsonNode config,
                                     Map<String, Object> context,
                                     Map<String, List<String>> incomingMap,
                                     Map<String, RuleResponse.RuleNodeDTO> nodeMap) {
        String operator = config.has("operator") ? config.get("operator").asText() : "AND";

        // 获取上游条件结果
        List<String> incoming = incomingMap.getOrDefault(node.getUuid(), new ArrayList<>());
        List<Boolean> inputs = new ArrayList<>();

        for (String sourceUuid : incoming) {
            String resultKey = "result_" + sourceUuid;
            if (context.containsKey(resultKey)) {
                inputs.add((Boolean) context.get(resultKey));
            }
        }

        if (inputs.isEmpty()) {
            return null;
        }

        boolean result;
        switch (operator) {
            case "AND":
                result = inputs.stream().allMatch(Boolean::booleanValue);
                break;
            case "OR":
                result = inputs.stream().anyMatch(Boolean::booleanValue);
                break;
            case "NOT":
                result = !inputs.get(0);
                break;
            default:
                result = false;
        }

        context.put("result_" + node.getUuid(), result);
        return result;
    }

    /**
     * 检查报警节点是否应该触发
     * 检查所有上游节点（条件节点或运算节点）的结果
     * 支持运算节点的 true/false 双输出
     */
    private Boolean checkActionShouldTrigger(String actionNodeUuid,
                                             Map<String, List<String>> incomingMap,
                                             Map<String, Object> context,
                                             Map<String, RuleResponse.RuleEdgeDTO> edgeMap) {
        List<String> incoming = incomingMap.getOrDefault(actionNodeUuid, new ArrayList<>());
        
        if (incoming.isEmpty()) {
            return false;
        }

        // 检查每个上游连接
        for (String sourceUuid : incoming) {
            String resultKey = "result_" + sourceUuid;
            if (context.containsKey(resultKey)) {
                Boolean result = (Boolean) context.get(resultKey);
                
                // 查找对应的 edge 信息
                RuleResponse.RuleEdgeDTO edge = findEdgeByTarget(edgeMap, actionNodeUuid, sourceUuid);
                if (edge != null && edge.getSourcePort() != null) {
                    // 运算节点输出：根据 sourcePort 判断
                    String sourcePort = edge.getSourcePort();
                    if ("true".equals(sourcePort) && Boolean.TRUE.equals(result)) {
                        return true;
                    } else if ("false".equals(sourcePort) && Boolean.FALSE.equals(result)) {
                        return true;
                    }
                } else {
                    // 普通节点：只要有任何一个上游节点结果为 true，就触发
                    if (Boolean.TRUE.equals(result)) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }

    /**
     * 根据目标节点和源节点查找 edge
     */
    private RuleResponse.RuleEdgeDTO findEdgeByTarget(Map<String, RuleResponse.RuleEdgeDTO> edgeMap,
                                                      String targetNodeUuid,
                                                      String sourceNodeUuid) {
        for (RuleResponse.RuleEdgeDTO edge : edgeMap.values()) {
            if (targetNodeUuid.equals(edge.getTargetNodeUuid()) && 
                sourceNodeUuid.equals(edge.getSourceNodeUuid())) {
                return edge;
            }
        }
        return null;
    }

    /**
     * 从源节点读取变量值
     * 支持两种数据源：1. 设备数据点  2. 全局变量
     */
    private Map<String, Double> readVariablesFromSources(RuleResponse rule) {
        Map<String, Double> variables = new HashMap<>();

        for (RuleResponse.RuleNodeDTO node : rule.getNodes()) {
            if (!"source".equals(node.getNodeType())) continue;

            try {
                JsonNode config = objectMapper.readTree(
                        node.getConfig() != null ? node.getConfig() : "{}");

                String varName = config.has("variable") ? config.get("variable").asText() : null;
                if (varName == null) continue;

                // 判断数据源类型：dataPoint 或 globalVariable
                String sourceType = config.has("sourceType") ? config.get("sourceType").asText() : "dataPoint";
                
                Double value = null;
                
                if ("globalVariable".equals(sourceType)) {
                    // 从全局变量表读取
                    String globalVarUuid = config.has("globalVarUuid") ? config.get("globalVarUuid").asText() : null;
                    value = readGlobalVariableValue(globalVarUuid);
                } else {
                    // 从设备数据点读取
                    String dataPointUuid = config.has("dataPointUuid") ? config.get("dataPointUuid").asText() : null;
                    value = readDataPointValue(dataPointUuid);
                }

                if (value != null) {
                    variables.put(varName, value);
                }
            } catch (Exception e) {
                log.warn("读取变量值失败: nodeUuid={}", node.getUuid(), e);
            }
        }

        return variables;
    }

    /**
     * 读取全局变量值
     * @param globalVarUuid 全局变量UUID
     * @return 变量值，如果不存在返回null
     */
    private Double readGlobalVariableValue(String globalVarUuid) {
        if (globalVarUuid == null || globalVarUuid.isEmpty()) {
            return null;
        }
        try {
            GlobalVariable gv = globalVariableService.findByUuid(globalVarUuid);
            if (gv != null && gv.getVariableValue() != null) {
                return Double.parseDouble(gv.getVariableValue());
            }
        } catch (NumberFormatException e) {
            log.warn("全局变量值不是数字: globalVarUuid={}", globalVarUuid);
        }
        return null;
    }

    /**
     * 读取数据点实际值（模拟实现）
     * @param dataPointUuid 数据点UUID
     * @return 数据点值，如果不存在返回随机值
     */
    private Double readDataPointValue(String dataPointUuid) {
        if (dataPointUuid == null || dataPointUuid.isEmpty()) {
            return null;
        }
        // TODO: 实现从设备读取实际数据点值
        // 目前返回随机模拟值
        double value = Math.random() * 100;
        log.debug("读取数据点模拟值: dataPointUuid={}, value={}", dataPointUuid, value);
        return value;
    }

    /**
     * 拓扑排序获取执行顺序
     */
    private List<String> topologicalSort(Set<String> allNodes,
                                         Map<String, List<String>> incomingMap,
                                         Map<String, List<String>> outgoingMap) {
        List<String> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Set<String> visiting = new HashSet<>();

        for (String node : allNodes) {
            if (!visited.contains(node)) {
                dfsTopological(node, visited, visiting, incomingMap, result);
            }
        }

        return result;
    }

    /**
     * 深度优先搜索拓扑排序
     */
    private void dfsTopological(String node, Set<String> visited, Set<String> visiting,
                                Map<String, List<String>> incomingMap, List<String> result) {
        if (visiting.contains(node)) {
            log.warn("规则节点存在循环依赖: node={}", node);
            return;
        }
        if (visited.contains(node)) return;

        visiting.add(node);

        // 先访问所有前置节点
        for (String incoming : incomingMap.getOrDefault(node, new ArrayList<>())) {
            dfsTopological(incoming, visited, visiting, incomingMap, result);
        }

        visiting.remove(node);
        visited.add(node);
        result.add(node);
    }
}
