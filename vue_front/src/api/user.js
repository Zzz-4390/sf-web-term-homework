import request from '../utils/request'

/**
 * 分页获取用户列表（管理员）
 * @param {Object} params - { pageNum, pageSize, keyword, userType, status }
 * @returns {Promise}
 */
export function getUserPage(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

/**
 * 新增用户
 * @param {Object} data - 用户信息
 * @returns {Promise}
 */
export function createUser(data) {
  return request({
    url: '/admin/users',
    method: 'post',
    data
  })
}

/**
 * 修改用户状态
 * @param {number} id - 用户ID
 * @param {number} status - 状态
 * @returns {Promise}
 */
export function updateUserStatus(id, status) {
  return request({
    url: `/admin/users/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/**
 * 分配用户角色
 * @param {number} id - 用户ID
 * @param {number[]} roleIds - 角色ID数组
 * @returns {Promise}
 */
export function updateUserRoles(id, roleIds) {
  return request({
    url: `/admin/users/${id}/roles`,
    method: 'put',
    data: { roleIds }
  })
}

/**
 * 获取所有角色列表
 * @returns {Promise}
 */
export function getAllRoles() {
  return request({
    url: '/admin/users/roles',
    method: 'get'
  })
}
