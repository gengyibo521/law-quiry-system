import axios from 'axios'

export const BASE_URL = '/api/v1'

const request = axios.create({
  baseURL: BASE_URL,
  timeout: 10000,
})
// 请求拦截器
request.interceptors.request.use(
  (config) => {
    // 添加 token 到请求头
    const token = sessionStorage.getItem('token')
    if (token) {
      // 在请求头中添加 token
      config.headers['token'] = token
    }
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  },
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  (error) => {
    console.error('请求错误:', error)
    // 处理401错误，跳转到登录页
    if (error.response && error.response.status === 401) {
      // 清除本地存储的token
      sessionStorage.removeItem('token')
      sessionStorage.removeItem('isLawyer')
      // 跳转到登录页，携带当前路径作为redirect参数
      const currentPath = window.location.pathname + window.location.search
      window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}&needLogin=1`
    }
    return Promise.reject(error)
  },
)
export default request

export function getLawyerList(params) {
  return request.get('/lawyer/list', { params })
}

export function getLawyerDetail(id) {
  if (!id) {
    return Promise.reject(new Error('律师 ID 不能为空'))
  }
  return request.get(`/lawyer/${id}`)
}

export function addLawyer(data) {
  return request.post('/lawyer/', data)
}

export function updateLawyer(id, data) {
  return request.put(`/lawyer/${id}`, data)
}

export function deleteLawyer(id) {
  return request.delete(`/lawyer/${id}`)
}

export function batchGetLawyers(data) {
  return request.post('/lawyer/batch', data)
}
// lawyer_experience
export function getLawyerExperiences(lawyerId) {
  return request.get(`/lawyer/experience/${lawyerId}`)
}

export function addExperience(data) {
  return request.post('/lawyer/experience', data)
}

export function updateExperience(id, data) {
  return request.put(`/lawyer/experience/${id}`, data)
}

export function deleteExperience(id) {
  return request.delete(`/lawyer/experience/${id}`)
}
/**
 * 注销律师身份
 * @description 将律师身份退回为普通用户
 */
export function cancelLawyerIdentity(data) {
  return request.delete('/lawyer/cancel', { data })
}
