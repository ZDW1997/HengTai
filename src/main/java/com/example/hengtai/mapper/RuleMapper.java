package com.example.hengtai.mapper;

/**
 * 规则数据访问层
 * 定义规则、规则节点、规则边的数据库操作方法
 */
import com.example.hengtai.entity.Rule;
import com.example.hengtai.entity.RuleEdge;
import com.example.hengtai.entity.RuleNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RuleMapper {

    // ==================== Rule ====================
    
    List<Rule> findAll();

    Rule findByUuid(@Param("uuid") String uuid);

    int insert(Rule rule);

    int update(Rule rule);

    int deleteByUuid(@Param("uuid") String uuid);

    // ==================== RuleNode ====================

    List<RuleNode> findNodesByRuleUuid(@Param("ruleUuid") String ruleUuid);

    int insertNode(RuleNode node);

    int deleteNodesByRuleUuid(@Param("ruleUuid") String ruleUuid);

    // ==================== RuleEdge ====================

    List<RuleEdge> findEdgesByRuleUuid(@Param("ruleUuid") String ruleUuid);

    int insertEdge(RuleEdge edge);

    int deleteEdgesByRuleUuid(@Param("ruleUuid") String ruleUuid);
}
