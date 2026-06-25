import request from '../utils/request'

/**
 * 获取校园地点列表
 * @param {string} keyword - 搜索关键字
 * @returns {Promise}
 */
export function getLocations(keyword) {
  return request({
    url: '/locations',
    method: 'get',
    params: { keyword }
  })
}
