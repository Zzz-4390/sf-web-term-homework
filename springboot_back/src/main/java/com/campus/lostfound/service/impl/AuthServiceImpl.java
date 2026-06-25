package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.SysRole;
import com.campus.lostfound.entity.SysUser;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.mapper.RoleMapper;
import com.campus.lostfound.mapper.UserMapper;
import com.campus.lostfound.service.AuthService;
import com.campus.lostfound.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证服务实现类
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private JwtUtil jwtUtil;

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;

    @Autowired
    public AuthServiceImpl(UserMapper userMapper, RoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        // 查询用户
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 校验状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        // 校验密码（简化版，实际应使用BCrypt）
        if (!password.equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 查询用户角色
        List<SysRole> roles = roleMapper.findRolesByUserId(user.getId());
        List<String> roleCodes = new ArrayList<>();
        for (SysRole role : roles) {
            roleCodes.add(role.getRoleCode());
        }

        // 生成JWT token
        String rolesStr = String.join(",", roleCodes);
        String token = jwtUtil.generateToken(user.getId(), rolesStr);

        // 组装返回数据
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("avatarUrl", user.getAvatarUrl());
        userInfo.put("roles", roleCodes);
        userInfo.put("userType", user.getUserType());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", userInfo);

        return result;
    }

    @Override
    public void register(SysUser user) {
        if (user.getUsername() == null || user.getUsername().trim().length() < 2 || user.getUsername().length() > 50) {
            throw new BusinessException("用户名长度需在2-50个字符之间");
        }
        if (user.getPassword() == null || user.getPassword().length() < 6 || user.getPassword().length() > 50) {
            throw new BusinessException("密码长度需在6-50个字符之间");
        }
        if (user.getRealName() == null || user.getRealName().trim().isEmpty()) {
            throw new BusinessException("真实姓名不能为空");
        }
        if (user.getPhone() != null && !user.getPhone().isEmpty() && !user.getPhone().matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        if (userMapper.findByUsername(user.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }

        SysRole studentRole = roleMapper.findByCode("STUDENT");
        if (studentRole == null) {
            throw new BusinessException("普通用户角色未初始化");
        }

        user.setUserType(1);
        user.setStatus(1);
        userMapper.insert(user);

        Map<String, Object> roleParam = new HashMap<>();
        roleParam.put("userId", user.getId());
        roleParam.put("roleId", studentRole.getId());
        userMapper.insertUserRole(roleParam);
    }

    @Override
    public Map<String, Object> getCurrentUser(Long userId) {
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 查询角色
        List<SysRole> roles = roleMapper.findRolesByUserId(user.getId());
        List<String> roleCodes = new ArrayList<>();
        for (SysRole role : roles) {
            roleCodes.add(role.getRoleCode());
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("avatarUrl", user.getAvatarUrl());
        userInfo.put("phone", user.getPhone());
        userInfo.put("email", user.getEmail());
        userInfo.put("userType", user.getUserType());
        userInfo.put("status", user.getStatus());
        userInfo.put("roles", roleCodes);

        return userInfo;
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        // 参数校验
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 50) {
            throw new BusinessException("新密码长度需在6-50个字符之间");
        }

        // 查询用户
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 校验旧密码
        if (!oldPassword.equals(user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        // 更新密码
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setPassword(newPassword);
        userMapper.updateById(updateUser);
    }
}
