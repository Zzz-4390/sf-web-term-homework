package com.campus.lostfound.service;

import com.campus.lostfound.entity.SysUser;

import java.util.Map;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 登录验证，生成JWT token
     *
     * @param username 用户名
     * @param password 密码
     * @return 包含token和userInfo的Map
     */
    Map<String, Object> login(String username, String password);

    void register(SysUser user);

    /**
     * 获取当前登录用户信息带角色列表
     *
     * @param userId 用户ID
     * @return 用户信息Map
     */
    Map<String, Object> getCurrentUser(Long userId);

    /**
     * 修改密码
     *
     * @param userId      用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);
}
