package com.example.dormdryer.entity;

import lombok.Data;
import java.util.Date;

/**
 * 烘干机设备实体类，对应数据库 dryer 表
 */
@Data
public class Dryer {
    /** 设备ID，主键自增 */
    private Long id;
    /** 设备编号（如DR-001） */
    private String dryerNo;
    /** 设备位置（如：1号宿舍楼1层洗衣房） */
    private String location;
    /** 设备状态：0=空闲, 1=使用中, 2=已预约, 3=故障 */
    private Integer status;
    /** 品牌 */
    private String brand;
    /** 型号 */
    private String model;
    /** 购买日期 */
    private Date purchaseDate;
    /** 设备描述 */
    private String description;
    /** 创建时间 */
    private Date createTime;

    /** 获取状态的中文描述（用于页面显示） */
    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "空闲";
            case 1: return "使用中";
            case 2: return "已预约";
            case 3: return "故障";
            default: return "未知";
        }
    }

    /** 获取状态对应的Bootstrap徽章颜色类名（用于页面显示） */
    public String getStatusBadgeClass() {
        if (status == null) return "bg-secondary";
        switch (status) {
            case 0: return "bg-success";   // 绿色=空闲
            case 1: return "bg-primary";   // 蓝色=使用中
            case 2: return "bg-warning";   // 黄色=已预约
            case 3: return "bg-danger";    // 红色=故障
            default: return "bg-secondary";
        }
    }
}
