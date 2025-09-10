import axios, { AxiosResponse, AxiosError } from 'axios'
import { useNotification } from '@/composables/useNotification'

const { error: showError } = useNotification()

// 创建axios实例
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    // 添加认证token
    const token = localStorage.getItem('access_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    // 添加语言标识
    const language = localStorage.getItem('preferred_language') || 'en'
    config.headers['Accept-Language'] = language
    
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  (response: AxiosResponse) => {
    return response
  },
  async (error: AxiosError) => {
    const originalRequest = error.config as any
    
    // 处理401未授权错误
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true
      
      // 尝试刷新token
      const refreshToken = localStorage.getItem('refresh_token')
      if (refreshToken) {
        try {
          const response = await axios.post(
            `${api.defaults.baseURL}/api/v1/users/refresh-token`,
            { refreshToken }
          )
          
          const { accessToken, refreshToken: newRefreshToken } = response.data
          localStorage.setItem('access_token', accessToken)
          localStorage.setItem('refresh_token', newRefreshToken)
          
          // 重试原请求
          originalRequest.headers.Authorization = `Bearer ${accessToken}`
          return api(originalRequest)
        } catch (refreshError) {
          // 刷新失败，清除tokens并跳转到登录页
          localStorage.removeItem('access_token')
          localStorage.removeItem('refresh_token')
          window.location.href = '/login'
          return Promise.reject(refreshError)
        }
      } else {
        // 没有refresh token，直接跳转登录页
        window.location.href = '/login'
      }
    }
    
    // 处理其他错误
    handleApiError(error)
    return Promise.reject(error)
  }
)

// 统一错误处理
const handleApiError = (error: AxiosError) => {
  const response = error.response
  const data = response?.data as any
  
  let errorMessage = '请求失败，请稍后重试'
  
  if (response) {
    switch (response.status) {
      case 400:
        errorMessage = data?.message || '请求参数错误'
        break
      case 401:
        errorMessage = '登录已过期，请重新登录'
        break
      case 403:
        errorMessage = '权限不足，无法访问该资源'
        break
      case 404:
        errorMessage = '请求的资源不存在'
        break
      case 409:
        errorMessage = data?.message || '数据冲突'
        break
      case 422:
        errorMessage = data?.message || '数据验证失败'
        break
      case 429:
        errorMessage = '请求过于频繁，请稍后重试'
        break
      case 500:
        errorMessage = '服务器内部错误'
        break
      case 502:
        errorMessage = '网关错误'
        break
      case 503:
        errorMessage = '服务暂时不可用'
        break
      default:
        errorMessage = data?.message || `请求失败 (${response.status})`
    }
  } else if (error.code === 'ECONNABORTED') {
    errorMessage = '请求超时，请检查网络连接'
  } else if (error.message) {
    errorMessage = '网络连接失败，请检查网络设置'
  }
  
  // 显示错误通知
  showError('请求失败', errorMessage)
}

// API响应类型
export interface ApiResponse<T = any> {
  success: boolean
  data: T
  message: string
  timestamp: string
}

// 用户相关API类型
export interface LoginRequest {
  identifier: string
  password: string
  rememberMe?: boolean
  clientIp?: string
  userAgent?: string
}

export interface LoginResponse {
  user: UserResponse
  accessToken: string
  refreshToken: string
  expiresIn: number
}

export interface UserRegistrationRequest {
  username: string
  email: string
  password: string
  confirmPassword: string
  firstName?: string
  lastName?: string
  phone?: string
  userType: 'TOC' | 'TOB'
  gender?: 'MALE' | 'FEMALE' | 'OTHER'
  companyName?: string
  companyAddress?: string
  position?: string
  companySize?: 'SMALL' | 'MEDIUM' | 'LARGE' | 'ENTERPRISE'
  taxNumber?: string
  preferredLanguage?: string
  preferredCurrency?: string
  timezone?: string
}

export interface UserResponse {
  id: number
  username: string
  email: string
  firstName?: string
  lastName?: string
  phone?: string
  avatar?: string
  userType: 'TOC' | 'TOB'
  status: string
  roles: string[]
  gender?: 'MALE' | 'FEMALE' | 'OTHER'
  companyName?: string
  companyAddress?: string
  position?: string
  companySize?: 'SMALL' | 'MEDIUM' | 'LARGE' | 'ENTERPRISE'
  taxNumber?: string
  preferredLanguage: string
  preferredCurrency: string
  timezone: string
  emailVerified: boolean
  phoneVerified: boolean
  twoFactorEnabled: boolean
  lastLoginAt?: string
  lastLoginIp?: string
  createdAt: string
  updatedAt: string
}

// 用户API
export const userApi = {
  // 用户注册
  register: (data: UserRegistrationRequest): Promise<AxiosResponse<ApiResponse<UserResponse>>> => {
    return api.post('/api/v1/users/register', data)
  },
  
  // 用户登录
  login: (data: LoginRequest): Promise<AxiosResponse<ApiResponse<LoginResponse>>> => {
    return api.post('/api/v1/users/login', data)
  },
  
  // 用户登出
  logout: (): Promise<AxiosResponse<ApiResponse<{ message: string }>>> => {
    return api.post('/api/v1/users/logout')
  },
  
  // 刷新令牌
  refreshToken: (refreshToken: string): Promise<AxiosResponse<ApiResponse<LoginResponse>>> => {
    return api.post('/api/v1/users/refresh-token', { refreshToken })
  },
  
  // 获取当前用户信息
  getCurrentUser: (): Promise<AxiosResponse<ApiResponse<UserResponse>>> => {
    return api.get('/api/v1/users/me')
  },
  
  // 更新用户信息
  updateUser: (id: number, data: Partial<UserRegistrationRequest>): Promise<AxiosResponse<ApiResponse<UserResponse>>> => {
    return api.put(`/api/v1/users/${id}`, data)
  },
  
  // 修改密码
  updatePassword: (id: number, data: { currentPassword: string; newPassword: string }): Promise<AxiosResponse<ApiResponse<{ message: string }>>> => {
    return api.put(`/api/v1/users/${id}/password`, data)
  },
  
  // 启用/禁用二次认证
  updateTwoFactor: (id: number, enabled: boolean): Promise<AxiosResponse<ApiResponse<{ message: string }>>> => {
    return api.put(`/api/v1/users/${id}/two-factor`, { enabled })
  },
  
  // 检查用户名是否可用
  checkUsername: (username: string): Promise<AxiosResponse<ApiResponse<{ exists: boolean; available: boolean }>>> => {
    return api.get('/api/v1/users/check/username', { params: { username } })
  },
  
  // 检查邮箱是否可用
  checkEmail: (email: string): Promise<AxiosResponse<ApiResponse<{ exists: boolean; available: boolean }>>> => {
    return api.get('/api/v1/users/check/email', { params: { email } })
  },
  
  // 发送邮箱验证
  sendEmailVerification: (email: string): Promise<AxiosResponse<ApiResponse<{ message: string }>>> => {
    return api.post('/api/v1/users/send-verification', { email })
  },
  
  // 验证邮箱
  verifyEmail: (token: string): Promise<AxiosResponse<ApiResponse<{ message: string }>>> => {
    return api.post('/api/v1/users/verify-email', { token })
  }
}

export default api