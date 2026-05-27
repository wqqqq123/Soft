package com.example.dormdryer.mapper;

import com.example.dormdryer.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 订单 Mapper 接口
 */
@Mapper
public interface OrderMapper {

    /** 根据用户ID查询订单列表 */
    List<Order> findByUserId(Long userId);

    /** 根据ID查询订单 */
    Order findById(Long id);

    /** 根据订单编号查询订单 */
    Order findByOrderNo(String orderNo);

    /** 创建订单 */
    int insert(Order order);

    /** 更新订单状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 查询所有订单（管理员用） */
    List<Order> findAll();
}
