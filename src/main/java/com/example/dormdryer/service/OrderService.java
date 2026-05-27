package com.example.dormdryer.service;

import com.example.dormdryer.entity.Dryer;
import com.example.dormdryer.entity.Order;
import com.example.dormdryer.mapper.DryerMapper;
import com.example.dormdryer.mapper.OrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 订单业务逻辑层
 */
@Service
public class OrderService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private DryerMapper dryerMapper;

    /** 订单状态常量 */
    public static final int STATUS_UNPAID = 0;   // 待支付
    public static final int STATUS_PAID = 1;     // 已支付（使用中）
    public static final int STATUS_FINISHED = 2; // 已完成
    public static final int STATUS_CANCELLED = 3; // 已取消

    /** 计费规则：每30分钟0.5元 */
    private static final BigDecimal PRICE_PER_30MIN = new BigDecimal("0.50");

    /**
     * 计算烘干费用
     * 规则：0.5元/30分钟，不足30分钟按30分钟计算
     * @param durationMinutes 烘干时长（分钟）
     * @return 费用金额
     */
    public BigDecimal calculateAmount(Integer durationMinutes) {
        if (durationMinutes == null || durationMinutes <= 0) {
            return BigDecimal.ZERO;
        }
        // 计算需要多少个30分钟（向上取整）
        int units = (int) Math.ceil(durationMinutes / 30.0);
        return PRICE_PER_30MIN.multiply(new BigDecimal(units));
    }

    /**
     * 创建订单（学生启动烘干）
     * @param userId   用户ID
     * @param dryerId  设备ID
     * @param duration 烘干时长（分钟）
     * @return 订单对象
     */
    @Transactional
    public Order createOrder(Long userId, Long dryerId, Integer duration) {
        // 检查设备是否存在且为空闲状态
        Dryer dryer = dryerMapper.findById(dryerId);
        if (dryer == null) {
            throw new RuntimeException("设备不存在");
        }
        if (dryer.getStatus() != DryerService.STATUS_IDLE) {
            throw new RuntimeException("该设备当前不可用，请选择其他设备");
        }
        // 计算费用
        BigDecimal amount = calculateAmount(duration);
        // 生成订单编号
        String orderNo = "ORD" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setDryerId(dryerId);
        order.setDuration(duration);
        order.setAmount(amount);
        order.setStatus(STATUS_UNPAID); // 初始状态：待支付
        orderMapper.insert(order);
        return order;
    }

    /**
     * 支付订单
     * 支付成功后自动更新设备状态为"使用中"
     */
    @Transactional
    public void payOrder(Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != STATUS_UNPAID) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }
        // 更新订单状态为"已支付"
        orderMapper.updateStatus(orderId, STATUS_PAID);
        // 更新设备状态为"使用中"，记录开始时间
        dryerMapper.updateStatus(order.getDryerId(), DryerService.STATUS_IN_USE);
    }

    /**
     * 结束订单（烘干完成）
     * 订单完成后自动更新设备状态为"空闲"
     */
    @Transactional
    public void finishOrder(Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != STATUS_PAID) {
            throw new RuntimeException("订单状态不正确，无法完成");
        }
        // 更新订单状态为"已完成"
        orderMapper.updateStatus(orderId, STATUS_FINISHED);
        // 更新设备状态为"空闲"
        dryerMapper.updateStatus(order.getDryerId(), DryerService.STATUS_IDLE);
    }

    /**
     * 取消订单
     */
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != STATUS_UNPAID) {
            throw new RuntimeException("只能取消待支付的订单");
        }
        orderMapper.updateStatus(orderId, STATUS_CANCELLED);
    }

    /**
     * 查询我的订单列表
     */
    public List<Order> findMyOrders(Long userId) {
        return orderMapper.findByUserId(userId);
    }

    /**
     * 查询所有订单（管理员用）
     */
    public List<Order> findAll() {
        return orderMapper.findAll();
    }
}
