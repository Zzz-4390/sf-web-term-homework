package com.campus.lostfound.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 系统通知表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemNotice {

    /** 通知ID */
    private Long id;

    /** 接收用户ID */
    private Long receiverId;

    /** 通知标题 */
    private String title;

    /** 通知内容 */
    private String content;

    /** 通知类型：1审核 2过期 3系统 4认领 */
    private Integer noticeType;

    /** 关联业务ID */
    private Long businessId;

    /** 阅读状态：0未读 1已读 */
    private Integer readStatus;

    /** 创建时间 */
    private LocalDateTime createTime;
}
