// 认证相关类型定义

export interface User {
  id: number
  username: string
  email: string
  firstName: string
  lastName: string
  phone?: string
  avatar?: string
  userType: 'TOC' | 'TOB'
  companyName?: string
  position?: string
  createdAt: string
  updatedAt: string
}

export interface LoginCredentials {
  identifier: string // 可以是邮箱或用户名
  password: string
  rememberMe?: boolean
}

export interface RegisterData {
  username: string
  email: string
  password: string
  confirmPassword: string
  firstName: string
  lastName: string
  phone?: string
  userType: 'TOC' | 'TOB'
  companyName?: string
  position?: string
}

export interface AuthResponse {
  user: User
  token: string
  refreshToken?: string
  expiresIn?: number
}

export interface PasswordResetRequest {
  email: string
}

export interface PasswordResetData {
  token: string
  newPassword: string
}