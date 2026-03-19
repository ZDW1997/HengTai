package com.example.hengtai.dto;

import lombok.Data;
import java.util.List;

/**
 * Modbus写入寄存器请求DTO
 * 用于接收Modbus设备写入操作的参数和数据
 */
@Data
public class ModbusWriteRequest {
    
    /** 从站ID */
    private int slaveId = 1;
    
    /** 寄存器类型: HOLDING_REGISTER, COIL */
    private String registerType = "HOLDING_REGISTER";
    
    /** 起始地址 */
    private int startAddress = 0;
    
    /** 写入值列表 */
    private List<Integer> values;
    
    // Modbus TCP 连接参数
    private String host = "127.0.0.1";
    private int port = 502;
}
