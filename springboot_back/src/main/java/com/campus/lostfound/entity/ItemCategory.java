package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 物品分类表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCategory {

    /** 分类ID */
    private Long id;

    /** 分类名称，如电子产品/证件/书籍 */
    private String categoryName;

    /** 排序号 */
    private Integer sortNo;

    /** 状态：0禁用 1启用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
