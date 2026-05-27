package com.example.dormdryer.mapper;

import com.example.dormdryer.entity.User;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 用户 Mapper 接口
 */
@Mapper
public interface UserMapper {

    /** 根据用户名查询用户（登录用） */
    User findByUsername(String username);

    /** 根据ID查询用户 */
    User findById(Long id);

    /** 注册新用户 */
    int insert(User user);

    /** 查询所有用户 */
    List<User> findAll();
}
