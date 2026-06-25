package com.campus.lostfound.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘Mapper接口 - 统计查询
 */
@Mapper
public interface DashboardMapper {

    /**
     * 首页统计卡片：待审核申请数、今日新增失物数、总过期数
     */
    Map<String, Object> selectSummary(Map<String, Object> params);

    /**
     * 最新失物列表，联查地点、分类
     */
    List<Map<String, Object>> selectLatestItems(@Param("limit") int limit);

    /**
     * 待审核申请列表，联查物品、申请人
     */
    List<Map<String, Object>> selectPendingClaims(@Param("limit") int limit);

    /**
     * 近7天趋势：按日期统计新增物品数和认领数
     */
    List<Map<String, Object>> selectTrend(Map<String, Object> params);
}
