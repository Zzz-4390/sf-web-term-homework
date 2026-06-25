package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 失物招领物品表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LostFoundItem {

    /** 物品ID */
    private Long id;

    /** 物品编号 */
    private String itemNo;

    /** 物品标题 */
    private String title;

    /** 信息类型：1失物 2拾物 */
    private Integer itemType;

    /** 分类名称（直接存储用户输入的值） */
    private String categoryId;

    /** 发生/拾取地点名称（直接存储用户输入的值） */
    private String locationId;

    /** 发布人ID */
    private Long ownerId;

    /** 物品名称 */
    private String itemName;

    /** 颜色 */
    private String color;

    /** 品牌 */
    private String brand;

    /** 特征描述 */
    private String featureDesc;

    /** 遗失/拾取时间 */
    private LocalDateTime occurTime;

    /** 联系人 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 封面图 */
    private String imageUrl;

    /** 状态：1待认领 2审核中 3已认领 4已过期 5已下架 */
    private Integer status;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 浏览次数 */
    private Integer viewCount;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 分类名称（联表查询字段） */
    private String categoryName;

    /** 地点名称（联表查询字段） */
    private String locationName;

    /** 发布人真实姓名（联表查询字段） */
    private String ownerRealName;

    /** 发布人头像（联表查询字段） */
    private String ownerAvatarUrl;

    /** 图片列表（联表查询字段） */
    private java.util.List<String> images;

    /** 待审核认领申请数量（联表查询字段） */
    private Integer pendingClaimCount;
}
