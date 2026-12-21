import request from '@/api/lawyer'

/**
 * 提交新的咨询申请
 * @param {Object} data - 咨询申请数据
 */
export function submitConsultApply(data) {
  return request.post('/consult', data)
}

/**
 * 根据 ID 查询咨询申请详情
 * @param {number} id - 咨询申请 ID
 */
export function getConsultApplyDetail(id) {
  return request.get(`/consult/${id}`)
}

/**
 * 根据用户 ID 查询咨询申请列表
 * @param {number} userId - 用户 ID
 */
export function getConsultAppliesByUserId(userId, isPublic = false) {
  return request.get(`/consult/user/${userId}`, {
    params: { isPublic },
  })
}

/**
 * 根据律师 ID 查询咨询申请列表
 * @param {number} lawyerId - 律师 ID
 */
export function getConsultAppliesByLawyerId(lawyerId) {
  return request.get(`/consult/lawyer/${lawyerId}`)
}

/**
 * 律师回复咨询申请
 * @param {number} id - 咨询申请 ID
 * @param {string} responseContent - 回复内容
 */
export function respondConsultApply(id, responseContent) {
  return request.put(`/consult/response/${id}`, null, {
    params: { responseContent },
  })
}

/**
 * 更新问题解决状态
 * @param {number} id - 咨询申请 ID
 * @param {number} isResolved - 是否解决 (0-未解决，1-已解决)
 */
export function updateConsultResolvedStatus(id, isResolved) {
  return request.put(`/consult/resolved/${id}`, null, {
    params: { isResolved },
  })
}

export function getLawyerDetail(lawyerId) {
  return request.get(`user/${lawyerId}`)
}
/**
 * AI 对话 - 流式请求
 * @param {Object} data - 请求参数 {memoryId, message}
 * @returns {ReadableStream} 返回可读流
 */
export async function chatWithAIStream(data) {
  //获取 token
  const token = sessionStorage.getItem('token')
  const response = await fetch(`/api/ai/chat`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      //添加token
      token: token || '',
    },
    body: JSON.stringify(data),
  })

  // 处理401错误，跳转到登录页
  if (response.status === 401) {
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('isLawyer')
    const currentPath = window.location.pathname + window.location.search
    window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}&needLogin=1`
    return response
  }

  return response
}

/**
 * 用户登录
 * @param {Object} data - { account, password }
 */
export function userLogin(data) {
  // console.log('userLogin', data)
  return request.post('/login', data)
}

/**
 * 用户注册
 * @param {Object} data - { phone, code, username, password, userType }
 */
export function userRegister(data) {
  return request.post('/register', data)
}
/**
 * 发送短信验证码
 * @param {Object} data - { phone }
 */
export function sendSmsCode(data) {
  return request.post('/sendSmsCode', data)
}
/**
 * 退出登录
 */
export function userLogout() {
  return request.post('/user/logout')
}

/**
 * 获取用户信息
 * @param {number} id - 用户 ID
 */
export function getUserInfo(id) {
  return request.get(`/userInfo/${id}`)
}
/**
 * 更新用户信息
 * @param {Object} data - 用户信息数据 {id, name, password, avatar, phone, email, location}
 */
export function updateUserInfo(data) {
  return request.put('/user', data)
}

/**
 * 获取公共咨询申请列表
 * @param {Object} params - 请求参数
 * @param {number} [params.pageNum] - 页码
 * @param {number} [params.pageSize] - 每页数量
 */
export function getPublicConsultApplies(params = {}) {
  return request.get('/consult/public', { params })
}

/**
 * 修改咨询申请
 * @param {Object} data - 咨询申请数据
 */
export function updateConsultApply(data) {
  return request.put('/consult/update', data)
}

/**
 * 删除咨询申请
 * @param {number} id - 咨询申请 ID
 */
export function deleteConsultApply(id) {
  return request.delete(`/consult/delete/${id}`)
}

/**
 * 拒绝律师
 * @param {Object} data - 咨询申请数据
 */
export function cancelConsultApply(data) {
  return request.put('/consult/cancel', data)
}

/**
 * 取消咨询申请
 * @param {number} id - 咨询申请 ID
 */
export function cancelConsultById(id) {
  return request.put(`/consult/cancel/${id}`)
}

/**
 * 根据条件查询咨询申请列表
 * @param {Object} dto - 查询参数
 * @param {number} [dto.lawyerUserId] - 律师的用户ID
 * @param {number} [dto.lawyerId] - 律师的ID
 * @param {boolean} [dto.isPublicHelp] - 是否公共咨询申请
 * @param {number} [dto.applyStatus] - 咨询记录状态：1-待解决，2-已拒绝，3-待接单，4-已取消
 * @param {number} [dto.isResolved] - 是否解决：0-未解决，1-已解决
 * @param {number} [dto.userId] - 用户的用户ID
 */
// 新代码（正确）
export function searchConsultByDto(dto) {
  return request.get('/consult/searchByDto', { params: dto })
}
