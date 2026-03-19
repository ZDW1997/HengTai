package com.example.hengtai.dto;

import lombok.Data;

/**
 * Modbus读取寄存器请求DTO
 * 用于接收Modbus设备读取操作的参数配置
 */
@Data
public class ModbusReadRequest {
    
    /** 从站ID */
    private int slaveId = 1;
    
    /** 寄存器类型: HOLDING_REGISTER, INPUT_REGISTER, COIL, DISCRETE_INPUT */
    private String registerType = "HOLDING_REGISTER";
    
    /** 起始地址 */
    private int startAddress = 0;
    
    /** 读取数量 */
    private int quantity = 10;
    
    // Modbus TCP 连接参数
    private String host = "127.0.0.1";
    private int port = 502;
}
