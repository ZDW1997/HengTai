package com.example.hengtai.service;

/**
 * 全局变量服务类
 * 处理全局变量的业务逻辑，包括增删改查操作
 */
import com.example.hengtai.entity.GlobalVariable;
import com.example.hengtai.mapper.GlobalVariableMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class GlobalVariableService {

    @Autowired
    private GlobalVariableMapper globalVariableMapper;

    public List<GlobalVariable> findAll() {
        return globalVariableMapper.findAll();
    }

    public GlobalVariable findByUuid(String uuid) {
        return globalVariableMapper.findByUuid(uuid);
    }

    public GlobalVariable findByVariableName(String variableName) {
        return globalVariableMapper.findByVariableName(variableName);
    }

    public GlobalVariable create(String variableName, String variableValue) {
        GlobalVariable globalVariable = new GlobalVariable();
        globalVariable.setUuid(UUID.randomUUID().toString());
        globalVariable.setVariableName(variableName);
        globalVariable.setVariableValue(variableValue);
        globalVariable.setUpdateTime(LocalDateTime.now());
        globalVariableMapper.insert(globalVariable);
        return globalVariable;
    }

    public GlobalVariable update(String uuid, String variableValue) {
        GlobalVariable globalVariable = globalVariableMapper.findByUuid(uuid);
        if (globalVariable == null) {
            return null;
        }
        globalVariable.setVariableValue(variableValue);
        globalVariable.setUpdateTime(LocalDateTime.now());
        globalVariableMapper.update(globalVariable);
        return globalVariable;
    }

    public boolean delete(String uuid) {
        return globalVariableMapper.deleteByUuid(uuid) > 0;
    }
}
