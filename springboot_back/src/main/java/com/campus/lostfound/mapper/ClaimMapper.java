package com.campus.lostfound.mapper;

import com.campus.lostfound.entity.ClaimApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 认领申请Mapper接口 - 核心审核流程
 */
@Mapper
public interface ClaimMapper {

    /**
     * 查询认领申请详情，联查物品标题、申请人姓名
     */
    ClaimApplication selectClaimById(@Param("id") Long id);

    /**
     * 我的认领申请分页，联查物品信息
     */
    List<ClaimApplication> selectMyClaimsPage(Map<String, Object> params);

    /**
     * 统计我的申请总数
     */
    Long countMyClaimsPage(Map<String, Object> params);

    /**
     * 管理员审核列表分页，联查申请、物品、申请人、发布人
     */
    List<ClaimApplication> selectClaimAuditPage(Map<String, Object> params);

    /**
     * 统计审核列表总数
     */
    Long countClaimAuditPage(Map<String, Object> params);

    /**
     * 查询同一用户对同一物品的未结束申请(防止重复申请)
     */
    List<ClaimApplication> selectPendingClaimByItemAndUser(Map<String, Object> params);

    /**
     * 提交认领申请
     */
    int insert(ClaimApplication claim);

    /**
     * 更新申请
     */
    int updateById(ClaimApplication claim);

    /**
     * 更新申请状态
     */
    int updateStatus(Map<String, Object> params);

    /**
     * 审核通过时，同一物品其他待审核申请改为已拒绝
     */
    int updateOtherClaimsRejected(Map<String, Object> params);

    /**
     * 查询物品的待审核申请数量
     */
    int getPendingClaimCount(@Param("itemId") Long itemId);
}
