import request from '../utils/request'

/**
 * 获取首页统计卡片数据
 * @returns {Promise}
 */
export function getSummary() {
  return request({
    url: '/dashboard/summary',
    method: 'get'
  })
}

/**
 * 获取最新失物列表
 * @param {number} limit - 条数
 * @returns {Promise}
 */
export function getLatestItems(limit = 5) {
  return request({
    url: '/dashboard/latest-items',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取待审核认领列表
 * @param {number} limit - 条数
 * @returns {Promise}
 */
export function getPendingClaims(limit = 5) {
  return request({
    url: '/dashboard/pending-claims',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取近 N 天趋势数据
 * @param {number} days - 天数
 * @returns {Promise}
 */
export function getTrend(days = 7) {
  return request({
    url: '/dashboard/trend',
    method: 'get',
    params: { days }
  })
}
