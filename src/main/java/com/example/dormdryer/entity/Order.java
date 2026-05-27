package com.example.dormdryer.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单实体类，对应数据库 order 表
 */
@Data
public class Order {
    /** 订单ID，主键自增 */
    private Long id;
    /** 订单编号（唯一，如ORD20240501001） */
    private String orderNo;
    /** 用户ID */
    private Long userId;
    /** 设备ID */
    private Long dryerId;
    /** 开始时间 */
    private Date startTime;
    /** 结束时间 */
    private Date endTime;
    /** 烘干时长（分钟） */
    private Integer duration;
    /** 金额（元） */
    private BigDecimal amount;
    /** 订单状态：0=待支付, 1=已支付(使用中), 2=已完成, 3=已取消 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;

    /** 获取订单状态的中文描述 */
    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待支付";
            case 1: return "使用中";
            case 2: return "已完成";
            case 3: return "已取消";
            default: return "未知";
        }
    }

    /** 获取订单状态对应的Bootstrap徽章颜色类名 */
    public String getStatusBadgeClass() {
        if (status == null) return "bg-secondary";
        switch (status) {
            case 0: return "bg-warning";   // 黄色=待支付
            case 1: return "bg-primary";   // 蓝色=使用中
            case 2: return "bg-success";   // 绿色=已完成
            case 3: return "bg-secondary"; // 灰色=已取消
            default: return "bg-secondary";
        }
    }
}
