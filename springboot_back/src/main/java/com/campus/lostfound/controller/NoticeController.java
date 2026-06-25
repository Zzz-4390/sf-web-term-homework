package com.campus.lostfound.controller;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.common.Result;
import com.campus.lostfound.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 通知控制器
 */
@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    private final NoticeService noticeService;

    @Autowired
    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    /**
     * 我的通知
     */
    @GetMapping("/my")
    public Result<PageResult<Map<String, Object>>> getMyNotices(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer readStatus,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Map<String, Object>> pageResult = noticeService.getMyNotices(userId, pageNum, pageSize, readStatus);
        return Result.success(pageResult);
    }

    /**
     * 标记已读
     */
    @PutMapping("/{id}/read")
    public Result<String> markAsRead(@PathVariable Long id) {
        noticeService.markAsRead(id);
        return Result.success("已标记已读");
    }

    /**
     * 未读数量
     */
    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> getUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        int count = noticeService.getUnreadCount(userId);
        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    /**
     * 全部标记为已读
     */
    @PutMapping("/read-all")
    public Result<String> markAllAsRead(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        noticeService.markAllAsRead(userId);
        return Result.success("已全部标记为已读");
    }
}
