package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 认领申请表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaimApplication {

    /** 认领申请ID */
    private Long id;

    /** 申请编号 */
    private String claimNo;

    /** 物品ID */
    private Long itemId;

    /** 申请人ID */
    private Long applicantId;

    /** 认领凭证/物品细节说明 */
    private String proofDesc;

    /** 凭证图片 */
    private String proofImageUrl;

    /** 审核状态：1待审核 2已通过 3已拒绝 4已取消 */
    private Integer status;

    /** 审核管理员ID */
    private Long auditUserId;

    /** 审核意见 */
    private String auditRemark;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 预约认领时间 */
    private LocalDateTime pickupTime;

    /** 申请时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 物品标题（联表查询字段） */
    private String itemTitle;

    /** 物品封面图（联表查询字段） */
    private String itemImageUrl;

    /** 物品类型（联表查询字段） */
    private Integer itemType;

    /** 物品当前状态（联表查询字段） */
    private Integer itemStatus;

    /** 发布人ID（联表查询字段） */
    private Long ownerId;

    /** 发布人真实姓名（联表查询字段） */
    private String ownerName;

    /** 申请人真实姓名（联表查询字段） */
    private String applicantName;

    /** 申请人头像（联表查询字段） */
    private String applicantAvatar;
}
