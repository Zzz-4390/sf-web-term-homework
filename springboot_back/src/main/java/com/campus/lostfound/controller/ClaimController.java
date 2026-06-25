package com.campus.lostfound.controller;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.common.Result;
import com.campus.lostfound.service.ClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 认领申请控制器
 */
@RestController
@RequestMapping("/api")
public class ClaimController {

    private final ClaimService claimService;

    @Autowired
    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    /**
     * 提交认领
     */
    @PostMapping("/items/{itemId}/claims")
    public Result<String> submitClaim(@PathVariable Long itemId, @RequestBody Map<String, String> requestBody,
                                     HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String proofDesc = requestBody.get("proofDesc");
        String proofImageUrl = requestBody.get("proofImageUrl");
        String pickupTime = requestBody.get("pickupTime");

        claimService.submitClaim(itemId, userId, proofDesc, proofImageUrl, pickupTime);
        return Result.success("认领申请提交成功");
    }

    /**
     * 取消认领申请
     */
    @PutMapping("/claims/{claimId}/cancel")
    public Result<String> cancelClaim(@PathVariable Long claimId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        claimService.cancelClaim(claimId, userId);
        return Result.success("认领申请已取消");
    }

    /**
     * 我的认领
     */
    @GetMapping("/claims/my")
    public Result<PageResult<Map<String, Object>>> getMyClaims(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Map<String, Object>> pageResult = claimService.getMyClaims(userId, pageNum, pageSize, status);
        return Result.success(pageResult);
    }
}
