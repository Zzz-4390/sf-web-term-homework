package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 角色表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysRole {

    /** 角色ID */
    private Long id;

    /** 角色编码：STUDENT/ADMIN */
    private String roleCode;

    /** 角色名称 */
    private String roleName;

    /** 创建时间 */
    private LocalDateTime createTime;
}
