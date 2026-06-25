import request from '../utils/request'

/**
 * 获取物品分类列表
 * @returns {Promise}
 */
export function getCategories() {
  return request({
    url: '/categories',
    method: 'get'
  })
}
