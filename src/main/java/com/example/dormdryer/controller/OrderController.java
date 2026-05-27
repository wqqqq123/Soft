package com.example.dormdryer.controller;

import com.example.dormdryer.common.Result;
import com.example.dormdryer.entity.Order;
import com.example.dormdryer.entity.User;
import com.example.dormdryer.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单控制器 - 处理烘干订单的创建、支付、查询
 */
@Controller
public class OrderController {

    @Resource
    private OrderService orderService;

    // ==================== 页面跳转 ====================

    /** 学生端 - 启动烘干页面 */
    @GetMapping("/student/start-dryer")
    public String startDryerPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "student/start-dryer";
    }

    /** 学生端 - 我的订单页面 */
    @GetMapping("/student/my-orders")
    public String myOrdersPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "student/my-orders";
    }

    // ==================== API接口 ====================

    /** 计算费用（供前端预览） */
    @GetMapping("/api/order/calculate")
    @ResponseBody
    public Result<BigDecimal> calculate(@RequestParam Integer duration) {
        BigDecimal amount = orderService.calculateAmount(duration);
        return Result.success(amount);
    }

    /** 创建订单（启动烘干） */
    @PostMapping("/api/order/create")
    @ResponseBody
    public Result<?> create(@RequestParam Long dryerId,
                            @RequestParam Integer duration,
                            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return Result.error("请先登录学生账号");
        }
        if (duration == null || duration < 30) {
            return Result.error("烘干时长至少30分钟");
        }
        try {
            Order order = orderService.createOrder(user.getId(), dryerId, duration);
            return Result.success("订单创建成功", order);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 支付订单 */
    @PostMapping("/api/order/pay/{id}")
    @ResponseBody
    public Result<?> pay(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return Result.error("请先登录");
        }
        try {
            orderService.payOrder(id);
            return Result.success("支付成功，烘干机已启动");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 结束订单（模拟烘干完成） */
    @PostMapping("/api/order/finish/{id}")
    @ResponseBody
    public Result<?> finish(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return Result.error("请先登录");
        }
        try {
            orderService.finishOrder(id);
            return Result.success("烘干完成，设备已释放");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 取消订单 */
    @PostMapping("/api/order/cancel/{id}")
    @ResponseBody
    public Result<?> cancel(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return Result.error("请先登录");
        }
        try {
            orderService.cancelOrder(id);
            return Result.success("订单已取消");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 查询我的订单 */
    @GetMapping("/api/order/my")
    @ResponseBody
    public Result<List<Order>> myOrders(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        List<Order> list = orderService.findMyOrders(user.getId());
        return Result.success(list);
    }
}
