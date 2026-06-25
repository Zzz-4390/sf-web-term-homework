package com.campus.lostfound.service;

import com.campus.lostfound.common.PageResult;

import java.util.Map;

/**
 * 通知服务接口
 */
public interface NoticeService {

    /**
     * 我的通知
     *
     * @param userId    用户ID
     * @param pageNum   当前页
     * @param pageSize  每页条数
     * @param readStatus 阅读状态
     * @return 分页结果
     */
    PageResult<Map<String, Object>> getMyNotices(Long userId, int pageNum, int pageSize, Integer readStatus);

    /**
     * 标记已读
     *
     * @param id 通知ID
     */
    void markAsRead(Long id);

    /**
     * 发送通知
     *
     * @param receiverId 接收用户ID
     * @param title      通知标题
     * @param content    通知内容
     * @param noticeType 通知类型
     * @param businessId 关联业务ID
     */
    void sendNotice(Long receiverId, String title, String content, Integer noticeType, Long businessId);

    /**
     * 未读数量
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    int getUnreadCount(Long userId);

    /**
     * 全部标记为已读
     *
     * @param userId 用户ID
     */
    void markAllAsRead(Long userId);
}
