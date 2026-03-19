package com.example.hengtai.service;

/**
 * Modbus TCP通信服务类
 * 使用Jamod库实现Modbus设备的读写操作
 */
import com.example.hengtai.dto.ModbusReadRequest;
import com.example.hengtai.dto.ModbusReadResponse;
import com.example.hengtai.dto.ModbusWriteRequest;
import lombok.extern.slf4j.Slf4j;
import net.wimpi.modbus.ModbusException;
import net.wimpi.modbus.io.ModbusTCPTransaction;
import net.wimpi.modbus.msg.ReadCoilsRequest;
import net.wimpi.modbus.msg.ReadCoilsResponse;
import net.wimpi.modbus.msg.ReadInputRegistersRequest;
import net.wimpi.modbus.msg.ReadInputRegistersResponse;
import net.wimpi.modbus.msg.ReadMultipleRegistersRequest;
import net.wimpi.modbus.msg.ReadMultipleRegistersResponse;
import net.wimpi.modbus.msg.WriteCoilRequest;
import net.wimpi.modbus.msg.WriteMultipleRegistersRequest;
import net.wimpi.modbus.net.TCPMasterConnection;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * Modbus TCP 通信服务 (使用 Jamod 库)
 */
@Slf4j
@Service
public class ModbusService {

    /**
     * 读取寄存器
     * @param request 读取请求
     * @return 读取响应
     */
    public ModbusReadResponse readRegisters(ModbusReadRequest request) {
        log.info("Modbus读取寄存器: host={}, port={}, slaveId={}, registerType={}, startAddress={}, quantity={}",
                request.getHost(), request.getPort(), request.getSlaveId(),
                request.getRegisterType(), request.getStartAddress(), request.getQuantity());
        
        TCPMasterConnection connection = null;
        try {
            // 创建 TCP 连接
            InetAddress addr = InetAddress.getByName(request.getHost());
            connection = new TCPMasterConnection(addr);
            connection.setPort(request.getPort());
            connection.setTimeout(5000);
            connection.connect();
            log.debug("Modbus TCP连接成功: {}:{}", request.getHost(), request.getPort());

            // 根据寄存器类型执行读取
            List<Integer> values = new ArrayList<>();
            String registerType = request.getRegisterType();
            int slaveId = request.getSlaveId();
            int startAddress = request.getStartAddress();
            int quantity = request.getQuantity();

            switch (registerType) {
                case "HOLDING_REGISTER":
                    values = readHoldingRegisters(connection, slaveId, startAddress, quantity);
                    break;
                case "INPUT_REGISTER":
                    values = readInputRegisters(connection, slaveId, startAddress, quantity);
                    break;
                case "COIL":
                    values = readCoils(connection, slaveId, startAddress, quantity);
                    break;
                case "DISCRETE_INPUT":
                    // Jamod 1.2 不支持离散输入读取，使用线圈读取替代
                    values = readCoils(connection, slaveId, startAddress, quantity);
                    break;
                default:
                    log.error("不支持的寄存器类型: {}", registerType);
                    return ModbusReadResponse.error("不支持的寄存器类型: " + registerType);
            }

            log.info("Modbus读取成功: 读取到 {} 个值", values.size());
            return ModbusReadResponse.success(slaveId, registerType, startAddress, values);

        } catch (Exception e) {
            log.error("Modbus通信错误: host={}, port={}, error={}", request.getHost(), request.getPort(), e.getMessage());
            return ModbusReadResponse.error("Modbus 通信错误: " + e.getMessage());
        } finally {
            if (connection != null && connection.isConnected()) {
                connection.close();
                log.debug("Modbus TCP连接关闭");
            }
        }
    }

    /**
     * 写入寄存器
     * @param request 写入请求
     * @return 是否成功
     */
    public boolean writeRegisters(ModbusWriteRequest request) {
        log.info("Modbus写入寄存器: host={}, port={}, slaveId={}, registerType={}, startAddress={}, values={}",
                request.getHost(), request.getPort(), request.getSlaveId(),
                request.getRegisterType(), request.getStartAddress(), request.getValues());
        
        TCPMasterConnection connection = null;
        try {
            // 创建 TCP 连接
            InetAddress addr = InetAddress.getByName(request.getHost());
            connection = new TCPMasterConnection(addr);
            connection.setPort(request.getPort());
            connection.setTimeout(5000);
            connection.connect();
            log.debug("Modbus TCP连接成功: {}:{}", request.getHost(), request.getPort());

            String registerType = request.getRegisterType();
            int slaveId = request.getSlaveId();
            int startAddress = request.getStartAddress();
            List<Integer> values = request.getValues();

            if (values == null || values.isEmpty()) {
                throw new IllegalArgumentException("写入值不能为空");
            }

            boolean result;
            switch (registerType) {
                case "HOLDING_REGISTER":
                    result = writeHoldingRegisters(connection, slaveId, startAddress, values);
                    break;
                case "COIL":
                    result = writeCoils(connection, slaveId, startAddress, values);
                    break;
                default:
                    log.error("不支持的写入寄存器类型: {}", registerType);
                    throw new IllegalArgumentException("不支持的写入寄存器类型: " + registerType);
            }

            log.info("Modbus写入成功: result={}", result);
            return result;

        } catch (Exception e) {
            log.error("Modbus写入失败: host={}, port={}, error={}", request.getHost(), request.getPort(), e.getMessage());
            throw new RuntimeException("写入失败: " + e.getMessage(), e);
        } finally {
            if (connection != null && connection.isConnected()) {
                connection.close();
                log.debug("Modbus TCP连接关闭");
            }
        }
    }

