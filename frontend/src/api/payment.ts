import api from './index'
import type { ApiResponse } from './index'

// 分页响应类型
export interface PaginatedResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
  hasNext: boolean
  hasPrevious: boolean
  numberOfElements: number
  empty: boolean
}

// === 支付相关类型定义 ===

/**
 * 支付状态枚举
 */
export enum PaymentStatus {
  PENDING = 'PENDING',           // 待支付
  PROCESSING = 'PROCESSING',     // 支付中
  SUCCEEDED = 'SUCCEEDED',       // 支付成功
  FAILED = 'FAILED',             // 支付失败
  CANCELLED = 'CANCELLED',       // 已取消
  EXPIRED = 'EXPIRED',           // 已过期
  REFUNDED = 'REFUNDED'          // 已退款
}

/**
 * 支付方式枚举
 */
export enum PaymentMethod {
  STRIPE_CARD = 'STRIPE_CARD',
  ALIPAY = 'ALIPAY',
  ALIPAY_WAP = 'ALIPAY_WAP',
  WECHAT_PAY = 'WECHAT_PAY',
  PAYPAL = 'PAYPAL',
  APPLE_PAY = 'APPLE_PAY',
  GOOGLE_PAY = 'GOOGLE_PAY'
}

/**
 * 支付记录接口
 */
export interface Payment {
  id: number
  orderId: number
  userId: number
  transactionId: string
  externalTransactionId?: string
  paymentMethod: PaymentMethod
  amount: number
  currency: string
  feeAmount: number
  description?: string
  status: PaymentStatus
  clientIp?: string
  userAgent?: string
  notes?: string
  expiresAt?: string
  paidAt?: string
  cancelledAt?: string
  refundedAmount: number
  externalRefundId?: string
  createdAt: string
  updatedAt: string
}

/**
 * 支付方法配置接口
 */
export interface PaymentMethodConfig {
  id: number
  paymentMethod: PaymentMethod
  provider: string
  displayName: string
  description?: string
  iconUrl?: string
  isEnabled: boolean
  isTestMode: boolean
  sortOrder: number
  minAmount?: number
  maxAmount?: number
  supportedCurrencies?: string
  supportedCountries?: string
  feeType: 'PERCENTAGE' | 'FIXED' | 'MIXED'
  feeValue: number
  minFee?: number
  maxFee?: number
  createdAt: string
  updatedAt: string
}

/**
 * 创建支付请求
 */
export interface CreatePaymentRequest {
  paymentMethod: PaymentMethod
}

/**
 * 支付初始化响应
 */
export interface PaymentInitResponse {
  paymentId: number
  transactionId: string
  gatewayTransactionId: string
  paymentUrl?: string
  qrCode?: string
  status: PaymentStatus
  amount: number
  currency: string
  rawResponse?: Record<string, any>
}

/**
 * 确认支付请求
 */
export interface ConfirmPaymentRequest {
  externalTransactionId: string
  gatewayResponse?: string
}

/**
 * 创建退款请求
 */
export interface CreateRefundRequest {
  refundAmount: number
  reason: string
}

/**
 * 支付状态响应
 */
export interface PaymentStatusResponse {
  paymentId: number
  transactionId: string
  status: PaymentStatus
  amount: number
  currency: string
  gatewayStatus?: PaymentStatus
  message?: string
}

/**
 * 支付搜索参数
 */
export interface PaymentSearchParams {
  orderId?: number
  status?: PaymentStatus
  paymentMethod?: PaymentMethod
  startDate?: string
  endDate?: string
  minAmount?: number
  maxAmount?: number
  page?: number
  size?: number
  sort?: string
}

// === 支付API服务 ===

/**
 * 支付API服务对象
 */
