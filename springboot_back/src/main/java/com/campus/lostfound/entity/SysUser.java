package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统用户表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysUser {

    /** 用户ID */
    private Long id;

    /** 登录账号/学号/工号 */
    private String username;

    /** BCrypt加密密码 */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像地址 */
    private String avatarUrl;

    /** 用户类型：1普通用户 2管理员 */
    private Integer userType;

    /** 账号状态：0禁用 1正常 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 角色列表（非数据库字段，用于联表查询） */
    private List<SysRole> roles;
}
