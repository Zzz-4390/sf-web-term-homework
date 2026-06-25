import request from '../utils/request'

/**
 * 分页查询物品列表
 * @param {Object} params - { pageNum, pageSize, keyword, itemType, categoryId, locationId, status }
 * @returns {Promise}
 */
export function getItemPage(params) {
  return request({
    url: '/items',
    method: 'get',
    params
  })
}

/**
 * 获取物品详情
 * @param {number} id - 物品ID
 * @returns {Promise}
 */
export function getItemDetail(id) {
  return request({
    url: `/items/${id}`,
    method: 'get'
  })
}

/**
 * 发布失物/拾物
 * @param {Object} data - 物品信息
 * @returns {Promise}
 */
export function publishItem(data) {
  return request({
    url: '/items',
    method: 'post',
    data
  })
}

/**
 * 修改物品
 * @param {number} id - 物品ID
 * @param {Object} data - 修改信息
 * @returns {Promise}
 */
export function updateItem(id, data) {
  return request({
    url: `/items/${id}`,
    method: 'put',
    data
  })
}

/**
 * 下架物品
 * @param {number} id - 物品ID
 * @param {string} reason - 下架原因
 * @returns {Promise}
 */
export function offlineItem(id, reason) {
  return request({
    url: `/items/${id}/offline`,
    method: 'put',
    data: { reason }
  })
}

/**
 * 删除物品
 * @param {number} id - 物品ID
 * @returns {Promise}
 */
export function deleteItem(id) {
  return request({
    url: `/items/${id}`,
    method: 'delete'
  })
}
