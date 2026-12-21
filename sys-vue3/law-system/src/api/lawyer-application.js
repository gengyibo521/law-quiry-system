import request from './lawyer'

/**
 * 提交律师申请
 * @param {Object} data - 申请数据
 * @returns {Promise}
 */
export function submitApplication(data) {
  // 处理日期格式
  if (data.experiences && Array.isArray(data.experiences)) {
    data.experiences = data.experiences.map((exp) => ({
      ...exp,
      startTime: exp.startTime ? new Date(exp.startTime + '-01') : null,
      endTime: exp.endTime ? new Date(exp.endTime + '-01') : null,
    }))
  }

  return request.post('/lawyer-application', data)
}

/**
 * 获取用户的申请记录列表
 * @param {number} userId - 用户 ID
 * @returns {Promise}
 */
export function getApplicationRecords(userId) {
  return request.get('/lawyer-application/records', {
    params: { userId },
  })
}

/**
 * 获取申请详情
 * @param {number} id - 申请 ID
 * @returns {Promise}
 */
export function getApplicationDetail(id) {
  if (!id) {
    return Promise.reject(new Error('申请 ID 不能为空'))
  }
  return request.get(`/lawyer-application/${id}`)
}

/**
 * 编辑申请（重新申请）
 * @param {Object} data - 申请数据
 * @returns {Promise}
 */
export function editApplication(data) {
  return request.put('/lawyer-application', data)
}

/**
 * 接受律师资格
 * @param {number} userId - 用户 ID
 * @returns {Promise}
 */
export function acceptLawyerQualification(userId) {
  return request.put('/lawyer-application/accept', null, {
    params: { userId },
  })
}

/**
 * 取消律师资格申请
 * @param {number} userId - 用户 ID
 * @returns {Promise}
 */
export function cancelApplication(userId) {
  return request.put('/lawyer-application/cancel', null, {
    params: { userId },
  })
}
