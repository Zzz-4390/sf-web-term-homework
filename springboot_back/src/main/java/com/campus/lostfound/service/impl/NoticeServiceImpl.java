package com.campus.lostfound.service.impl;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.entity.SystemNotice;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.mapper.NoticeMapper;
import com.campus.lostfound.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知服务实现类
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    @Autowired
    public NoticeServiceImpl(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @Override
    public PageResult<Map<String, Object>> getMyNotices(Long userId, int pageNum, int pageSize, Integer readStatus) {
        int offset = (pageNum - 1) * pageSize;
        Map<String, Object> params = new HashMap<>();
        params.put("receiverId", userId);
        params.put("offset", offset);
        params.put("pageSize", pageSize);
        params.put("readStatus", readStatus);

        long total = noticeMapper.countUserNoticePage(params);
        List<SystemNotice> noticeList = noticeMapper.selectUserNoticePage(params);

        List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (SystemNotice notice : noticeList) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", notice.getId());
            map.put("receiverId", notice.getReceiverId());
            map.put("title", notice.getTitle());
            map.put("content", notice.getContent());
            map.put("noticeType", notice.getNoticeType());
            map.put("businessId", notice.getBusinessId());
            map.put("readStatus", notice.getReadStatus());
            map.put("createTime", notice.getCreateTime());
            list.add(map);
        }

        return new PageResult<>(total, pageNum, pageSize, list);
    }

    @Override
    public void markAsRead(Long id) {
        int count = noticeMapper.updateReadStatus(id);
        if (count == 0) {
            throw new BusinessException("通知不存在");
        }
    }

    @Override
    public void sendNotice(Long receiverId, String title, String content, Integer noticeType, Long businessId) {
        SystemNotice notice = new SystemNotice();
        notice.setReceiverId(receiverId);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setNoticeType(noticeType);
        notice.setBusinessId(businessId);
        notice.setReadStatus(0); // 未读
        notice.setCreateTime(LocalDateTime.now());
        noticeMapper.insert(notice);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return noticeMapper.countUnread(userId);
    }

    @Override
    public void markAllAsRead(Long userId) {
        noticeMapper.markAllAsRead(userId);
    }
}
