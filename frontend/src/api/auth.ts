import axios from 'axios'
import type { User, LoginCredentials, RegisterData, AuthResponse } from '@/types/auth'

// 创建认证专用的axios实例
const authApi = axios.create({
  baseURL: '/api/v1/auth',
  timeout: 10000,
})

// 请求拦截器 - 添加认证token
authApi.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 处理认证错误
authApi.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // 认证失败，清除本地token
      localStorage.removeItem('authToken')
      localStorage.removeItem('user')
    }
    return Promise.reject(error)
  }
)

// 认证API接口
export const authApiService = {
  /**
   * 用户登录
   */
  async login(credentials: LoginCredentials): Promise<AuthResponse> {
    const response = await authApi.post<AuthResponse>('/login', credentials)
    return response.data
  },

  /**
   * 用户注册
   */
  async register(userData: RegisterData): Promise<AuthResponse> {
    const response = await authApi.post<AuthResponse>('/register', userData)
    return response.data
  },

  /**
   * 刷新访问令牌
   */
  async refreshToken(): Promise<AuthResponse> {
    const response = await authApi.post<AuthResponse>('/refresh')
    return response.data
  },

  /**
   * 用户登出
   */
  async logout(): Promise<void> {
    try {
      await authApi.post('/logout')
    } finally {
      // 无论服务器是否成功，都清除本地数据
      localStorage.removeItem('authToken')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('user')
    }
  },

  /**
   * 获取当前用户信息
   */
  async getCurrentUser(): Promise<User> {
    const response = await authApi.get<User>('/me')
    return response.data
  },

  /**
   * 更新用户信息
   */
  async updateProfile(userData: Partial<User>): Promise<User> {
    const response = await authApi.put<User>('/profile', userData)
    return response.data
  },

  /**
   * 修改密码
   */
  async changePassword(
    currentPassword: string,
    newPassword: string
  ): Promise<void> {
    await authApi.put('/password', {
      currentPassword,
      newPassword
    })
  },

  /**
   * 请求密码重置
   */
  async requestPasswordReset(email: string): Promise<void> {
    await authApi.post('/password/reset/request', { email })
  },

  /**
   * 重置密码
   */
  async resetPassword(
    token: string,
    newPassword: string
  ): Promise<AuthResponse> {
    const response = await authApi.post<AuthResponse>('/password/reset', {
      token,
      newPassword
    })
    return response.data
  }
}

export default authApiService