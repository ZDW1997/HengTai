package com.example.hengtai.dto;

import lombok.Data;
import java.util.List;

/**
 * Modbus读取寄存器响应DTO
 * 用于返回Modbus设备读取操作的结果数据
 */
@Data
public class ModbusReadResponse {
    
    /** 是否成功 */
    private boolean success;
    
    /** 错误信息 */
    private String errorMessage;
    
    /** 从站ID */
    private int slaveId;
    
    /** 寄存器类型 */
    private String registerType;
    
    /** 起始地址 */
    private int startAddress;
    
    /** 寄存器值列表 */
    private List<Integer> values;
    
    public static ModbusReadResponse success(int slaveId, String registerType, int startAddress, List<Integer> values) {
        ModbusReadResponse response = new ModbusReadResponse();
        response.setSuccess(true);
        response.setSlaveId(slaveId);
        response.setRegisterType(registerType);
        response.setStartAddress(startAddress);
        response.setValues(values);
        return response;
    }
    
    public static ModbusReadResponse error(String errorMessage) {
        ModbusReadResponse response = new ModbusReadResponse();
        response.setSuccess(false);
        response.setErrorMessage(errorMessage);
        return response;
    }
}
