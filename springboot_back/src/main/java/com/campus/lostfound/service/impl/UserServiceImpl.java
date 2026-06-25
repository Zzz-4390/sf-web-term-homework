package com.campus.lostfound.service.impl;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.entity.SysRole;
import com.campus.lostfound.entity.SysUser;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.mapper.RoleMapper;
import com.campus.lostfound.mapper.UserMapper;
import com.campus.lostfound.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;

    @Autowired
    public UserServiceImpl(UserMapper userMapper, RoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public PageResult<Map<String, Object>> getUserPage(int pageNum, int pageSize, String keyword, Integer userType, Integer status) {
        int offset = (pageNum - 1) * pageSize;
        Map<String, Object> params = new HashMap<>();
        params.put("offset", offset);
        params.put("pageSize", pageSize);
        params.put("keyword", keyword);
        params.put("userType", userType);
        params.put("status", status);

        long total = userMapper.countUserPage(params);
        List<SysUser> userList = userMapper.selectUserPage(params);

        // 将entity转为Map
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (SysUser user : userList) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("realName", user.getRealName());
            map.put("phone", user.getPhone());
            map.put("email", user.getEmail());
            map.put("avatarUrl", user.getAvatarUrl());
            map.put("userType", user.getUserType());
            map.put("status", user.getStatus());
            map.put("createTime", user.getCreateTime());
            // 查询角色
            List<SysRole> roles = roleMapper.findRolesByUserId(user.getId());
            map.put("roles", roles);
            list.add(map);
        }

        return new PageResult<>(total, pageNum, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(SysUser user, List<Long> roleIds) {
        // 校验用户名唯一
        SysUser existing = userMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }

        user.setStatus(user.getStatus() == null ? 1 : user.getStatus());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);

        // 插入角色关联
        if (roleIds != null && !roleIds.isEmpty()) {
            validateAllowedRoleIds(roleIds);
            for (Long roleId : roleIds) {
                Map<String, Object> roleParam = new HashMap<>();
                roleParam.put("userId", user.getId());
                roleParam.put("roleId", roleId);
                userMapper.insertUserRole(roleParam);
            }
        }
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        SysUser user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);
        params.put("status", status);
        userMapper.updateStatus(params);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserRoles(Long id, List<Long> roleIds) {
        SysUser user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 删除原有角色
        userMapper.deleteUserRoles(id);

        // 插入新角色
        if (roleIds != null && !roleIds.isEmpty()) {
            validateAllowedRoleIds(roleIds);
            for (Long roleId : roleIds) {
                Map<String, Object> roleParam = new HashMap<>();
                roleParam.put("userId", id);
                roleParam.put("roleId", roleId);
                userMapper.insertUserRole(roleParam);
            }

            // 同步更新 user_type 字段
            List<SysRole> allRoles = roleMapper.findAll();
            for (Long roleId : roleIds) {
                SysRole assignedRole = allRoles.stream()
                        .filter(r -> r.getId().equals(roleId))
                        .findFirst().orElse(null);
                if (assignedRole != null) {
                    Integer userType = "ADMIN".equals(assignedRole.getRoleCode()) ? 2 : 1;
                    user.setUserType(userType);
                    userMapper.updateById(user);
                    break;
                }
            }
        }
    }

    @Override
    public List<SysRole> getAllRoles() {
        return roleMapper.findAll();
    }

    @Override
    public SysUser findById(Long id) {
        return userMapper.findById(id);
    }

    @Override
    public Map<String, Object> getUserById(Long id) {
        SysUser user = userMapper.findById(id);
        if (user == null) return null;
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("userType", user.getUserType());
        map.put("status", user.getStatus());
        List<SysRole> roles = roleMapper.findRolesByUserId(user.getId());
        map.put("roles", roles);
        return map;
    }

    private void validateAllowedRoleIds(List<Long> roleIds) {
        List<Long> allowedRoleIds = roleMapper.findAll().stream()
                .map(SysRole::getId)
                .collect(java.util.stream.Collectors.toList());
        for (Long roleId : roleIds) {
            if (!allowedRoleIds.contains(roleId)) {
                throw new BusinessException("只能分配普通用户或管理员角色");
            }
        }
    }
}
