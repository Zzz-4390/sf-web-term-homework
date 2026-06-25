package com.campus.lostfound.service;

import com.campus.lostfound.common.PageResult;

import java.util.Map;

/**
 * 认领申请服务接口
 */
public interface ClaimService {

    /**
     * 提交认领申请
     *
     * @param itemId        物品ID
     * @param applicantId   申请人ID
     * @param proofDesc     认领凭证描述
     * @param proofImageUrl 凭证图片URL
     * @param pickupTime    预约认领时间
     */
    void submitClaim(Long itemId, Long applicantId, String proofDesc, String proofImageUrl, String pickupTime);

    /**
     * 我的认领申请
     *
     * @param userId   用户ID
     * @param pageNum  当前页
     * @param pageSize 每页条数
     * @param status   申请状态
     * @return 分页结果
     */
    PageResult<Map<String, Object>> getMyClaims(Long userId, int pageNum, int pageSize, Integer status);

    /**
     * 审核通过
     *
     * @param claimId     认领申请ID
     * @param auditUserId 审核人ID
     * @param auditRemark 审核意见
     */
    void approveClaim(Long claimId, Long auditUserId, String auditRemark);

    /**
     * 审核拒绝
     *
     * @param claimId     认领申请ID
     * @param auditUserId 审核人ID
     * @param auditRemark 审核意见
     */
    void rejectClaim(Long claimId, Long auditUserId, String auditRemark);

    /**
     * 取消认领申请
     *
     * @param claimId 认领申请ID
     * @param userId  用户ID（仅申请本人可取消）
     */
    void cancelClaim(Long claimId, Long userId);

    /**
     * 审核列表
     *
     * @param pageNum  当前页
     * @param pageSize 每页条数
     * @param status   申请状态
     * @param keyword  搜索关键词
     * @return 分页结果
     */
    PageResult<Map<String, Object>> getAuditList(int pageNum, int pageSize, Integer status, String keyword);
}
