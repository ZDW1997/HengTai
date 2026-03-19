package com.example.hengtai.mapper;

/**
 * 数据点数据访问层
 * 定义数据点的数据库操作方法，包括增删改查
 */
import com.example.hengtai.entity.DataPoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DataPointMapper {

    int insert(DataPoint dataPoint);

    DataPoint findByUuid(@Param("uuid") String uuid);

    List<DataPoint> findByRegisterGroupUuid(@Param("registerGroupUuid") String registerGroupUuid);

    int update(DataPoint dataPoint);

    int deleteByUuid(@Param("uuid") String uuid);

    int deleteByRegisterGroupUuid(@Param("registerGroupUuid") String registerGroupUuid);
}
