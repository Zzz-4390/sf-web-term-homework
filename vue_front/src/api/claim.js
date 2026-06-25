import request from '../utils/request'

/**
 * 提交认领申请
 * @param {number} itemId - 物品ID
 * @param {Object} data - { proofDesc, proofImageUrl, pickupTime }
 * @returns {Promise}
 */
export function submitClaim(itemId, data) {
  return request({
    url: `/items/${itemId}/claims`,
    method: 'post',
    data
  })
}

/**
 * 取消认领申请
 * @param {number} id - 认领申请ID
 * @returns {Promise}
 */
export function cancelClaim(id) {
  return request({
    url: `/claims/${id}/cancel`,
    method: 'put'
  })
}

/**
 * 获取我的认领申请
 * @param {Object} params - { pageNum, pageSize, status }
 * @returns {Promise}
 */
export function getMyClaims(params) {
  return request({
    url: '/claims/my',
    method: 'get',
    params
  })
}

/**
 * 获取认领审核列表（管理员）
 * @param {Object} params - { pageNum, pageSize, status, keyword }
 * @returns {Promise}
 */
export function getAuditList(params) {
  return request({
    url: '/admin/claims',
    method: 'get',
    params
  })
}

/**
 * 审核通过
 * @param {number} id - 认领申请ID
 * @param {Object} data - { auditRemark }
 * @returns {Promise}
 */
export function approveClaim(id, data) {
  return request({
    url: `/admin/claims/${id}/approve`,
    method: 'put',
    data
  })
}

/**
 * 审核拒绝
 * @param {number} id - 认领申请ID
 * @param {Object} data - { auditRemark }
 * @returns {Promise}
 */
export function rejectClaim(id, data) {
  return request({
    url: `/admin/claims/${id}/reject`,
    method: 'put',
    data
  })
}
