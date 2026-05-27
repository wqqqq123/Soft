package com.example.dormdryer.entity;

import lombok.Data;
import java.util.Date;

/**
 * 故障报修实体类，对应数据库 fault_report 表
 */
@Data
public class FaultReport {
    /** 报修ID，主键自增 */
    private Long id;
    /** 报修用户ID */
    private Long userId;
    /** 设备ID */
    private Long dryerId;
    /** 故障描述 */
    private String description;
    /** 处理状态：0=待处理, 1=处理中, 2=已解决 */
    private Integer status;
    /** 报修时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ==================== 关联字段（非数据库字段，用于页面展示） ====================
    /** 用户名（关联查询） */
    private String realName;
    /** 设备编号（关联查询） */
    private String dryerNo;
    /** 设备位置（关联查询） */
    private String location;

    /** 获取处理状态的中文描述 */
    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待处理";
            case 1: return "处理中";
            case 2: return "已解决";
            default: return "未知";
        }
    }

    /** 获取处理状态对应的Bootstrap徽章颜色类名 */
    public String getStatusBadgeClass() {
        if (status == null) return "bg-secondary";
        switch (status) {
            case 0: return "bg-warning";   // 黄色=待处理
            case 1: return "bg-info";      // 青色=处理中
            case 2: return "bg-success";   // 绿色=已解决
            default: return "bg-secondary";
        }
    }
}
