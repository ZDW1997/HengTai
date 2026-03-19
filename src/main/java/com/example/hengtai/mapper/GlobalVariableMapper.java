package com.example.hengtai.mapper;

/**
 * 全局变量数据访问层
 * 定义全局变量的数据库操作方法，包括增删改查
 */
import com.example.hengtai.entity.GlobalVariable;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GlobalVariableMapper {

    List<GlobalVariable> findAll();

    GlobalVariable findByUuid(@Param("uuid") String uuid);

    GlobalVariable findByVariableName(@Param("variableName") String variableName);

    int insert(GlobalVariable globalVariable);

    int update(GlobalVariable globalVariable);

    int deleteByUuid(@Param("uuid") String uuid);
}
