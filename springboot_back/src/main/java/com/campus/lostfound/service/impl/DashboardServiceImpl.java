package com.campus.lostfound.service.impl;

import com.campus.lostfound.service.DashboardService;
import com.campus.lostfound.mapper.DashboardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页/仪表盘服务实现类
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    @Autowired
    public DashboardServiceImpl(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    @Override
    public Map<String, Object> getSummary() {
        Map<String, Object> params = new HashMap<>();
        return dashboardMapper.selectSummary(params);
    }

    @Override
    public List<Map<String, Object>> getLatestItems(int limit) {
        return dashboardMapper.selectLatestItems(limit);
    }

    @Override
    public List<Map<String, Object>> getPendingClaims(int limit) {
        return dashboardMapper.selectPendingClaims(limit);
    }

    @Override
    public List<Map<String, Object>> getTrend(int days) {
        Map<String, Object> params = new HashMap<>();
        params.put("days", days);
        return dashboardMapper.selectTrend(params);
    }
}
