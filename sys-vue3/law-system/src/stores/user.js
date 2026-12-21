import { defineStore } from 'pinia'
import { ref } from 'vue'
import { userLogin, userRegister } from '@/api/user/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(sessionStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(sessionStorage.getItem('userInfo') || '{}'))
  // 新增：律师相关字段
  const isLawyer = ref(sessionStorage.getItem('isLawyer') === '1' ? 1 : 0)
  const lawyerId = ref(sessionStorage.getItem('lawyerId') || '')

  //登录
  const login = async (account, password) => {
    try {
      //打印一下登录数据
      // console.log('登录数据:', account, password)
      const response = await userLogin({ account, password })

      if (response.code === 200 && response.data) {
        token.value = response.data.token
        userInfo.value = {
          id: response.data.id,
          account: response.data.account,
          name: response.data.name,
          avatar: response.data.avatar || '',
        }
        // 新增：保存律师相关字段
        isLawyer.value = response.data.isLawyer || 0
        lawyerId.value = response.data.lawyerId || ''

        sessionStorage.setItem('token', response.data.token)
        sessionStorage.setItem('userInfo', JSON.stringify(response.data))
        sessionStorage.setItem('isLawyer', response.data.isLawyer || 0)
        sessionStorage.setItem('lawyerId', response.data.lawyerId || '')
        // sessionStorage.setItem('lawyerUserId', response.data.id || 0)
        return { success: true, data: response.data }
      } else {
        return { success: false, msg: response.msg || '登录失败' }
      }
    } catch (error) {
      console.error('登录失败:', error)
      return { success: false, msg: error.message || '登录失败' }
    }
  }

  // 注册
  const register = async (registerData) => {
    try {
      const response = await userRegister(registerData)

      if (response.code === 200 && response.data) {
        // 注册成功，直接保存返回的用户信息和 token
        token.value = response.data.token
        userInfo.value = {
          id: response.data.id,
          account: response.data.account,
          name: response.data.name,
          avatar: response.data.avatar || '',
        }
        isLawyer.value = response.data.isLawyer || 0
        lawyerId.value = response.data.lawyerId || ''

        sessionStorage.setItem('token', response.data.token)
        sessionStorage.setItem('userInfo', JSON.stringify(response.data))
        sessionStorage.setItem('isLawyer', response.data.isLawyer || 0)
        sessionStorage.setItem('lawyerId', response.data.lawyerId || '')
        // sessionStorage.setItem('lawyerUserId', response.data.id || 0)

        return { success: true, msg: '注册成功', data: response.data }
      } else {
        return { success: false, msg: response.msg || '注册失败' }
      }
    } catch (error) {
      console.error('注册失败:', error)
      return { success: false, msg: error.message || '注册失败' }
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userInfo')
    sessionStorage.removeItem('isLawyer')
    sessionStorage.removeItem('lawyerId')
    // sessionStorage.removeItem('lawyerUserId')
  }

  const isLoggedIn = () => {
    return !!token.value
  }
  // 新增：是否是律师
  const isLawyerUser = () => {
    return isLawyer.value === 1
  }

  return {
    token,
    userInfo,
    isLawyer,
    lawyerId,
    login,
    register,
    logout,
    isLoggedIn,
    isLawyerUser,
  }
})
