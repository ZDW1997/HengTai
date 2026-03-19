package com.example.hengtai.mapper;

/**
 * 规则执行日志数据访问层
 * 定义规则执行日志的数据库操作方法，包括插入和查询
 */
import com.example.hengtai.entity.RuleExecutionLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RuleExecutionLogMapper {

    /**
     * 插入执行日志
     */
    int insert(@Param("log") RuleExecutionLog log);

    /**
     * 根据规则 UUID 查询日志列表
     */
    List<RuleExecutionLog> findByRuleUuid(@Param("ruleUuid") String ruleUuid);

    /**
     * 查询最近的 N 条日志
     */
    List<RuleExecutionLog> findRecentLogs(@Param("limit") int limit);
}
