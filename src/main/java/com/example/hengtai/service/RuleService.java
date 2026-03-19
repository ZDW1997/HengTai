package com.example.hengtai.service;

/**
 * 规则管理服务类
 * 处理规则的增删改查业务逻辑，包括节点和边的级联操作
 */
import com.example.hengtai.dto.RuleRequest;
import com.example.hengtai.dto.RuleResponse;
import com.example.hengtai.entity.Rule;
import com.example.hengtai.entity.RuleEdge;
import com.example.hengtai.entity.RuleNode;
import com.example.hengtai.mapper.RuleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RuleService {

    @Autowired
    private RuleMapper ruleMapper;

    // 查询所有规则（不含详情）
    public List<RuleResponse> findAll() {
        List<Rule> rules = ruleMapper.findAll();
        return rules.stream().map(this::convertToSimpleResponse).collect(Collectors.toList());
    }

    // 查询规则详情（含节点和连接）
    public RuleResponse findByUuid(String uuid) {
        Rule rule = ruleMapper.findByUuid(uuid);
        if (rule == null) {
            return null;
        }
        return convertToFullResponse(rule);
    }

    // 创建规则
    @Transactional
    public RuleResponse create(RuleRequest request) {
        // 创建规则主体
        Rule rule = new Rule();
        rule.setUuid(UUID.randomUUID().toString());
        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        rule.setDeviceUuid(request.getDeviceUuid());
        rule.setVersion(1);
        rule.setCreateTime(LocalDateTime.now());
        rule.setUpdateTime(LocalDateTime.now());
        ruleMapper.insert(rule);

        // 保存节点
        if (request.getNodes() != null) {
            for (RuleRequest.RuleNodeDTO nodeDTO : request.getNodes()) {
                RuleNode node = new RuleNode();
                node.setUuid(nodeDTO.getUuid() != null ? nodeDTO.getUuid() : UUID.randomUUID().toString());
                node.setRuleUuid(rule.getUuid());
                node.setNodeType(nodeDTO.getNodeType());
                node.setNodeName(nodeDTO.getNodeName());
                node.setPosX(nodeDTO.getPosX());
                node.setPosY(nodeDTO.getPosY());
                node.setConfig(nodeDTO.getConfig());
                node.setCreateTime(LocalDateTime.now());
                ruleMapper.insertNode(node);
            }
        }

        // 保存边（连接线）
        if (request.getEdges() != null) {
            for (RuleRequest.RuleEdgeDTO edgeDTO : request.getEdges()) {
                RuleEdge edge = new RuleEdge();
                edge.setUuid(edgeDTO.getUuid() != null ? edgeDTO.getUuid() : UUID.randomUUID().toString());
                edge.setRuleUuid(rule.getUuid());
                edge.setSourceNodeUuid(edgeDTO.getSourceNodeUuid());
                edge.setTargetNodeUuid(edgeDTO.getTargetNodeUuid());
                edge.setSourcePort(edgeDTO.getSourcePort());
                edge.setTargetPort(edgeDTO.getTargetPort());
                edge.setCreateTime(LocalDateTime.now());
                ruleMapper.insertEdge(edge);
            }
        }

        return convertToFullResponse(rule);
    }

    // 更新规则
    @Transactional
    public RuleResponse update(String uuid, RuleRequest request) {
        Rule rule = ruleMapper.findByUuid(uuid);
        if (rule == null) {
            return null;
        }

        // 更新规则主体
        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setStatus(request.getStatus());
        rule.setDeviceUuid(request.getDeviceUuid());
        rule.setUpdateTime(LocalDateTime.now());
        
        int updated = ruleMapper.update(rule);
        if (updated == 0) {
            throw new RuntimeException("规则已被其他用户修改，请刷新后重试");
        }

        // 删除旧节点和边
        ruleMapper.deleteNodesByRuleUuid(uuid);
        ruleMapper.deleteEdgesByRuleUuid(uuid);

        // 保存新节点
        if (request.getNodes() != null) {
            for (RuleRequest.RuleNodeDTO nodeDTO : request.getNodes()) {
                RuleNode node = new RuleNode();
                node.setUuid(nodeDTO.getUuid() != null ? nodeDTO.getUuid() : UUID.randomUUID().toString());
                node.setRuleUuid(uuid);
                node.setNodeType(nodeDTO.getNodeType());
                node.setNodeName(nodeDTO.getNodeName());
                node.setPosX(nodeDTO.getPosX());
                node.setPosY(nodeDTO.getPosY());
                node.setConfig(nodeDTO.getConfig());
                node.setCreateTime(LocalDateTime.now());
                ruleMapper.insertNode(node);
            }
        }

        // 保存新边
        if (request.getEdges() != null) {
            for (RuleRequest.RuleEdgeDTO edgeDTO : request.getEdges()) {
                RuleEdge edge = new RuleEdge();
                edge.setUuid(edgeDTO.getUuid() != null ? edgeDTO.getUuid() : UUID.randomUUID().toString());
                edge.setRuleUuid(uuid);
                edge.setSourceNodeUuid(edgeDTO.getSourceNodeUuid());
                edge.setTargetNodeUuid(edgeDTO.getTargetNodeUuid());
                edge.setSourcePort(edgeDTO.getSourcePort());
                edge.setTargetPort(edgeDTO.getTargetPort());
                edge.setCreateTime(LocalDateTime.now());
                ruleMapper.insertEdge(edge);
            }
        }

        return findByUuid(uuid);
    }

    // 删除规则
    @Transactional
    public boolean delete(String uuid) {
        ruleMapper.deleteNodesByRuleUuid(uuid);
        ruleMapper.deleteEdgesByRuleUuid(uuid);
        return ruleMapper.deleteByUuid(uuid) > 0;
    }

    // 转换为简单响应（列表用）
    private RuleResponse convertToSimpleResponse(Rule rule) {
        RuleResponse response = new RuleResponse();
        response.setUuid(rule.getUuid());
        response.setName(rule.getName());
        response.setDescription(rule.getDescription());
        response.setStatus(rule.getStatus());
        response.setDeviceUuid(rule.getDeviceUuid());
        response.setVersion(rule.getVersion());
        response.setCreateTime(rule.getCreateTime());
        response.setUpdateTime(rule.getUpdateTime());
        return response;
    }

    // 转换为完整响应（详情用）
    private RuleResponse convertToFullResponse(Rule rule) {
        RuleResponse response = convertToSimpleResponse(rule);
        
        // 加载节点
        List<RuleNode> nodes = ruleMapper.findNodesByRuleUuid(rule.getUuid());
        List<RuleResponse.RuleNodeDTO> nodeDTOs = new ArrayList<>();
        for (RuleNode node : nodes) {
            RuleResponse.RuleNodeDTO dto = new RuleResponse.RuleNodeDTO();
            dto.setUuid(node.getUuid());
            dto.setNodeType(node.getNodeType());
            dto.setNodeName(node.getNodeName());
            dto.setPosX(node.getPosX());
            dto.setPosY(node.getPosY());
            dto.setConfig(node.getConfig());
            nodeDTOs.add(dto);
        }
        response.setNodes(nodeDTOs);

        // 加载边
        List<RuleEdge> edges = ruleMapper.findEdgesByRuleUuid(rule.getUuid());
        List<RuleResponse.RuleEdgeDTO> edgeDTOs = new ArrayList<>();
        for (RuleEdge edge : edges) {
            RuleResponse.RuleEdgeDTO dto = new RuleResponse.RuleEdgeDTO();
            dto.setUuid(edge.getUuid());
            dto.setSourceNodeUuid(edge.getSourceNodeUuid());
            dto.setTargetNodeUuid(edge.getTargetNodeUuid());
            dto.setSourcePort(edge.getSourcePort());
            dto.setTargetPort(edge.getTargetPort());
            edgeDTOs.add(dto);
        }
        response.setEdges(edgeDTOs);

        return response;
    }
}
