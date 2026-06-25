package com.campus.lostfound.mapper;

import com.campus.lostfound.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口 - 用户管理相关查询
 */
@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户，联查角色名称列表
     */
    SysUser findByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户带角色
     */
    SysUser findById(@Param("id") Long id);

    /**
     * 分页查询用户列表(支持keyword, userType, status筛选)，联查角色
     */
    List<SysUser> selectUserPage(Map<String, Object> params);

    /**
     * 统计用户总数
     */
    Long countUserPage(Map<String, Object> params);

    /**
     * 新增用户
     */
    int insert(SysUser user);

    /**
     * 修改用户状态
     */
    int updateStatus(Map<String, Object> params);

    /**
     * 更新用户
     */
    int updateById(SysUser user);

    /**
     * 删除用户角色
     */
    int deleteUserRoles(@Param("userId") Long userId);

    /**
     * 插入用户角色
     */
    int insertUserRole(Map<String, Object> params);
}
