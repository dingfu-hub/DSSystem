import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, LoginCredentials, RegisterData } from '../types/auth'
import { authApiService } from '../api/auth'
import { useToast } from '../composables/useToast'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const user = ref<User | null>(null)
  const token = ref<string | null>(null)
  const refreshToken = ref<string | null>(null)
  const isAuthenticated = computed(() => !!user.value && !!token.value)
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  // 获取通知组件
  const { showSuccess, showError } = useToast()

  // 获取用户类型
  const isBusinessUser = computed(() => user.value?.userType === 'TOB')
  const isPersonalUser = computed(() => user.value?.userType === 'TOC')

  // 获取用户全名
  const userFullName = computed(() => {
    if (!user.value) return ''
    return `${user.value.firstName} ${user.value.lastName}`.trim()
  })

  // 获取公司名称（仅适用于企业用户）
  const companyName = computed(() => user.value?.companyName || '')

  // Actions
  /**
   * 用户登录
   */
  const login = async (credentials: LoginCredentials) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await authApiService.login(credentials)
      
      // 更新状态
      user.value = response.data.user
      token.value = response.data.token
      refreshToken.value = response.data.refreshToken || null
      
      // 保存到本地存储
      localStorage.setItem('authToken', response.token)
      if (response.refreshToken) {
        localStorage.setItem('refreshToken', response.refreshToken)
      }
      localStorage.setItem('user', JSON.stringify(response.user))
      
      showSuccess('登录成功')
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '登录失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 用户注册
   */
  const register = async (userData: RegisterData) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await authApiService.register(userData)
      
      // 更新状态
      user.value = response.data.user
      token.value = response.data.token
      refreshToken.value = response.data.refreshToken || null
      
      // 保存到本地存储
      localStorage.setItem('authToken', response.token)
      if (response.refreshToken) {
        localStorage.setItem('refreshToken', response.refreshToken)
      }
      localStorage.setItem('user', JSON.stringify(response.user))
      
      showSuccess('注册成功')
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '注册失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 用户登出
   */
  const logout = async () => {
    try {
      await authApiService.logout()
    } catch (err) {
      console.error('登出时发生错误:', err)
    } finally {
      // 清除所有认证状态
      user.value = null
      token.value = null
      refreshToken.value = null
      
      // 清除本地存储
      localStorage.removeItem('authToken')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('user')
      
      showSuccess('已成功登出')
    }
  }

  /**
   * 刷新认证状态
   */
  const refreshAuth = async () => {
    isLoading.value = true
    error.value = null

    try {
      const response = await authApiService.refreshToken()
      
      // 更新状态
      user.value = response.user
      token.value = response.token
      refreshToken.value = response.refreshToken || null
      
      // 保存到本地存储
      localStorage.setItem('authToken', response.token)
      if (response.refreshToken) {
        localStorage.setItem('refreshToken', response.refreshToken)
      }
      localStorage.setItem('user', JSON.stringify(response.user))
      
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '刷新认证失败'
      error.value = errorMessage
      // 刷新失败则登出
      await logout()
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取当前用户信息
   */
  const fetchCurrentUser = async () => {
    if (!token.value) {
      return false
    }

    isLoading.value = true
    error.value = null

    try {
      const currentUser = await authApiService.getCurrentUser()
      user.value = currentUser
      localStorage.setItem('user', JSON.stringify(currentUser))
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '获取用户信息失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 更新用户资料
   */
  const updateProfile = async (userData: Partial<User>) => {
    if (!user.value) {
      error.value = '用户未登录'
      showError('用户未登录')
      return false
    }

    isLoading.value = true
    error.value = null

    try {
      const updatedUser = await authApiService.updateProfile(userData)
      user.value = updatedUser
      localStorage.setItem('user', JSON.stringify(updatedUser))
      showSuccess('资料更新成功')
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '资料更新失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 从本地存储初始化认证状态
   */
  const initializeAuth = () => {
    const storedToken = localStorage.getItem('authToken')
    const storedUser = localStorage.getItem('user')
    
    if (storedToken && storedUser) {
      token.value = storedToken
      try {
        user.value = JSON.parse(storedUser)
      } catch (err) {
        console.error('解析用户数据失败:', err)
        localStorage.removeItem('user')
      }
    }
  }

  /**
   * 修改密码
   */
  const changePassword = async (currentPassword: string, newPassword: string) => {
    if (!user.value) {
      error.value = '用户未登录'
      showError('用户未登录')
      return false
    }

    isLoading.value = true
    error.value = null

    try {
      await authApiService.changePassword(currentPassword, newPassword)
      showSuccess('密码修改成功')
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '密码修改失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 请求密码重置
   */
  const requestPasswordReset = async (email: string) => {
    isLoading.value = true
    error.value = null

    try {
      await authApiService.requestPasswordReset(email)
      showSuccess('密码重置邮件已发送')
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '密码重置请求失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 重置密码
   */
  const resetPassword = async (token: string, newPassword: string) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await authApiService.resetPassword(token, newPassword)
      
      // 如果重置成功，自动登录
      user.value = response.data.user
      token.value = response.data.token
      refreshToken.value = response.data.refreshToken || null
      
      // 保存到本地存储
      localStorage.setItem('authToken', response.token)
      if (response.refreshToken) {
        localStorage.setItem('refreshToken', response.refreshToken)
      }
      localStorage.setItem('user', JSON.stringify(response.user))
      
      showSuccess('密码重置成功')
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '密码重置失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  return {
    // 状态
    user,
    token,
    refreshToken,
    isAuthenticated,
    isLoading,
    error,
    isBusinessUser,
    isPersonalUser,
    userFullName,
    companyName,

    // Actions
    login,
    register,
    logout,
    refreshAuth,
    fetchCurrentUser,
    updateProfile,
    initializeAuth,
    changePassword,
    requestPasswordReset,
    resetPassword
  }
})