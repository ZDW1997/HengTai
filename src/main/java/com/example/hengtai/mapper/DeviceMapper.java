package com.example.hengtai.mapper;

/**
 * 设备数据访问层
 * 定义设备的数据库操作方法，包括增删改查和级联查询
 */
import com.example.hengtai.entity.Device;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface DeviceMapper {

    void insert(Device device);

    Optional<Device> findByUuid(@Param("uuid") String uuid);

    Optional<Device> findById(@Param("id") Long id);

    List<Device> findAll();

    List<Device> findByPage(@Param("offset") int offset, @Param("limit") int limit);

    Long count();

    int update(Device device);

    int deleteByUuid(@Param("uuid") String uuid);

    /**
     * 查询设备及其所有寄存器组、数据点（级联查询）
     */
    Device findDeviceWithDetails(@Param("uuid") String uuid);
}
