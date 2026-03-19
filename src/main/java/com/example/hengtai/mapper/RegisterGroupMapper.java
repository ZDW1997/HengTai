package com.example.hengtai.mapper;

/**
 * 寄存器组数据访问层
 * 定义寄存器组的数据库操作方法，包括增删改查
 */
import com.example.hengtai.entity.RegisterGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RegisterGroupMapper {

    int insert(RegisterGroup registerGroup);

    RegisterGroup findByUuid(@Param("uuid") String uuid);

    List<RegisterGroup> findByDeviceUuid(@Param("deviceUuid") String deviceUuid);

    int update(RegisterGroup registerGroup);

    int deleteByUuid(@Param("uuid") String uuid);

    int deleteByDeviceUuid(@Param("deviceUuid") String deviceUuid);
}
