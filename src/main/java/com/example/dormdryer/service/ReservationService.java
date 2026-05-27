package com.example.dormdryer.service;

import com.example.dormdryer.entity.Dryer;
import com.example.dormdryer.entity.Reservation;
import com.example.dormdryer.mapper.DryerMapper;
import com.example.dormdryer.mapper.ReservationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 预约业务逻辑层
 */
@Service
public class ReservationService {

    @Resource
    private ReservationMapper reservationMapper;

    @Resource
    private DryerMapper dryerMapper;

    /** 预约状态常量 */
    public static final int STATUS_PENDING = 0;    // 待使用
    public static final int STATUS_COMPLETED = 1;  // 已完成
    public static final int STATUS_CANCELLED = 2;  // 已取消

    /**
     * 创建预约
     * @param userId      用户ID
     * @param dryerId     设备ID
     * @param reserveTime 预约时间
     */
    @Transactional
    public void createReservation(Long userId, Long dryerId, Date reserveTime) {
        // 检查预约时间必须是未来时间
        if (reserveTime.before(new Date())) {
            throw new RuntimeException("预约时间必须是未来时间");
        }
        // 检查设备是否存在且为空闲状态
        Dryer dryer = dryerMapper.findById(dryerId);
        if (dryer == null) {
            throw new RuntimeException("设备不存在");
        }
        if (dryer.getStatus() != DryerService.STATUS_IDLE) {
            throw new RuntimeException("该设备当前不可预约，请选择其他设备");
        }
        // 检查预约时间冲突（同一设备前后30分钟内有预约则冲突）
        Calendar cal = Calendar.getInstance();
        cal.setTime(reserveTime);
        cal.add(Calendar.MINUTE, -30);
        Date startTime = cal.getTime();
        cal.setTime(reserveTime);
        cal.add(Calendar.MINUTE, 30);
        Date endTime = cal.getTime();

        List<Reservation> conflicts = reservationMapper.findConflict(dryerId, startTime, endTime);
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("该时间段已被预约，请选择其他时间");
        }
        // 创建预约
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setDryerId(dryerId);
        reservation.setReserveTime(reserveTime);
        reservation.setStatus(STATUS_PENDING);
        reservationMapper.insert(reservation);
        // 更新设备状态为"已预约"
        dryerMapper.updateStatus(dryerId, DryerService.STATUS_RESERVED);
    }

    /**
     * 查询我的预约列表
     */
    public List<Reservation> findMyReservations(Long userId) {
        return reservationMapper.findByUserId(userId);
    }

    /**
     * 取消预约
     */
    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        if (reservation.getStatus() != STATUS_PENDING) {
            throw new RuntimeException("只能取消待使用的预约");
        }
        reservationMapper.updateStatus(reservationId, STATUS_CANCELLED);
        // 恢复设备状态为空闲
        dryerMapper.updateStatus(reservation.getDryerId(), DryerService.STATUS_IDLE);
    }

    /**
     * 查询所有预约（管理员用）
     */
    public List<Reservation> findAll() {
        return reservationMapper.findAll();
    }

    /**
     * 检查预约是否即将到期（10分钟内）
     * @return 如果距离预约时间小于等于10分钟且大于当前时间，返回 true
     */
    public boolean isUpcoming(Reservation reservation) {
        if (reservation.getStatus() != STATUS_PENDING) {
            return false;
        }
        Date now = new Date();
        long diff = reservation.getReserveTime().getTime() - now.getTime();
        return diff > 0 && diff <= 10 * 60 * 1000; // 10分钟内
    }
}
