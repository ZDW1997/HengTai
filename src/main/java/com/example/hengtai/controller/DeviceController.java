package com.example.hengtai.controller;

/**
 * 设备管理控制器
 * 处理设备、寄存器组、数据点的CRUD操作，支持三级层级结构管理
 */
import com.example.hengtai.common.Result;
import com.example.hengtai.dto.*;
import com.example.hengtai.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/device")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    // ==================== 设备管理 (第一层) ====================

    /**
     * 创建设备
     */
    @PostMapping
    public Result<DeviceResponse> createDevice(@Valid @RequestBody DeviceRequest request) {
        DeviceResponse response = deviceService.createDevice(request);
        return Result.success(response);
    }

    /**
     * 查询设备列表（分页）
     */
    @GetMapping
    public Result<PageResponse<DeviceResponse>> getDeviceList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<DeviceResponse> response = deviceService.getDeviceList(page, size);
        return Result.success(response);
    }

    /**
     * 查询单个设备
     */
    @GetMapping("/{uuid}")
    public Result<DeviceResponse> getDevice(@PathVariable String uuid) {
        DeviceResponse response = deviceService.getDeviceByUuid(uuid);
        return Result.success(response);
    }

    /**
     * 更新设备
     */
    @PostMapping("/{uuid}/update")
    public Result<DeviceResponse> updateDevice(
            @PathVariable String uuid,
            @Valid @RequestBody DeviceRequest request) {
        DeviceResponse response = deviceService.updateDevice(uuid, request);
        return Result.success(response);
    }

    /**
     * 删除设备
     */
    @PostMapping("/{uuid}/delete")
    public Result<Void> deleteDevice(@PathVariable String uuid) {
        deviceService.deleteDevice(uuid);
        return Result.success();
    }

    // ==================== 寄存器组管理 (第二层) ====================

    /**
     * 创建寄存器组
     */
    @PostMapping("/{deviceUuid}/register")
    public Result<RegisterGroupResponse> createRegisterGroup(
            @PathVariable String deviceUuid,
            @Valid @RequestBody RegisterGroupRequest request) {
        RegisterGroupResponse response = deviceService.createRegisterGroup(deviceUuid, request);
        return Result.success(response);
    }

    /**
     * 查询寄存器组列表
     */
    @GetMapping("/{deviceUuid}/register")
    public Result<List<RegisterGroupResponse>> getRegisterGroups(@PathVariable String deviceUuid) {
        List<RegisterGroupResponse> response = deviceService.getRegisterGroups(deviceUuid);
        return Result.success(response);
    }

    /**
     * 更新寄存器组
     */
    @PostMapping("/{deviceUuid}/register/{registerUuid}/update")
    public Result<RegisterGroupResponse> updateRegisterGroup(
            @PathVariable String deviceUuid,
            @PathVariable String registerUuid,
            @Valid @RequestBody RegisterGroupRequest request) {
        RegisterGroupResponse response = deviceService.updateRegisterGroup(deviceUuid, registerUuid, request);
        return Result.success(response);
    }

    /**
     * 删除寄存器组
     */
    @PostMapping("/{deviceUuid}/register/{registerUuid}/delete")
    public Result<Void> deleteRegisterGroup(
            @PathVariable String deviceUuid,
            @PathVariable String registerUuid) {
        deviceService.deleteRegisterGroup(deviceUuid, registerUuid);
        return Result.success();
    }

    // ==================== 数据点管理 (第三层) ====================

    /**
     * 创建数据点
     */
    @PostMapping("/{deviceUuid}/register/{registerUuid}/datapoint")
    public Result<DataPointResponse> createDataPoint(
            @PathVariable String deviceUuid,
            @PathVariable String registerUuid,
            @Valid @RequestBody DataPointRequest request) {
        DataPointResponse response = deviceService.createDataPoint(deviceUuid, registerUuid, request);
        return Result.success(response);
    }

    /**
     * 查询数据点列表
     */
    @GetMapping("/{deviceUuid}/register/{registerUuid}/datapoint")
    public Result<List<DataPointResponse>> getDataPoints(
            @PathVariable String deviceUuid,
            @PathVariable String registerUuid) {
        List<DataPointResponse> response = deviceService.getDataPoints(deviceUuid, registerUuid);
        return Result.success(response);
    }

    /**
     * 更新数据点
     */
    @PostMapping("/{deviceUuid}/register/{registerUuid}/datapoint/{dataPointUuid}/update")
    public Result<DataPointResponse> updateDataPoint(
            @PathVariable String deviceUuid,
            @PathVariable String registerUuid,
            @PathVariable String dataPointUuid,
            @Valid @RequestBody DataPointRequest request) {
        DataPointResponse response = deviceService.updateDataPoint(deviceUuid, registerUuid, dataPointUuid, request);
        return Result.success(response);
    }

    /**
     * 删除数据点
     */
    @PostMapping("/{deviceUuid}/register/{registerUuid}/datapoint/{dataPointUuid}/delete")
    public Result<Void> deleteDataPoint(
            @PathVariable String deviceUuid,
            @PathVariable String registerUuid,
            @PathVariable String dataPointUuid) {
        deviceService.deleteDataPoint(deviceUuid, registerUuid, dataPointUuid);
        return Result.success();
    }
}
