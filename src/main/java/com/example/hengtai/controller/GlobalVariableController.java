package com.example.hengtai.controller;

/**
 * 全局变量管理控制器
 * 处理全局变量的增删改查操作，用于规则引擎阈值配置
 */
import com.example.hengtai.common.Result;
import com.example.hengtai.entity.GlobalVariable;
import com.example.hengtai.service.GlobalVariableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 全局变量管理控制器
 */
@RestController
@RequestMapping("/api/global-variables")
public class GlobalVariableController {

    @Autowired
    private GlobalVariableService globalVariableService;

    /**
     * 获取所有全局变量
     * @return 全局变量列表
     */
    @GetMapping
    public Result<List<GlobalVariable>> findAll() {
        return Result.success(globalVariableService.findAll());
    }

    /**
     * 根据UUID获取全局变量
     * @param uuid 全局变量UUID
     * @return 全局变量
     */
    @GetMapping("/{uuid}")
    public Result<GlobalVariable> findByUuid(@PathVariable String uuid) {
        GlobalVariable gv = globalVariableService.findByUuid(uuid);
        if (gv == null) {
            return Result.error("全局变量不存在");
        }
        return Result.success(gv);
    }

    /**
     * 创建全局变量
     * @param request 请求参数 {variableName, variableValue}
     * @return 创建的全局变量
     */
    @PostMapping
    public Result<GlobalVariable> create(@RequestBody Map<String, String> request) {
        String variableName = request.get("variableName");
        String variableValue = request.get("variableValue");
        
        if (variableName == null || variableName.isEmpty()) {
            return Result.error("变量名称不能为空");
        }
        
        // 检查变量名是否已存在
        GlobalVariable existing = globalVariableService.findByVariableName(variableName);
        if (existing != null) {
            return Result.error("变量名称已存在");
        }
        
        GlobalVariable gv = globalVariableService.create(variableName, variableValue);
        return Result.success(gv);
    }

    /**
     * 更新全局变量
     * @param uuid 全局变量UUID
     * @param request 请求参数 {variableValue}
     * @return 更新后的全局变量
     */
    @PutMapping("/{uuid}")
    public Result<GlobalVariable> update(@PathVariable String uuid, @RequestBody Map<String, String> request) {
        String variableValue = request.get("variableValue");
        
        GlobalVariable updated = globalVariableService.update(uuid, variableValue);
        if (updated == null) {
            return Result.error("全局变量不存在");
        }
        return Result.success(updated);
    }

    /**
     * 删除全局变量
     * @param uuid 全局变量UUID
     * @return 操作结果
     */
    @DeleteMapping("/{uuid}")
    public Result<Void> delete(@PathVariable String uuid) {
        boolean success = globalVariableService.delete(uuid);
        if (!success) {
            return Result.error("删除失败");
        }
        return Result.success();
    }
}
