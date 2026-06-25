package com.campus.lostfound.controller;

import com.campus.lostfound.common.Result;
import com.campus.lostfound.entity.SysUser;
import com.campus.lostfound.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        Map<String, Object> result = authService.login(username, password);
        return Result.success(result);
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody Map<String, String> requestBody) {
        SysUser user = new SysUser();
        user.setUsername(requestBody.get("username"));
        user.setPassword(requestBody.get("password"));
        user.setRealName(requestBody.get("realName"));
        user.setPhone(requestBody.get("phone"));
        user.setEmail(requestBody.get("email"));
        authService.register(user);
        return Result.success("注册成功");
    }

    /**
     * 获取当前用户
     */
    @GetMapping("/me")
    public Result<Map<String, Object>> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> userInfo = authService.getCurrentUser(userId);
        return Result.success(userInfo);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // 退出登录由前端清除token，服务端无需处理
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> requestBody, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = requestBody.get("oldPassword");
        String newPassword = requestBody.get("newPassword");
        authService.updatePassword(userId, oldPassword, newPassword);
        return Result.success();
    }
}
