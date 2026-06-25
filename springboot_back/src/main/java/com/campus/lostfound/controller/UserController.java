package com.campus.lostfound.controller;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.common.Result;
import com.campus.lostfound.entity.SysRole;
import com.campus.lostfound.entity.SysUser;
import com.campus.lostfound.mapper.UserMapper;
import com.campus.lostfound.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/admin/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @Autowired
    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    /**
     * 用户列表
     */
    @GetMapping
    public Result<PageResult<Map<String, Object>>> getUserPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer userType,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }
        PageResult<Map<String, Object>> pageResult = userService.getUserPage(pageNum, pageSize, keyword, userType, status);
        return Result.success(pageResult);
    }

    /**
     * 获取所有角色
     */
    @GetMapping("/roles")
    public Result<List<SysRole>> getAllRoles(HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }
        List<SysRole> roleList = userService.getAllRoles();
        return Result.success(roleList);
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result<String> createUser(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }

        // 仅终极管理员可新增用户
        Long currentUserId = (Long) request.getAttribute("userId");
        SysUser currentUser = userMapper.findById(currentUserId);
        if (currentUser == null || !"admin".equals(currentUser.getUsername())) {
            return Result.error(403, "仅终极管理员可执行此操作");
        }

        SysUser user = new SysUser();
        user.setUsername((String) requestBody.get("username"));
        user.setPassword((String) requestBody.get("password"));
        user.setRealName((String) requestBody.get("realName"));
        user.setPhone((String) requestBody.get("phone"));
        user.setEmail((String) requestBody.get("email"));
        user.setUserType(parseUserType(requestBody.get("userType")));
        user.setStatus(1); // 默认正常

        @SuppressWarnings("unchecked")
        List<Long> roleIds = (List<Long>) requestBody.get("roleIds");

        userService.createUser(user, roleIds);
        return Result.success("新增用户成功");
    }

    /**
     * 修改用户状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> requestBody,
                                          HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }
        // 普通管理员不能禁用/启用其他管理员
        Long currentUserId = (Long) request.getAttribute("userId");
        String currentUsername = userService.findById(currentUserId).getUsername();
        if (!"admin".equals(currentUsername)) {
            // 检查目标用户是否是管理员
            Map<String, Object> targetUser = userService.getUserById(id);
            Object targetRoles = targetUser.get("roles");
            if (targetRoles instanceof List) {
                boolean isTargetAdmin = ((List<SysRole>) targetRoles).stream()
                        .anyMatch(r -> "ADMIN".equals(r.getRoleCode()));
                if (isTargetAdmin) {
                    return Result.error(403, "只有超级管理员才能操作管理员用户");
                }
            }
        }
        Integer status = requestBody.get("status");
        userService.updateUserStatus(id, status);
        return Result.success("修改状态成功");
    }

    /**
     * 分配角色
     */
    @PutMapping("/{id}/roles")
    public Result<String> updateUserRoles(@PathVariable Long id, @RequestBody Map<String, List<Long>> requestBody,
                                         HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }

        // 仅终极管理员可分配角色
        Long currentUserId = (Long) request.getAttribute("userId");
        SysUser currentUser = userMapper.findById(currentUserId);
        if (currentUser == null || !"admin".equals(currentUser.getUsername())) {
            return Result.error(403, "仅终极管理员可执行此操作");
        }

        List<Long> roleIds = requestBody.get("roleIds");
        userService.updateUserRoles(id, roleIds);
        return Result.success("分配角色成功");
    }

    private Integer parseUserType(Object rawUserType) {
        if (rawUserType == null) {
            return 1;
        }
        String value = rawUserType.toString();
        if ("ADMIN".equalsIgnoreCase(value) || "2".equals(value)) {
            return 2;
        }
        return 1;
    }
}
