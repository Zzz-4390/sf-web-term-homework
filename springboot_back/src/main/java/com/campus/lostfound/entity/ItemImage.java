package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 物品图片表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemImage {

    /** 图片ID */
    private Long id;

    /** 物品ID */
    private Long itemId;

    /** 图片地址 */
    private String imageUrl;

    /** 排序号 */
    private Integer sortNo;

    /** 创建时间 */
    private LocalDateTime createTime;
}
