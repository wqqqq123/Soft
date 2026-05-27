package com.example.dormdryer.controller;

import com.example.dormdryer.common.Result;
import com.example.dormdryer.entity.FaultReport;
import com.example.dormdryer.entity.User;
import com.example.dormdryer.service.FaultReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 故障报修控制器 - 处理故障上报和处理
 */
@Controller
public class FaultReportController {

    @Resource
    private FaultReportService faultReportService;

    // ==================== 页面跳转 ====================

    /** 学生端 - 故障上报页面 */
    @GetMapping("/student/report-fault")
    public String reportFaultPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "student/report-fault";
    }

    /** 管理员端 - 故障管理页面 */
    @GetMapping("/admin/fault-manage")
    public String faultManagePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole()))) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "admin/fault-manage";
    }

    // ==================== API接口 ====================

    /** 学生上报故障 */
    @PostMapping("/api/fault/create")
    @ResponseBody
    public Result<?> create(@RequestParam Long dryerId,
                            @RequestParam String description,
                            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return Result.error("请先登录学生账号");
        }
        if (description == null || description.trim().isEmpty()) {
            return Result.error("请输入故障描述");
        }
        faultReportService.createReport(user.getId(), dryerId, description.trim());
        return Result.success("故障已上报，管理员将尽快处理");
    }

    /** 查询我的报修 */
    @GetMapping("/api/fault/my")
    @ResponseBody
    public Result<List<FaultReport>> myReports(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        List<FaultReport> list = faultReportService.findMyReports(user.getId());
        return Result.success(list);
    }

    /** 查询所有报修（管理员） */
    @GetMapping("/api/fault/all")
    @ResponseBody
    public Result<List<FaultReport>> all(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole()))) {
            return Result.error("请先登录管理员账号");
        }
        List<FaultReport> list = faultReportService.findAll();
        return Result.success(list);
    }

    /** 管理员开始处理故障 */
    @PostMapping("/api/fault/process/{id}")
    @ResponseBody
    public Result<?> process(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole()))) {
            return Result.error("请先登录管理员账号");
        }
        faultReportService.startProcess(id);
        return Result.success("已开始处理");
    }

    /** 管理员解决故障 */
    @PostMapping("/api/fault/resolve/{id}")
    @ResponseBody
    public Result<?> resolve(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole()))) {
            return Result.error("请先登录管理员账号");
        }
        try {
            faultReportService.resolveReport(id);
            return Result.success("故障已解决，设备已恢复为空闲状态");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
