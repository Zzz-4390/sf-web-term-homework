package com.campus.lostfound.service;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.entity.SysRole;
import com.campus.lostfound.entity.SysUser;

import java.util.List;
import java.util.Map;

/**
 * 用户管理服务接口
 */
public interface UserService {

    /**
     * 用户分页
     *
     * @param pageNum  当前页
     * @param pageSize 每页条数
     * @param keyword  搜索关键词
     * @param userType 用户类型
     * @param status   账号状态
     * @return 分页结果
     */
    PageResult<Map<String, Object>> getUserPage(int pageNum, int pageSize, String keyword, Integer userType, Integer status);

    /**
     * 新增用户带角色
     *
     * @param user    用户信息
     * @param roleIds 角色ID列表
     */
    void createUser(SysUser user, List<Long> roleIds);

    /**
     * 修改用户状态
     *
     * @param id     用户ID
     * @param status 状态
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 分配角色
     *
     * @param id      用户ID
     * @param roleIds 角色ID列表
     */
    void updateUserRoles(Long id, List<Long> roleIds);

    /**
     * 获取所有角色
     *
     * @return 角色列表
     */
    List<SysRole> getAllRoles();

    /**
     * 根据ID查询用户
     */
    SysUser findById(Long id);

    /**
     * 根据ID查询用户详情（含角色）
     */
    Map<String, Object> getUserById(Long id);
}
