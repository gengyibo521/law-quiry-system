import request from './lawyer'

/**
 * 获取律师案例列表
 * @param {Object} params - 请求参数
 * @param {number} [params.pageNum] - 页码
 * @param {number} [params.pageSize] - 每页数量
 * @param {string} [params.caseType] - 案例类型
 * @returns {Promise}
 */
export function getLawyerCaseList(params = {}) {
  return request.get('/lawyerCase/list', { params })
}

/**
 * 获取案例详情
 * @param {number} id - 案例 ID
 * @returns {Promise}
 */
export function getLawyerCaseDetail(id) {
  if (!id) {
    return Promise.reject(new Error('案例 ID 不能为空'))
  }
  return request.get(`/lawyerCase/${id}`)
}

/**
 * 创建律师案例
 * @param {Object} data - 案例数据
 * @returns {Promise}
 */
export function createLawyerCase(data) {
  return request.post('/lawyerCase/add', data)
}

/**
 * 更新律师案例
 * @param {Object} data - 案例数据
 * @returns {Promise}
 */
export function updateLawyerCase(data) {
  return request.put('/lawyerCase/update', data)
}

/**
 * 删除律师案例
 * @param {number} id - 案例 ID
 * @returns {Promise}
 */
export function deleteLawyerCase(id) {
  if (!id) {
    return Promise.reject(new Error('案例 ID 不能为空'))
  }
  return request.delete(`/lawyerCase/delete/${id}`)
}
