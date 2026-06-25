package com.campus.lostfound.controller;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.common.Result;
import com.campus.lostfound.service.ClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 管理员认领审核控制器
 */
@RestController
@RequestMapping("/api/admin/claims")
public class AdminClaimController {

    private final ClaimService claimService;

    @Autowired
    public AdminClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    /**
     * 审核列表
     */
    @GetMapping
    public Result<PageResult<Map<String, Object>>> getAuditList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }
        PageResult<Map<String, Object>> pageResult = claimService.getAuditList(pageNum, pageSize, status, keyword);
        return Result.success(pageResult);
    }

    /**
     * 审核通过
     */
    @PutMapping("/{id}/approve")
    public Result<String> approveClaim(@PathVariable Long id, @RequestBody Map<String, String> requestBody,
                                      HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }
        Long userId = (Long) request.getAttribute("userId");
        String auditRemark = requestBody.get("auditRemark");
        claimService.approveClaim(id, userId, auditRemark);
        return Result.success("审核通过");
    }

    /**
     * 审核拒绝
     */
    @PutMapping("/{id}/reject")
    public Result<String> rejectClaim(@PathVariable Long id, @RequestBody Map<String, String> requestBody,
                                     HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }
        Long userId = (Long) request.getAttribute("userId");
        String auditRemark = requestBody.get("auditRemark");
        claimService.rejectClaim(id, userId, auditRemark);
        return Result.success("已拒绝");
    }
}