    /**
     * 读取保持寄存器
     */
    private List<Integer> readHoldingRegisters(TCPMasterConnection connection, int slaveId, int startAddress, int quantity)
            throws ModbusException {
        log.debug("读取保持寄存器: slaveId={}, startAddress={}, quantity={}", slaveId, startAddress, quantity);
        ReadMultipleRegistersRequest request = new ReadMultipleRegistersRequest(startAddress, quantity);
        request.setUnitID(slaveId);
        
        ModbusTCPTransaction transaction = new ModbusTCPTransaction(connection);
        transaction.setRequest(request);
        transaction.execute();
        
        ReadMultipleRegistersResponse response = (ReadMultipleRegistersResponse) transaction.getResponse();
        
        List<Integer> values = new ArrayList<>();
        if (response != null) {
            for (int i = 0; i < response.getWordCount(); i++) {
                values.add(response.getRegisterValue(i));
            }
        }
        return values;
    }

    /**
     * 读取输入寄存器
     */
    private List<Integer> readInputRegisters(TCPMasterConnection connection, int slaveId, int startAddress, int quantity)
            throws ModbusException {
        log.debug("读取输入寄存器: slaveId={}, startAddress={}, quantity={}", slaveId, startAddress, quantity);
        ReadInputRegistersRequest request = new ReadInputRegistersRequest(startAddress, quantity);
        request.setUnitID(slaveId);
        
        ModbusTCPTransaction transaction = new ModbusTCPTransaction(connection);
        transaction.setRequest(request);
        transaction.execute();
        
        ReadInputRegistersResponse response = (ReadInputRegistersResponse) transaction.getResponse();
        
        List<Integer> values = new ArrayList<>();
        if (response != null) {
            for (int i = 0; i < response.getWordCount(); i++) {
                values.add(response.getRegisterValue(i));
            }
        }
        return values;
    }

    /**
     * 读取线圈
     */
    private List<Integer> readCoils(TCPMasterConnection connection, int slaveId, int startAddress, int quantity)
            throws ModbusException {
        log.debug("读取线圈: slaveId={}, startAddress={}, quantity={}", slaveId, startAddress, quantity);
        ReadCoilsRequest request = new ReadCoilsRequest(startAddress, quantity);
        request.setUnitID(slaveId);
        
        ModbusTCPTransaction transaction = new ModbusTCPTransaction(connection);
        transaction.setRequest(request);
        transaction.execute();
        
        ReadCoilsResponse response = (ReadCoilsResponse) transaction.getResponse();
        
        List<Integer> values = new ArrayList<>();
        if (response != null) {
            for (int i = 0; i < quantity; i++) {
                values.add(response.getCoilStatus(i) ? 1 : 0);
            }
        }
        return values;
    }

    /**
     * 写入保持寄存器
     */
    private boolean writeHoldingRegisters(TCPMasterConnection connection, int slaveId, int startAddress, List<Integer> values)
            throws ModbusException {
        log.debug("写入保持寄存器: slaveId={}, startAddress={}, values={}", slaveId, startAddress, values);
        net.wimpi.modbus.procimg.SimpleRegister[] registers = new net.wimpi.modbus.procimg.SimpleRegister[values.size()];
        for (int i = 0; i < values.size(); i++) {
            registers[i] = new net.wimpi.modbus.procimg.SimpleRegister(values.get(i));
        }
        
        WriteMultipleRegistersRequest request = new WriteMultipleRegistersRequest(startAddress, registers);
        request.setUnitID(slaveId);
        
        ModbusTCPTransaction transaction = new ModbusTCPTransaction(connection);
        transaction.setRequest(request);
        transaction.execute();
        
        return transaction.getResponse() != null;
    }

    /**
     * 写入线圈
     */
    private boolean writeCoils(TCPMasterConnection connection, int slaveId, int startAddress, List<Integer> values)
            throws ModbusException {
        log.debug("写入线圈: slaveId={}, startAddress={}, values={}", slaveId, startAddress, values);
        // Jamod 不支持批量写入线圈，逐个写入
        for (int i = 0; i < values.size(); i++) {
            WriteCoilRequest request = new WriteCoilRequest(startAddress + i, values.get(i) != 0);
            request.setUnitID(slaveId);
            
            ModbusTCPTransaction transaction = new ModbusTCPTransaction(connection);
            transaction.setRequest(request);
            transaction.execute();
            
            if (transaction.getResponse() == null) {
                log.warn("写入线圈失败: address={}", startAddress + i);
                return false;
            }
        }
        return true;
    }
}
