package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 校园地点表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampusLocation {

    /** 地点ID */
    private Long id;

    /** 地点名称 */
    private String locationName;

    /** 楼栋/区域 */
    private String building;

    /** 详细位置 */
    private String detail;

    /** 状态：0禁用 1启用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
