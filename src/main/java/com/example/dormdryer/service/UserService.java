package com.example.dormdryer.service;

import com.example.dormdryer.entity.User;
import com.example.dormdryer.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;

/**
 * 用户业务逻辑层
 */
@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    /**
     * 用户登录
     * @param username 学号/工号
     * @param password 明文密码
     * @return 登录成功返回用户对象，失败返回 null
     */
    public User login(String username, String password) {
        // 根据用户名查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return null; // 用户不存在
        }
        // 将输入的密码进行MD5加密，然后与数据库中的密码比对
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!md5Password.equals(user.getPassword())) {
            return null; // 密码错误
        }
        // 登录成功，返回用户信息（不返回密码）
        user.setPassword(null);
        return user;
    }

    /**
     * 用户注册（仅限学生角色）
     * @param user 用户信息（密码需是明文，此处会加密）
     * @return 注册成功返回用户对象，失败返回 null
     */
    public User register(User user) {
        // 检查用户名是否已存在
        User existUser = userMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            return null; // 用户名已存在
        }
        // 密码使用MD5加密存储
        user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes()));
        // 角色固定为学生
        user.setRole("student");
        // 插入数据库
        userMapper.insert(user);
        // 返回用户（不返回密码）
        user.setPassword(null);
        return user;
    }

    /**
     * 根据用户ID查询用户
     * @param id 用户ID
     * @return 用户对象
     */
    public User findById(Long id) {
        User user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return user;
    }
}
