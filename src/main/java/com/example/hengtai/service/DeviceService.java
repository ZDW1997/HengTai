package com.example.hengtai.service;

/**
 * 设备管理服务类
 * 处理设备、寄存器组、数据点的业务逻辑，支持三级层级结构管理
 */
import com.example.hengtai.dto.*;
import com.example.hengtai.entity.DataPoint;
import com.example.hengtai.entity.Device;
import com.example.hengtai.entity.RegisterGroup;
import com.example.hengtai.mapper.DataPointMapper;
import com.example.hengtai.mapper.DeviceMapper;
import com.example.hengtai.mapper.RegisterGroupMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class DeviceService {

    private final DeviceMapper deviceMapper;
    private final RegisterGroupMapper registerGroupMapper;
    private final DataPointMapper dataPointMapper;

    public DeviceService(DeviceMapper deviceMapper, RegisterGroupMapper registerGroupMapper, DataPointMapper dataPointMapper) {
        this.deviceMapper = deviceMapper;
        this.registerGroupMapper = registerGroupMapper;
        this.dataPointMapper = dataPointMapper;
    }

    // ==================== 设备管理 (第一层) ====================

    @Transactional
    public DeviceResponse createDevice(DeviceRequest request) {
        log.info("创建设备: name={}", request.getName());
        Device device = new Device();
        device.setUuid(UUID.randomUUID().toString());
        device.setName(request.getName());
        device.setDescription(request.getDescription());
        device.setProtocol(request.getProtocol());
        device.setHost(request.getHost());
        device.setPort(request.getPort());
        device.setSlaveId(request.getSlaveId());
        device.setStatus(1);
        
        deviceMapper.insert(device);
        Device savedDevice = deviceMapper.findByUuid(device.getUuid()).orElse(device);
        log.info("设备创建成功: uuid={}", savedDevice.getUuid());
        return toDeviceResponse(savedDevice);
    }

    public PageResponse<DeviceResponse> getDeviceList(int page, int size) {
        log.debug("查询设备列表: page={}, size={}", page, size);
        int offset = (page - 1) * size;
        List<Device> devices = deviceMapper.findByPage(offset, size);
        Long total = deviceMapper.count();
        
        List<DeviceResponse> data = devices.stream()
            .map(this::toDeviceResponse)
            .toList();
        
        int pages = (int) Math.ceil((double) total / size);
        log.debug("设备列表查询完成: total={}, pages={}", total, pages);
        return new PageResponse<>(total, pages, page, size, data);
    }

    public DeviceResponse getDeviceByUuid(String uuid) {
        log.debug("查询设备: uuid={}", uuid);
        Device device = deviceMapper.findByUuid(uuid)
            .orElseThrow(() -> new RuntimeException("设备不存在: " + uuid));
        return toDeviceResponse(device);
    }

    @Transactional
    public DeviceResponse updateDevice(String uuid, DeviceRequest request) {
        log.info("更新设备: uuid={}", uuid);
        Device device = deviceMapper.findByUuid(uuid)
            .orElseThrow(() -> new RuntimeException("设备不存在: " + uuid));
        
        device.setName(request.getName());
        device.setDescription(request.getDescription());
        device.setProtocol(request.getProtocol());
        device.setHost(request.getHost());
        device.setPort(request.getPort());
        device.setSlaveId(request.getSlaveId());
        
        deviceMapper.update(device);
        log.info("设备更新成功: uuid={}", uuid);
        return toDeviceResponse(device);
    }

    @Transactional
    public void deleteDevice(String uuid) {
        log.info("删除设备: uuid={}", uuid);
        Device device = deviceMapper.findByUuid(uuid)
            .orElseThrow(() -> new RuntimeException("设备不存在: " + uuid));
        // 级联删除：先删除数据点，再删除寄存器组，最后删除设备
        List<RegisterGroup> groups = registerGroupMapper.findByDeviceUuid(uuid);
        for (RegisterGroup group : groups) {
            dataPointMapper.deleteByRegisterGroupUuid(group.getUuid());
        }
        registerGroupMapper.deleteByDeviceUuid(uuid);
        deviceMapper.deleteByUuid(uuid);
        log.info("设备删除成功: uuid={}", uuid);
    }

    // ==================== 寄存器组管理 (第二层) ====================

    @Transactional
    public RegisterGroupResponse createRegisterGroup(String deviceUuid, RegisterGroupRequest request) {
        log.info("创建寄存器组: deviceUuid={}, mbRegIdx={}", deviceUuid, request.getMbRegIdx());
        Device device = deviceMapper.findByUuid(deviceUuid)
            .orElseThrow(() -> new RuntimeException("设备不存在: " + deviceUuid));
        
        RegisterGroup group = new RegisterGroup();
        group.setUuid(UUID.randomUUID().toString());
        group.setDeviceUuid(deviceUuid);
        group.setMbRegIdx(request.getMbRegIdx());
        group.setMbRegNum(request.getMbRegNum());
        group.setMbRegType(request.getMbRegType());
        
        registerGroupMapper.insert(group);
        log.info("寄存器组创建成功: uuid={}", group.getUuid());
        return toRegisterGroupResponse(group);
    }

    public List<RegisterGroupResponse> getRegisterGroups(String deviceUuid) {
        log.debug("查询寄存器组: deviceUuid={}", deviceUuid);
        List<RegisterGroup> groups = registerGroupMapper.findByDeviceUuid(deviceUuid);
        return groups.stream().map(this::toRegisterGroupResponse).toList();
    }

    @Transactional
    public RegisterGroupResponse updateRegisterGroup(String deviceUuid, String registerUuid, RegisterGroupRequest request) {
        log.info("更新寄存器组: uuid={}", registerUuid);
        RegisterGroup group = registerGroupMapper.findByUuid(registerUuid);
        if (group == null || !group.getDeviceUuid().equals(deviceUuid)) {
            throw new RuntimeException("寄存器组不存在");
        }
        
        group.setMbRegIdx(request.getMbRegIdx());
        group.setMbRegNum(request.getMbRegNum());
        group.setMbRegType(request.getMbRegType());
        
        registerGroupMapper.update(group);
        log.info("寄存器组更新成功: uuid={}", registerUuid);
        return toRegisterGroupResponse(group);
    }

    @Transactional
    public void deleteRegisterGroup(String deviceUuid, String registerUuid) {
        log.info("删除寄存器组: uuid={}", registerUuid);
        RegisterGroup group = registerGroupMapper.findByUuid(registerUuid);
        if (group == null || !group.getDeviceUuid().equals(deviceUuid)) {
            throw new RuntimeException("寄存器组不存在");
        }
        // 级联删除数据点
        dataPointMapper.deleteByRegisterGroupUuid(registerUuid);
        registerGroupMapper.deleteByUuid(registerUuid);
        log.info("寄存器组删除成功: uuid={}", registerUuid);
    }

    // ==================== 数据点管理 (第三层) ====================

    @Transactional
    public DataPointResponse createDataPoint(String deviceUuid, String registerUuid, DataPointRequest request) {
        log.info("创建数据点: registerUuid={}, name={}", registerUuid, request.getName());
        RegisterGroup group = registerGroupMapper.findByUuid(registerUuid);
        if (group == null || !group.getDeviceUuid().equals(deviceUuid)) {
            throw new RuntimeException("寄存器组不存在");
        }
        
        DataPoint dataPoint = new DataPoint();
        dataPoint.setUuid(UUID.randomUUID().toString());
        dataPoint.setRegisterGroupUuid(registerUuid);
        dataPoint.setName(request.getName());
        dataPoint.setType(request.getType());
        dataPoint.setRegIdx(request.getRegIdx());
        dataPoint.setBitStart(request.getBitStart());
        dataPoint.setBitLength(request.getBitLength());
        
        dataPointMapper.insert(dataPoint);
        log.info("数据点创建成功: uuid={}", dataPoint.getUuid());
        return toDataPointResponse(dataPoint);
    }

    public List<DataPointResponse> getDataPoints(String deviceUuid, String registerUuid) {
        log.debug("查询数据点: registerUuid={}", registerUuid);
        RegisterGroup group = registerGroupMapper.findByUuid(registerUuid);
        if (group == null || !group.getDeviceUuid().equals(deviceUuid)) {
            throw new RuntimeException("寄存器组不存在");
        }
        
        List<DataPoint> dataPoints = dataPointMapper.findByRegisterGroupUuid(registerUuid);
        return dataPoints.stream().map(this::toDataPointResponse).toList();
    }

    @Transactional
    public DataPointResponse updateDataPoint(String deviceUuid, String registerUuid, String dataPointUuid, DataPointRequest request) {
        log.info("更新数据点: uuid={}", dataPointUuid);
        DataPoint dataPoint = dataPointMapper.findByUuid(dataPointUuid);
        if (dataPoint == null || !dataPoint.getRegisterGroupUuid().equals(registerUuid)) {
            throw new RuntimeException("数据点不存在");
        }
        
        RegisterGroup group = registerGroupMapper.findByUuid(registerUuid);
        if (group == null || !group.getDeviceUuid().equals(deviceUuid)) {
            throw new RuntimeException("寄存器组不存在");
        }
        
        dataPoint.setName(request.getName());
        dataPoint.setType(request.getType());
        dataPoint.setRegIdx(request.getRegIdx());
        dataPoint.setBitStart(request.getBitStart());
        dataPoint.setBitLength(request.getBitLength());
        
        dataPointMapper.update(dataPoint);
        log.info("数据点更新成功: uuid={}", dataPointUuid);
        return toDataPointResponse(dataPoint);
    }

    @Transactional
    public void deleteDataPoint(String deviceUuid, String registerUuid, String dataPointUuid) {
        log.info("删除数据点: uuid={}", dataPointUuid);
        DataPoint dataPoint = dataPointMapper.findByUuid(dataPointUuid);
        if (dataPoint == null || !dataPoint.getRegisterGroupUuid().equals(registerUuid)) {
            throw new RuntimeException("数据点不存在");
        }
        
        RegisterGroup group = registerGroupMapper.findByUuid(registerUuid);
        if (group == null || !group.getDeviceUuid().equals(deviceUuid)) {
            throw new RuntimeException("寄存器组不存在");
        }
        
        dataPointMapper.deleteByUuid(dataPointUuid);
        log.info("数据点删除成功: uuid={}", dataPointUuid);
    }

    // ==================== 辅助方法 ====================

    private DeviceResponse toDeviceResponse(Device device) {
        DeviceResponse response = new DeviceResponse();
        response.setId(device.getId());
        response.setUuid(device.getUuid());
        response.setName(device.getName());
        response.setDescription(device.getDescription());
        response.setProtocol(device.getProtocol());
        response.setHost(device.getHost());
        response.setPort(device.getPort());
        response.setSlaveId(device.getSlaveId());
        response.setStatus(device.getStatus());
        response.setCreateTime(device.getCreateTime());
        response.setUpdateTime(device.getUpdateTime());
        return response;
    }

    private RegisterGroupResponse toRegisterGroupResponse(RegisterGroup group) {
        RegisterGroupResponse response = new RegisterGroupResponse();
        response.setId(group.getId());
        response.setUuid(group.getUuid());
        response.setDeviceUuid(group.getDeviceUuid());
        response.setMbRegIdx(group.getMbRegIdx());
        response.setMbRegNum(group.getMbRegNum());
        response.setMbRegType(group.getMbRegType());
        response.setCreateTime(group.getCreateTime());
        return response;
    }

    private DataPointResponse toDataPointResponse(DataPoint dataPoint) {
        DataPointResponse response = new DataPointResponse();
        response.setId(dataPoint.getId());
        response.setUuid(dataPoint.getUuid());
        response.setRegisterGroupUuid(dataPoint.getRegisterGroupUuid());
        response.setName(dataPoint.getName());
        response.setType(dataPoint.getType());
        response.setRegIdx(dataPoint.getRegIdx());
        response.setBitStart(dataPoint.getBitStart());
        response.setBitLength(dataPoint.getBitLength());
        response.setCreateTime(dataPoint.getCreateTime());
        return response;
    }
}
