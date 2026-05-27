package com.example.dormdryer.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体类，对应数据库 user 表
 */
@Data
public class User {
    /** 用户ID，主键自增 */
    private Long id;
    /** 学号/工号（登录账号） */
    private String username;
    /** 密码（MD5加密存储） */
    private String password;
    /** 真实姓名 */
    private String realName;
    /** 手机号码 */
    private String phone;
    /** 角色：student=学生, admin=宿舍管理员, super_admin=系统管理员 */
    private String role;
    /** 宿舍楼号 */
    private String dormitory;
    /** 房间号 */
    private String room;
    /** 创建时间 */
    private Date createTime;
}
