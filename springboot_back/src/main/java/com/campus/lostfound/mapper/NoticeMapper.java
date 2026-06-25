package com.campus.lostfound.mapper;

import com.campus.lostfound.entity.SystemNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 通知Mapper接口
 */
@Mapper
public interface NoticeMapper {

    /**
     * 用户通知分页
     */
    List<SystemNotice> selectUserNoticePage(Map<String, Object> params);

    /**
     * 统计通知总数
     */
    Long countUserNoticePage(Map<String, Object> params);

    /**
     * 创建通知
     */
    int insert(SystemNotice notice);

    /**
     * 标记已读
     */
    int updateReadStatus(@Param("id") Long id);

    /**
     * 统计未读数量
     */
    int countUnread(@Param("receiverId") Long receiverId);

    /**
     * 全部标记为已读
     */
    int markAllAsRead(@Param("receiverId") Long receiverId);
}
