package com.campus.lostfound.controller;

import com.campus.lostfound.common.Result;
import com.campus.lostfound.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 首页/仪表盘控制器
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @Autowired
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * 统计卡片
     */
    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary() {
        Map<String, Object> summary = dashboardService.getSummary();
        return Result.success(summary);
    }

    /**
     * 最新物品
     */
    @GetMapping("/latest-items")
    public Result<List<Map<String, Object>>> getLatestItems(@RequestParam(defaultValue = "5") int limit) {
        List<Map<String, Object>> items = dashboardService.getLatestItems(limit);
        return Result.success(items);
    }

    /**
     * 待审核申请（管理员）
     */
    @GetMapping("/pending-claims")
    public Result<List<Map<String, Object>>> getPendingClaims(@RequestParam(defaultValue = "5") int limit,
                                                               HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }
        List<Map<String, Object>> claims = dashboardService.getPendingClaims(limit);
        return Result.success(claims);
    }

    /**
     * 近7天趋势
     */
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getTrend(@RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> trend = dashboardService.getTrend(days);
        return Result.success(trend);
    }
}
