import request from '../utils/request'

/**
 * 获取我的通知列表
 * @param {Object} params - { pageNum, pageSize, readStatus }
 * @returns {Promise}
 */
export function getMyNotices(params) {
  return request({
    url: '/notices/my',
    method: 'get',
    params
  })
}

/**
 * 标记通知为已读
 * @param {number} id - 通知ID
 * @returns {Promise}
 */
export function markAsRead(id) {
  return request({
    url: `/notices/${id}/read`,
    method: 'put'
  })
}

/**
 * 获取未读通知数量
 * @returns {Promise}
 */
export function getUnreadCount() {
  return request({
    url: '/notices/unread-count',
    method: 'get'
  })
}

/**
 * 全部标记为已读
 * @returns {Promise}
 */
export function markAllAsRead() {
  return request({
    url: '/notices/read-all',
    method: 'put'
  })
}
