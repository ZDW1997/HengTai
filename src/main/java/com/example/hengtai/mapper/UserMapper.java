package com.example.hengtai.mapper;

/**
 * 用户数据访问层
 * 定义用户的数据库查询方法，用于登录认证
 */
import com.example.hengtai.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

@Mapper
public interface UserMapper {


    Optional<User> findByUsername(@Param("username") String username);


    Optional<User> findById(@Param("id") Long id);

}
