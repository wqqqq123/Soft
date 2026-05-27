package com.example.dormdryer.mapper;

import com.example.dormdryer.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

/**
 * 预约 Mapper 接口
 */
@Mapper
public interface ReservationMapper {

    /** 根据用户ID查询预约列表 */
    List<Reservation> findByUserId(Long userId);

    /** 根据ID查询预约 */
    Reservation findById(Long id);

    /** 查询指定设备在指定时间范围内是否有预约冲突 */
    List<Reservation> findConflict(@Param("dryerId") Long dryerId,
                                   @Param("startTime") Date startTime,
                                   @Param("endTime") Date endTime);

    /** 创建预约 */
    int insert(Reservation reservation);

    /** 更新预约状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 查询所有预约（管理员用） */
    List<Reservation> findAll();
}
