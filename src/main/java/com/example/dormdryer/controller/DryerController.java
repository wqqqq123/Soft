package com.example.dormdryer.controller;

import com.example.dormdryer.common.Result;
import com.example.dormdryer.entity.Dryer;
import com.example.dormdryer.entity.User;
import com.example.dormdryer.service.DryerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 烘干机设备控制器 - 处理设备查询、管理
 */
@Controller
public class DryerController {

    @Resource
    private DryerService dryerService;

    // ==================== 页面跳转 ====================

    /** 学生端 - 设备列表页面 */
    @GetMapping("/student/dryer-list")
    public String studentDryerList(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"student".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "student/dryer-list";
    }

    /** 管理员端 - 设备管理页面 */
    @GetMapping("/admin/dryer-manage")
    public String adminDryerManage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole()))) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "admin/dryer-manage";
    }

    // ==================== API接口 ====================

    /** 查询所有设备 */
    @GetMapping("/api/dryer/list")
    @ResponseBody
    public Result<List<Dryer>> list() {
        List<Dryer> list = dryerService.findAll();
        return Result.success(list);
    }

    /** 查询空闲设备 */
    @GetMapping("/api/dryer/idle")
    @ResponseBody
    public Result<List<Dryer>> idleList() {
        List<Dryer> list = dryerService.findIdleDryers();
        return Result.success(list);
    }

    /** 添加设备（管理员） */
    @PostMapping("/api/dryer/add")
    @ResponseBody
    public Result<?> add(@RequestParam String dryerNo,
                         @RequestParam String location,
                         @RequestParam String brand,
                         @RequestParam String model,
                         @RequestParam String purchaseDate,
                         @RequestParam(required = false) String description,
                         HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole()))) {
            return Result.error("请先登录管理员账号");
        }
        Dryer dryer = new Dryer();
        dryer.setDryerNo(dryerNo);
        dryer.setLocation(location);
        dryer.setBrand(brand);
        dryer.setModel(model);
        try {
            dryer.setPurchaseDate(new java.text.SimpleDateFormat("yyyy-MM-dd").parse(purchaseDate));
        } catch (Exception e) {
            return Result.error("日期格式错误");
        }
        dryer.setDescription(description);
        dryer.setStatus(DryerService.STATUS_IDLE);
        dryerService.add(dryer);
        return Result.success("添加成功");
    }

    /** 更新设备信息（管理员） */
    @PostMapping("/api/dryer/update")
    @ResponseBody
    public Result<?> update(@RequestParam Long id,
                            @RequestParam String dryerNo,
                            @RequestParam String location,
                            @RequestParam String brand,
                            @RequestParam String model,
                            @RequestParam String purchaseDate,
                            @RequestParam(required = false) String description,
                            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole()))) {
            return Result.error("请先登录管理员账号");
        }
        Dryer dryer = new Dryer();
        dryer.setId(id);
        dryer.setDryerNo(dryerNo);
        dryer.setLocation(location);
        dryer.setBrand(brand);
        dryer.setModel(model);
        try {
            dryer.setPurchaseDate(new java.text.SimpleDateFormat("yyyy-MM-dd").parse(purchaseDate));
        } catch (Exception e) {
            return Result.error("日期格式错误");
        }
        dryer.setDescription(description);
        dryerService.update(dryer);
        return Result.success("更新成功");
    }

    /** 删除设备（管理员） */
    @PostMapping("/api/dryer/delete/{id}")
    @ResponseBody
    public Result<?> delete(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole()))) {
            return Result.error("请先登录管理员账号");
        }
        dryerService.delete(id);
        return Result.success("删除成功");
    }
}
