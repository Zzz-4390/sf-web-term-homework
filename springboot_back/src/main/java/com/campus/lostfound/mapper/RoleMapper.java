package com.campus.lostfound.mapper;

import com.campus.lostfound.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色Mapper接口
 */
@Mapper
public interface RoleMapper {

    /**
     * 查询所有角色
     */
    List<SysRole> findAll();

    SysRole findByCode(@Param("roleCode") String roleCode);

    /**
     * 根据用户ID查询角色
     */
    List<SysRole> findRolesByUserId(@Param("userId") Long userId);
}
