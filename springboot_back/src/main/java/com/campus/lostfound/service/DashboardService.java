package com.campus.lostfound.service;

import java.util.List;
import java.util.Map;

/**
 * 首页/仪表盘服务接口
 */
public interface DashboardService {

    /**
     * 首页统计卡片
     *
     * @return 统计数据Map
     */
    Map<String, Object> getSummary();

    /**
     * 最新失物
     *
     * @param limit 数量限制
     * @return 物品列表
     */
    List<Map<String, Object>> getLatestItems(int limit);

    /**
     * 待审核申请
     *
     * @param limit 数量限制
     * @return 申请列表
     */
    List<Map<String, Object>> getPendingClaims(int limit);

    /**
     * 近7天趋势
     *
     * @param days 天数
     * @return 趋势列表
     */
    List<Map<String, Object>> getTrend(int days);
}
