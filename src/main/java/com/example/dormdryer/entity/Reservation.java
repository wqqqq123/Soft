package com.example.dormdryer.entity;

import lombok.Data;
import java.util.Date;

/**
 * 预约实体类，对应数据库 reservation 表
 */
@Data
public class Reservation {
    /** 预约ID，主键自增 */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 设备ID */
    private Long dryerId;
    /** 预约时间 */
    private Date reserveTime;
    /** 预约状态：0=待使用, 1=已完成, 2=已取消 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;

    // ==================== 关联字段（非数据库字段，用于页面展示） ====================
    /** 用户名（关联查询） */
    private String realName;
    /** 设备编号（关联查询） */
    private String dryerNo;
    /** 设备位置（关联查询） */
    private String location;

    /** 获取预约状态的中文描述 */
    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待使用";
            case 1: return "已完成";
            case 2: return "已取消";
            default: return "未知";
        }
    }

    /** 获取预约状态对应的Bootstrap徽章颜色类名 */
    public String getStatusBadgeClass() {
        if (status == null) return "bg-secondary";
        switch (status) {
            case 0: return "bg-info";      // 青色=待使用
            case 1: return "bg-success";   // 绿色=已完成
            case 2: return "bg-secondary"; // 灰色=已取消
            default: return "bg-secondary";
        }
    }
}