export const paymentApi = {
  // === 支付基本操作 ===
  
  /**
   * 为订单创建支付
   */
  createPaymentForOrder: (orderId: number, request: CreatePaymentRequest): Promise<ApiResponse<Payment>> => {
    return api.post(`/api/v1/payments/orders/${orderId}`, request)
  },

  /**
   * 初始化支付
   */
  initializePayment: (paymentId: number, params?: Record<string, string>): Promise<ApiResponse<PaymentInitResponse>> => {
    return api.post(`/api/v1/payments/${paymentId}/initialize`, null, { params })
  },

  /**
   * 确认支付成功
   */
  confirmPayment: (paymentId: number, request: ConfirmPaymentRequest): Promise<ApiResponse<Payment>> => {
    return api.post(`/api/v1/payments/${paymentId}/confirm`, request)
  },

  /**
   * 取消支付
   */
  cancelPayment: (paymentId: number, reason: string): Promise<ApiResponse<Payment>> => {
    return api.post(`/api/v1/payments/${paymentId}/cancel`, null, { 
      params: { reason } 
    })
  },

  /**
   * 创建退款
   */
  createRefund: (paymentId: number, request: CreateRefundRequest): Promise<ApiResponse<Payment>> => {
    return api.post(`/api/v1/payments/${paymentId}/refunds`, request)
  },

  // === 查询操作 ===

  /**
   * 获取支付详情
   */
  getPaymentById: (paymentId: number): Promise<ApiResponse<Payment>> => {
    return api.get(`/api/v1/payments/${paymentId}`)
  },

  /**
   * 根据交易ID获取支付
   */
  getPaymentByTransactionId: (transactionId: string): Promise<ApiResponse<Payment>> => {
    return api.get(`/api/v1/payments/transaction/${transactionId}`)
  },

  /**
   * 获取订单支付记录
   */
  getPaymentsByOrderId: (orderId: number): Promise<ApiResponse<Payment[]>> => {
    return api.get(`/api/v1/payments/orders/${orderId}`)
  },

  /**
   * 获取用户支付记录
   */
  getUserPayments: (params: PaymentSearchParams = {}): Promise<ApiResponse<PaginatedResponse<Payment>>> => {
    return api.get('/api/v1/payments/user', { params })
  },

  /**
   * 查询支付状态
   */
  getPaymentStatus: (paymentId: number): Promise<ApiResponse<PaymentStatusResponse>> => {
    return api.get(`/api/v1/payments/${paymentId}/status`)
  },

  // === 支付方法管理 ===

  /**
   * 获取可用支付方式
   */
  getAvailablePaymentMethods: (params?: {
    amount?: number
    currency?: string
    country?: string
  }): Promise<ApiResponse<PaymentMethodConfig[]>> => {
    return api.get('/api/v1/payments/methods', { params })
  },

  /**
   * 获取推荐支付方式
   */
  getRecommendedPaymentMethods: (limit: number = 5): Promise<ApiResponse<PaymentMethodConfig[]>> => {
    return api.get('/api/v1/payments/methods/recommended', { 
      params: { limit } 
    })
  }
}

// === 支付工具函数 ===

/**
 * 支付工具函数
 */
export const paymentUtils = {
  /**
   * 获取支付方式显示名称
   */
  getPaymentMethodName: (method: PaymentMethod): string => {
    const names: Record<PaymentMethod, string> = {
      [PaymentMethod.STRIPE_CARD]: 'Stripe 银行卡',
      [PaymentMethod.ALIPAY]: '支付宝',
      [PaymentMethod.ALIPAY_WAP]: '支付宝手机版',
      [PaymentMethod.WECHAT_PAY]: '微信支付',
      [PaymentMethod.PAYPAL]: 'PayPal',
      [PaymentMethod.APPLE_PAY]: 'Apple Pay',
      [PaymentMethod.GOOGLE_PAY]: 'Google Pay'
    }
    return names[method] || method
  },

  /**
   * 获取支付方式图标
   */
  getPaymentMethodIcon: (method: PaymentMethod): string => {
    const icons: Record<PaymentMethod, string> = {
      [PaymentMethod.STRIPE_CARD]: '/icons/stripe.svg',
      [PaymentMethod.ALIPAY]: '/icons/alipay.svg',
      [PaymentMethod.ALIPAY_WAP]: '/icons/alipay.svg',
      [PaymentMethod.WECHAT_PAY]: '/icons/wechat.svg',
      [PaymentMethod.PAYPAL]: '/icons/paypal.svg',
      [PaymentMethod.APPLE_PAY]: '/icons/applepay.svg',
      [PaymentMethod.GOOGLE_PAY]: '/icons/googlepay.svg'
    }
    return icons[method] || '/icons/payment-default.svg'
  },

  /**
   * 获取支付状态显示文本
   */
  getStatusText: (status: PaymentStatus): string => {
    const texts: Record<PaymentStatus, string> = {
      [PaymentStatus.PENDING]: '待支付',
      [PaymentStatus.PROCESSING]: '支付中',
      [PaymentStatus.SUCCEEDED]: '支付成功',
      [PaymentStatus.FAILED]: '支付失败',
      [PaymentStatus.CANCELLED]: '已取消',
      [PaymentStatus.EXPIRED]: '已过期',
      [PaymentStatus.REFUNDED]: '已退款'
    }
    return texts[status] || status
  },

  /**
   * 获取支付状态样式类名
   */
  getStatusClass: (status: PaymentStatus): string => {
    const classes: Record<PaymentStatus, string> = {
      [PaymentStatus.PENDING]: 'bg-yellow-100 text-yellow-800',
      [PaymentStatus.PROCESSING]: 'bg-blue-100 text-blue-800',
      [PaymentStatus.SUCCEEDED]: 'bg-green-100 text-green-800',
      [PaymentStatus.FAILED]: 'bg-red-100 text-red-800',
      [PaymentStatus.CANCELLED]: 'bg-gray-100 text-gray-800',
      [PaymentStatus.EXPIRED]: 'bg-orange-100 text-orange-800',
      [PaymentStatus.REFUNDED]: 'bg-purple-100 text-purple-800'
    }
    return classes[status] || 'bg-gray-100 text-gray-800'
  }
}

export default paymentApi