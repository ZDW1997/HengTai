package com.example.hengtai.controller;

/**
 * Modbus TCP通信控制器
 * 处理Modbus设备的读写操作和连接测试
 */
import com.example.hengtai.common.Result;
import com.example.hengtai.dto.ModbusReadRequest;
import com.example.hengtai.dto.ModbusReadResponse;
import com.example.hengtai.dto.ModbusWriteRequest;
import com.example.hengtai.service.ModbusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Modbus TCP 通信控制器
 */
@RestController
@RequestMapping("/api/modbus")
public class ModbusController {

    @Autowired
    private ModbusService modbusService;

    /**
     * 读取寄存器
     * @param request 读取请求
     * @return 读取结果
     */
    @PostMapping("/read")
    public Result<ModbusReadResponse> readRegisters(@RequestBody ModbusReadRequest request) {
        try {
            ModbusReadResponse response = modbusService.readRegisters(request);
            if (response.isSuccess()) {
                return Result.success(response);
            } else {
                return Result.error(response.getErrorMessage());
            }
        } catch (Exception e) {
            return Result.error("读取失败: " + e.getMessage());
        }
    }

    /**
     * 写入寄存器
     * @param request 写入请求
     * @return 写入结果
     */
    @PostMapping("/write")
    public Result<Map<String, Object>> writeRegisters(@RequestBody ModbusWriteRequest request) {
        try {
            modbusService.writeRegisters(request);
            
            Map<String, Object> result = new HashMap<>();
            result.put("slaveId", request.getSlaveId());
            result.put("registerType", request.getRegisterType());
            result.put("startAddress", request.getStartAddress());
            result.put("values", request.getValues());
            result.put("message", "写入成功");
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("写入失败: " + e.getMessage());
        }
    }

    /**
     * 测试连接
     * @param request 连接参数
     * @return 连接结果
     */
    @PostMapping("/test")
    public Result<Map<String, Object>> testConnection(@RequestBody ModbusReadRequest request) {
        try {
            // 尝试读取一个寄存器来测试连接
            request.setQuantity(1);
            ModbusReadResponse response = modbusService.readRegisters(request);
            
            Map<String, Object> result = new HashMap<>();
            if (response.isSuccess()) {
                result.put("connected", true);
                result.put("message", "连接成功");
                result.put("host", request.getHost());
                result.put("port", request.getPort());
                result.put("slaveId", request.getSlaveId());
                return Result.success(result);
            } else {
                result.put("connected", false);
                result.put("message", response.getErrorMessage());
                return Result.error(response.getErrorMessage());
            }
        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("connected", false);
            errorResult.put("message", e.getMessage());
            return Result.error("连接测试失败: " + e.getMessage());
        }
    }
}
