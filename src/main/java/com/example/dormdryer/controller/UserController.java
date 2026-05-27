package com.example.dormdryer.controller;

import com.example.dormdryer.common.Result;
import com.example.dormdryer.entity.User;
import com.example.dormdryer.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

/**
 * 用户控制器 - 处理登录、注册、页面跳转
 */
@Controller
public class UserController {

    @Resource
    private UserService userService;

    // ==================== 页面跳转 ====================

    /** 首页/登录页面 */
    @GetMapping({"/", "/login"})
    public String loginPage() {
        return "login";
    }

    /** 注册页面 */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /** 学生首页 */
    @GetMapping("/student/index")
    public String studentIndex(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (!"student".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "student/index";
    }

    /** 管理员首页 */
    @GetMapping("/admin/index")
    public String adminIndex(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "admin/index";
    }

    // ==================== API接口 ====================

    /**
     * 登录接口
     * @param username 学号/工号
     * @param password 密码
     * @param role     登录角色（student或admin）
     */
    @PostMapping("/api/user/login")
    @ResponseBody
    public Result<?> login(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String role,
                           HttpSession session) {
        // 参数校验
        if (username == null || username.trim().isEmpty()) {
            return Result.error("请输入学号/工号");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error("请输入密码");
        }
        // 调用登录业务
        User user = userService.login(username.trim(), password);
        if (user == null) {
            return Result.error("账号或密码错误");
        }
        // 验证角色
        if ("student".equals(role)) {
            if (!"student".equals(user.getRole())) {
                return Result.error("该账号不是学生账号，请选择正确的登录入口");
            }
        } else {
            if (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole())) {
                return Result.error("该账号不是管理员账号，请选择正确的登录入口");
            }
        }
        // 保存用户信息到Session
        session.setAttribute("user", user);
        return Result.success("登录成功", user);
    }

    /**
     * 注册接口（学生注册）
     */
    @PostMapping("/api/user/register")
    @ResponseBody
    public Result<?> register(@RequestParam String username,
                              @RequestParam String password,
                              @RequestParam String realName,
                              @RequestParam String phone,
                              @RequestParam String dormitory,
                              @RequestParam String room) {
        // 参数校验
        if (username == null || username.trim().isEmpty()) {
            return Result.error("请输入学号");
        }
        if (password == null || password.trim().length() < 6) {
            return Result.error("密码至少6位");
        }
        if (realName == null || realName.trim().isEmpty()) {
            return Result.error("请输入真实姓名");
        }
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error("请输入正确的手机号码");
        }
        // 构造用户对象
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setRealName(realName.trim());
        user.setPhone(phone.trim());
        user.setDormitory(dormitory);
        user.setRoom(room);
        // 调用注册业务
        User result = userService.register(user);
        if (result == null) {
            return Result.error("该学号已被注册");
        }
        return Result.success("注册成功", result);
    }

    /**
     * 退出登录
     */
    @GetMapping("/api/user/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // 清除Session
        return "redirect:/login";
    }
}
