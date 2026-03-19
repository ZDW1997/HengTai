package com.example.hengtai.controller;

/**
 * 规则引擎控制器
 * 处理规则的增删改查以及规则测试和执行操作
 */
import com.example.hengtai.common.Result;
import com.example.hengtai.dto.RuleExecuteResult;
import com.example.hengtai.dto.RuleRequest;
import com.example.hengtai.dto.RuleResponse;
import com.example.hengtai.service.RuleEngineService;
import com.example.hengtai.service.RuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rules")
public class RuleController {

    @Autowired
    private RuleService ruleService;

    @Autowired
    private RuleEngineService ruleEngineService;

    // 获取所有规则列表
    @GetMapping
    public Result<List<RuleResponse>> list() {
        List<RuleResponse> rules = ruleService.findAll();
        return Result.success(rules);
    }

    // 获取规则详情
    @GetMapping("/{uuid}")
    public Result<RuleResponse> getByUuid(@PathVariable String uuid) {
        RuleResponse rule = ruleService.findByUuid(uuid);
        if (rule == null) {
            return Result.error("规则不存在");
        }
        return Result.success(rule);
    }

    // 创建规则
    @PostMapping
    public Result<RuleResponse> create(@RequestBody RuleRequest request) {
        RuleResponse rule = ruleService.create(request);
        return Result.success(rule);
    }

    // 更新规则
    @PutMapping("/{uuid}")
    public Result<RuleResponse> update(@PathVariable String uuid, @RequestBody RuleRequest request) {
        RuleResponse rule = ruleService.update(uuid, request);
        if (rule == null) {
            return Result.error("规则不存在");
        }
        return Result.success(rule);
    }

    // 删除规则
    @DeleteMapping("/{uuid}")
    public Result<Void> delete(@PathVariable String uuid) {
        boolean success = ruleService.delete(uuid);
        if (!success) {
            return Result.error("规则不存在");
        }
        return Result.success();
    }

    // 规则测试接口（传入变量值）
    @PostMapping("/{uuid}/test")
    public Result<RuleExecuteResult> testRule(
            @PathVariable String uuid,
            @RequestBody Map<String, Double> variables) {
        RuleExecuteResult result = ruleEngineService.executeTest(uuid, variables);
        if (result.isSuccess()) {
            return Result.success(result);
        } else {
            return Result.error(result.getErrorMessage());
        }
    }

    // 规则执行接口（从实际数据点读取值）
    @PostMapping("/{uuid}/execute")
    public Result<RuleExecuteResult> executeRule(@PathVariable String uuid) {
        RuleExecuteResult result = ruleEngineService.execute(uuid);
        if (result.isSuccess()) {
            return Result.success(result);
        } else {
            return Result.error(result.getErrorMessage());
        }
    }
}
