package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 物品状态流转日志表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemStatusLog {

    /** 日志ID */
    private Long id;

    /** 物品ID */
    private Long itemId;

    /** 原状态 */
    private Integer fromStatus;

    /** 新状态 */
    private Integer toStatus;

    /** 操作人ID */
    private Long operatorId;

    /** 变更原因 */
    private String reason;

    /** 操作时间 */
    private LocalDateTime createTime;
}
