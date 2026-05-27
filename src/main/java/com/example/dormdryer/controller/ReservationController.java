package com.example.dormdryer.controller;

import com.example.dormdryer.common.Result;
import com.example.dormdryer.entity.Reservation;
import com.example.dormdryer.entity.User;
import com.example.dormdryer.service.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 预约控制器 - 处理设备预约
 */
@Controller
public class ReservationController {

    @Resource
    private ReservationService reservationService;

    // ==================== 页面跳转 ====================

    /** 学生端 - 预约设备页面 */
    @GetMapping("/student/reserve-dryer")
    public String reserveDryerPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "student/reserve-dryer";
    }

    /** 学生端 - 我的预约页面 */
    @GetMapping("/student/my-reservations")
    public String myReservationsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "student/my-reservations";
    }

    // ==================== API接口 ====================

    /** 创建预约 */
    @PostMapping("/api/reservation/create")
    @ResponseBody
    public Result<?> create(@RequestParam Long dryerId,
                            @RequestParam String reserveTime,
                            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return Result.error("请先登录学生账号");
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date time = sdf.parse(reserveTime);
            reservationService.createReservation(user.getId(), dryerId, time);
            return Result.success("预约成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("时间格式错误，请使用 yyyy-MM-dd HH:mm 格式");
        }
    }

    /** 取消预约 */
    @PostMapping("/api/reservation/cancel/{id}")
    @ResponseBody
    public Result<?> cancel(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        try {
            reservationService.cancelReservation(id);
            return Result.success("预约已取消");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 查询我的预约 */
    @GetMapping("/api/reservation/my")
    @ResponseBody
    public Result<List<Reservation>> myReservations(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        List<Reservation> list = reservationService.findMyReservations(user.getId());
        return Result.success(list);
    }
}
