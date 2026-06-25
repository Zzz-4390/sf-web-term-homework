package com.campus.lostfound.service.impl;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.entity.ClaimApplication;
import com.campus.lostfound.entity.ItemStatusLog;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.mapper.ClaimMapper;
import com.campus.lostfound.mapper.ItemMapper;
import com.campus.lostfound.mapper.StatusLogMapper;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 认领申请服务实现类
 */
@Service
public class ClaimServiceImpl implements ClaimService {

    private final ClaimMapper claimMapper;
    private final ItemMapper itemMapper;
    private final StatusLogMapper statusLogMapper;
    private final NoticeService noticeService;

    @Autowired
    public ClaimServiceImpl(ClaimMapper claimMapper,
                            ItemMapper itemMapper,
                            StatusLogMapper statusLogMapper,
                            NoticeService noticeService) {
        this.claimMapper = claimMapper;
        this.itemMapper = itemMapper;
        this.statusLogMapper = statusLogMapper;
        this.noticeService = noticeService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitClaim(Long itemId, Long applicantId, String proofDesc, String proofImageUrl, String pickupTime) {
        // 查询物品
        com.campus.lostfound.entity.LostFoundItem item = itemMapper.selectItemDetail(itemId);
        if (item == null) {
            throw new BusinessException("物品不存在");
        }

        // 校验物品必须待认领
        if (item.getStatus() != 1) {
            throw new BusinessException("该物品当前状态不允许认领");
        }

        // 不能认领自己的物品
        if (item.getOwnerId().equals(applicantId)) {
            throw new BusinessException("不能认领自己发布的物品");
        }

        // 不能重复申请
        Map<String, Object> pendingParams = new HashMap<>();
        pendingParams.put("applicantId", applicantId);
        pendingParams.put("itemId", itemId);
        List<ClaimApplication> pendingClaims = claimMapper.selectPendingClaimByItemAndUser(pendingParams);
        if (pendingClaims != null && !pendingClaims.isEmpty()) {
            throw new BusinessException("您已申请过该物品，请勿重复申请");
        }

        // 创建认领申请
        ClaimApplication claim = new ClaimApplication();
        claim.setClaimNo(generateBusinessNo("CL"));
        claim.setItemId(itemId);
        claim.setApplicantId(applicantId);
        claim.setProofDesc(proofDesc);
        claim.setProofImageUrl(proofImageUrl);
        claim.setStatus(1); // 待审核
        if (pickupTime != null && !pickupTime.isEmpty()) {
            // 兼容 "yyyy-MM-dd HH:mm:ss" 和 "yyyy-MM-dd" 两种格式
            try {
                claim.setPickupTime(LocalDateTime.parse(pickupTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                claim.setPickupTime(LocalDate.parse(pickupTime, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay());
            }
        }
        claim.setCreateTime(LocalDateTime.now());
        claim.setUpdateTime(LocalDateTime.now());
        claimMapper.insert(claim);

        // 物品变更为审核中
        Map<String, Object> statusParams = new HashMap<>();
        statusParams.put("id", itemId);
        statusParams.put("status", 2);
        itemMapper.updateStatus(statusParams);

        // 写入状态日志
        ItemStatusLog statusLog = new ItemStatusLog();
        statusLog.setItemId(itemId);
        statusLog.setFromStatus(1);
        statusLog.setToStatus(2);
        statusLog.setOperatorId(applicantId);
        statusLog.setReason("提交认领申请");
        statusLog.setCreateTime(LocalDateTime.now());
        statusLogMapper.insert(statusLog);
    }

    @Override
    public PageResult<Map<String, Object>> getMyClaims(Long userId, int pageNum, int pageSize, Integer status) {
        int offset = (pageNum - 1) * pageSize;
        Map<String, Object> params = new HashMap<>();
        params.put("applicantId", userId);
        params.put("offset", offset);
        params.put("pageSize", pageSize);
        params.put("status", status);

        long total = claimMapper.countMyClaimsPage(params);
        List<ClaimApplication> claimList = claimMapper.selectMyClaimsPage(params);

        List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (ClaimApplication claim : claimList) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", claim.getId());
            map.put("claimNo", claim.getClaimNo());
            map.put("itemId", claim.getItemId());
            map.put("applicantId", claim.getApplicantId());
            map.put("proofDesc", claim.getProofDesc());
            map.put("proofImageUrl", claim.getProofImageUrl());
            map.put("status", claim.getStatus());
            map.put("auditUserId", claim.getAuditUserId());
            map.put("auditRemark", claim.getAuditRemark());
            map.put("auditTime", claim.getAuditTime());
            map.put("pickupTime", claim.getPickupTime());
            map.put("createTime", claim.getCreateTime());
            map.put("updateTime", claim.getUpdateTime());
            // 联表查询字段
            map.put("itemTitle", claim.getItemTitle());
            map.put("itemImageUrl", claim.getItemImageUrl());
            map.put("itemType", claim.getItemType());
            map.put("itemStatus", claim.getItemStatus());
            map.put("ownerId", claim.getOwnerId());
            map.put("ownerName", claim.getOwnerName());
            list.add(map);
        }

        return new PageResult<>(total, pageNum, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelClaim(Long claimId, Long userId) {
        // 查询申请
        ClaimApplication claim = claimMapper.selectClaimById(claimId);
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        // 仅申请本人可取消
        if (!claim.getApplicantId().equals(userId)) {
            throw new BusinessException("无权取消他人的认领申请");
        }
        if (claim.getStatus() != 1) {
            throw new BusinessException("仅待审核状态的申请可以取消");
        }

        // 更新申请为已取消
        Map<String, Object> claimStatusParams = new HashMap<>();
        claimStatusParams.put("id", claimId);
        claimStatusParams.put("status", 4); // 已取消
        claimMapper.updateStatus(claimStatusParams);

        // 如该物品无其他待审核申请，则物品恢复待认领
        int pendingCount = claimMapper.getPendingClaimCount(claim.getItemId());
        if (pendingCount == 0) {
            Map<String, Object> itemStatusParams = new HashMap<>();
            itemStatusParams.put("id", claim.getItemId());
            itemStatusParams.put("status", 1); // 待认领
            itemMapper.updateStatus(itemStatusParams);

            // 写入状态日志
            ItemStatusLog statusLog = new ItemStatusLog();
            statusLog.setItemId(claim.getItemId());
            statusLog.setFromStatus(2);
            statusLog.setToStatus(1);
            statusLog.setOperatorId(userId);
            statusLog.setReason("认领申请已取消，物品恢复待认领");
            statusLog.setCreateTime(LocalDateTime.now());
            statusLogMapper.insert(statusLog);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveClaim(Long claimId, Long auditUserId, String auditRemark) {
        // 查询申请
        ClaimApplication claim = claimMapper.selectClaimById(claimId);
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        if (claim.getStatus() != 1) {
            throw new BusinessException("该申请已被处理");
        }

        // 更新申请为通过
        Map<String, Object> claimStatusParams = new HashMap<>();
        claimStatusParams.put("id", claimId);
        claimStatusParams.put("status", 2);
        claimStatusParams.put("auditUserId", auditUserId);
        claimStatusParams.put("auditRemark", auditRemark);
        claimStatusParams.put("auditTime", LocalDateTime.now());
        claimMapper.updateStatus(claimStatusParams);

        // 更新物品为已认领
        Map<String, Object> itemStatusParams = new HashMap<>();
        itemStatusParams.put("id", claim.getItemId());
        itemStatusParams.put("status", 3);
        itemMapper.updateStatus(itemStatusParams);

        // 写入物品状态日志
        ItemStatusLog statusLog = new ItemStatusLog();
        statusLog.setItemId(claim.getItemId());
        statusLog.setFromStatus(2);
        statusLog.setToStatus(3);
        statusLog.setOperatorId(auditUserId);
        statusLog.setReason("审核通过：" + (auditRemark != null ? auditRemark : ""));
        statusLog.setCreateTime(LocalDateTime.now());
        statusLogMapper.insert(statusLog);

        // 同一物品其他待审核申请自动拒绝
        Map<String, Object> rejectParams = new HashMap<>();
        rejectParams.put("itemId", claim.getItemId());
        rejectParams.put("excludeClaimId", claimId);
        rejectParams.put("auditUserId", auditUserId);
        rejectParams.put("auditRemark", "该物品已被他人认领");
        List<ClaimApplication> rejectedClaims = claimMapper.selectPendingClaimByItemAndUser(rejectParams);
        if (rejectedClaims != null) {
            for (ClaimApplication pending : rejectedClaims) {
                Map<String, Object> rejectStatus = new HashMap<>();
                rejectStatus.put("id", pending.getId());
                rejectStatus.put("status", 3);
                rejectStatus.put("auditUserId", auditUserId);
                rejectStatus.put("auditRemark", "该物品已被他人认领");
                rejectStatus.put("auditTime", LocalDateTime.now());
                claimMapper.updateStatus(rejectStatus);

                // 发送通知给被拒绝的申请人
                noticeService.sendNotice(
                        pending.getApplicantId(),
                        "认领申请未通过",
                        "您申请的物品已被他人认领，申请已自动拒绝。",
                        4, pending.getId()
                );
            }
        }

        // 发送通知给申请人
        noticeService.sendNotice(
                claim.getApplicantId(),
                "认领申请通过",
                "您申请的认领已通过审核，请及时联系发布人取回物品。",
                4, claimId
        );

        // 发送通知给发布人（通过ItemMapper查询物品发布人ID）
        com.campus.lostfound.entity.LostFoundItem item = itemMapper.selectItemDetail(claim.getItemId());
        if (item != null) {
            noticeService.sendNotice(
                    item.getOwnerId(),
                    "物品已被认领",
                    "您的物品（" + (item.getTitle() != null ? item.getTitle() : "ID: " + item.getId()) + "）已被认领，请及时处理。",
                    4, claim.getItemId()
            );
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectClaim(Long claimId, Long auditUserId, String auditRemark) {
        // 查询申请
        ClaimApplication claim = claimMapper.selectClaimById(claimId);
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        if (claim.getStatus() != 1) {
            throw new BusinessException("该申请已被处理");
        }

        // 更新申请为拒绝
        Map<String, Object> claimStatusParams = new HashMap<>();
        claimStatusParams.put("id", claimId);
        claimStatusParams.put("status", 3);
        claimStatusParams.put("auditUserId", auditUserId);
        claimStatusParams.put("auditRemark", auditRemark);
        claimStatusParams.put("auditTime", LocalDateTime.now());
        claimMapper.updateStatus(claimStatusParams);

        // 如无其他待审核申请，则物品恢复待认领
        int pendingCount = claimMapper.getPendingClaimCount(claim.getItemId());
        if (pendingCount == 0) {
            Map<String, Object> itemStatusParams = new HashMap<>();
            itemStatusParams.put("id", claim.getItemId());
            itemStatusParams.put("status", 1);
            itemMapper.updateStatus(itemStatusParams);

            // 写入状态日志
            ItemStatusLog statusLog = new ItemStatusLog();
            statusLog.setItemId(claim.getItemId());
            statusLog.setFromStatus(2);
            statusLog.setToStatus(1);
            statusLog.setOperatorId(auditUserId);
            statusLog.setReason("审核拒绝，物品恢复待认领：" + (auditRemark != null ? auditRemark : ""));
            statusLog.setCreateTime(LocalDateTime.now());
            statusLogMapper.insert(statusLog);
        }

        // 发送通知给申请人
        noticeService.sendNotice(
                claim.getApplicantId(),
                "认领申请未通过",
                "您的认领申请已被拒绝，原因：" + (auditRemark != null ? auditRemark : "凭证信息不匹配"),
                4, claimId
        );
    }

    @Override
    public PageResult<Map<String, Object>> getAuditList(int pageNum, int pageSize, Integer status, String keyword) {
        int offset = (pageNum - 1) * pageSize;
        Map<String, Object> params = new HashMap<>();
        params.put("offset", offset);
        params.put("pageSize", pageSize);
        params.put("status", status);
        params.put("keyword", keyword);

        long total = claimMapper.countClaimAuditPage(params);
        List<ClaimApplication> claimList = claimMapper.selectClaimAuditPage(params);

        List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (ClaimApplication claim : claimList) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", claim.getId());
            map.put("claimNo", claim.getClaimNo());
            map.put("itemId", claim.getItemId());
            map.put("applicantId", claim.getApplicantId());
            map.put("proofDesc", claim.getProofDesc());
            map.put("proofImageUrl", claim.getProofImageUrl());
            map.put("status", claim.getStatus());
            map.put("auditUserId", claim.getAuditUserId());
            map.put("auditRemark", claim.getAuditRemark());
            map.put("auditTime", claim.getAuditTime());
            map.put("pickupTime", claim.getPickupTime());
            map.put("createTime", claim.getCreateTime());
            // 联表查询字段
            map.put("itemTitle", claim.getItemTitle());
            map.put("itemImageUrl", claim.getItemImageUrl());
            map.put("itemStatus", claim.getItemStatus());
            map.put("applicantName", claim.getApplicantName());
            map.put("applicantAvatar", claim.getApplicantAvatar());
            map.put("ownerName", claim.getOwnerName());
            list.add(map);
        }

        return new PageResult<>(total, pageNum, pageSize, list);
    }
    private String generateBusinessNo(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        int random = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return prefix + timestamp + random;
    }
}
