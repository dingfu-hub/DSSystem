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

// === 订单相关类型定义 ===

/**
 * 订单状态枚举
 */
export enum OrderStatus {
  PENDING = 'PENDING',           // 待确认
  CONFIRMED = 'CONFIRMED',       // 已确认
  PROCESSING = 'PROCESSING',     // 处理中
  SHIPPED = 'SHIPPED',           // 已发货
  DELIVERED = 'DELIVERED',       // 已送达
  COMPLETED = 'COMPLETED',       // 已完成
  CANCELLED = 'CANCELLED',       // 已取消
  REFUNDED = 'REFUNDED'          // 已退款
}

/**
 * 支付状态枚举
 */
export enum PaymentStatus {
  PENDING = 'PENDING',                    // 待支付
  PROCESSING = 'PROCESSING',              // 支付中
  PAID = 'PAID',                         // 已支付
  FAILED = 'FAILED',                     // 支付失败
  REFUNDED = 'REFUNDED',                 // 已退款
  PARTIALLY_REFUNDED = 'PARTIALLY_REFUNDED' // 部分退款
}

/**
 * 发货状态枚举
 */
export enum ShippingStatus {
  PENDING = 'PENDING',             // 待发货
  PROCESSING = 'PROCESSING',       // 备货中
  SHIPPED = 'SHIPPED',             // 已发货
  IN_TRANSIT = 'IN_TRANSIT',       // 运输中
  OUT_FOR_DELIVERY = 'OUT_FOR_DELIVERY', // 派送中
  DELIVERED = 'DELIVERED',         // 已送达
  FAILED = 'FAILED',               // 派送失败
  RETURNED = 'RETURNED'            // 已退回
}

/**
 * 订单类型枚举
 */
export enum OrderType {
  RETAIL = 'RETAIL',       // 零售订单
  WHOLESALE = 'WHOLESALE'  // 批发订单
}

/**
 * 订单项目库存状态
 */
export enum StockStatus {
  IN_STOCK = 'IN_STOCK',         // 有库存
  LOW_STOCK = 'LOW_STOCK',       // 库存不足
  OUT_OF_STOCK = 'OUT_OF_STOCK', // 无库存
  RESERVED = 'RESERVED'          // 已预留
}

/**
 * 订单项目履约状态
 */
export enum FulfillmentStatus {
  PENDING = 'PENDING',           // 待处理
  PROCESSING = 'PROCESSING',     // 处理中
  READY = 'READY',               // 待发货
  SHIPPED = 'SHIPPED',           // 已发货
  DELIVERED = 'DELIVERED',       // 已送达
  CANCELLED = 'CANCELLED'        // 已取消
}

/**
 * 订单项目接口
 */
export interface OrderItem {
  id: number
  orderId: number
  productId: number
  productName: string
  productSku: string
  productImageUrl?: string
  productCategory?: string
  productBrand?: string
  quantity: number
  price: number
  totalPrice: number
  priceType: 'RETAIL' | 'WHOLESALE'
  productSpecs?: string
  stockStatus: StockStatus
  fulfillmentStatus: FulfillmentStatus
  createdAt: string
  updatedAt: string
}

/**
 * 订单接口
 */
export interface Order {
  id: number
  orderNumber: string
  userId: number
  userName?: string
  orderType: OrderType
  status: OrderStatus
  paymentStatus: PaymentStatus
  shippingStatus: ShippingStatus
  items: OrderItem[]
  
  // 金额信息
  subtotalAmount: number
  discountAmount: number
  shippingFee: number
  taxAmount: number
  totalAmount: number
  paidAmount: number
  currency: string
  
  // 优惠券信息
  couponCode?: string
  couponDiscount: number
  
  // 配送信息
  shippingName?: string
  shippingPhone?: string
  shippingEmail?: string
  shippingAddress?: string
  shippingCity?: string
  shippingState?: string
  shippingPostalCode?: string
  shippingCountry?: string
  shippingMethod?: string
  trackingNumber?: string
  
  // 支付信息
  paymentMethod?: string
  paymentTransactionId?: string
  paidAt?: string
  
  // 备注信息
  customerNotes?: string
  adminNotes?: string
  
  // 时间信息
  confirmedAt?: string
  shippedAt?: string
  completedAt?: string
  cancelledAt?: string
  createdAt: string
  updatedAt: string
  
  // 计算属性
  totalQuantity?: number
  itemCount?: number
  canCancel?: boolean
  canRefund?: boolean
  isPaid?: boolean
  isShipped?: boolean
  isCompleted?: boolean
  isCancelled?: boolean
}

/**
 * 创建订单请求
 */
export interface CreateOrderRequest {
  cartId?: number
  cartItemIds?: number[]
  orderType: OrderType
  
  // 配送信息
  shippingName: string
  shippingPhone: string
  shippingEmail?: string
  shippingAddress: string
  shippingCity: string
  shippingState?: string
  shippingPostalCode: string
  shippingCountry: string
  shippingMethod?: string
  
  // 优惠券
  couponCode?: string
  
  // 备注
  customerNotes?: string
}

/**
 * 更新订单配送信息请求
 */
export interface UpdateShippingRequest {
  shippingName: string
  shippingPhone: string
  shippingEmail?: string
  shippingAddress: string
  shippingCity: string
  shippingState?: string
  shippingPostalCode: string
  shippingCountry: string
}

/**
 * 订单支付请求
 */
export interface PayOrderRequest {
  paymentMethod: string
  returnUrl?: string
  cancelUrl?: string
}

/**
 * 订单取消请求
 */
export interface CancelOrderRequest {
  reason: string
  customerNotes?: string
}

/**
 * 订单搜索参数
 */
export interface OrderSearchParams {
  orderNumber?: string
  status?: OrderStatus
  paymentStatus?: PaymentStatus
  shippingStatus?: ShippingStatus
  orderType?: OrderType
  userId?: number
  startDate?: string
  endDate?: string
  minAmount?: number
  maxAmount?: number
  page?: number
  size?: number
  sort?: string
}

/**
 * 订单统计信息
 */
export interface OrderStatistics {
  totalOrders: number
  totalAmount: number
  averageOrderValue: number
  pendingOrders: number
  processingOrders: number
  completedOrders: number
  cancelledOrders: number
  statusDistribution: Record<string, number>
  monthlyTrends: Array<{
    month: string
    orders: number
    amount: number
  }>
}

/**
 * 支付结果
 */
export interface PaymentResult {
  success: boolean
  paymentUrl?: string
  transactionId?: string
  message: string
}

// === 订单API服务 ===

/**
 * 订单API服务对象
 */
export const orderApi = {
  // === 订单基本操作 ===
  
  /**
   * 从购物车创建订单
   */
  createFromCart: (request: CreateOrderRequest): Promise<ApiResponse<Order>> => {
    return api.post('/api/v1/orders/from-cart', request)
  },

  /**
   * 直接购买创建订单
   */
  createDirect: (request: CreateOrderRequest): Promise<ApiResponse<Order>> => {
    return api.post('/api/v1/orders/direct', request)
  },

  /**
   * 获取订单详情
   */
  getById: (orderId: number): Promise<ApiResponse<Order>> => {
    return api.get(`/api/v1/orders/${orderId}`)
  },

  /**
   * 获取当前用户订单列表
   */
  getUserOrders: (params: OrderSearchParams = {}): Promise<ApiResponse<PaginatedResponse<Order>>> => {
    return api.get('/api/v1/orders/user', { params })
  },

  /**
   * 获取所有订单（管理员）
   */
  getAll: (params: OrderSearchParams = {}): Promise<ApiResponse<PaginatedResponse<Order>>> => {
    return api.get('/api/v1/orders', { params })
  },

  /**
   * 搜索订单
   */
  search: (params: OrderSearchParams): Promise<ApiResponse<PaginatedResponse<Order>>> => {
    return api.get('/api/v1/orders/search', { params })
  },

  // === 订单状态管理 ===

  /**
   * 确认订单
   */
  confirm: (orderId: number): Promise<ApiResponse<Order>> => {
    return api.put(`/api/v1/orders/${orderId}/confirm`)
  },

  /**
   * 取消订单
   */
  cancel: (orderId: number, request: CancelOrderRequest): Promise<ApiResponse<Order>> => {
    return api.put(`/api/v1/orders/${orderId}/cancel`, request)
  },

  /**
   * 更新订单状态（管理员）
   */
  updateStatus: (orderId: number, status: OrderStatus): Promise<ApiResponse<Order>> => {
    return api.put(`/api/v1/orders/${orderId}/status`, { status })
  },

  /**
   * 更新支付状态（管理员）
   */
  updatePaymentStatus: (orderId: number, paymentStatus: PaymentStatus): Promise<ApiResponse<Order>> => {
    return api.put(`/api/v1/orders/${orderId}/payment-status`, { paymentStatus })
  },

  /**
   * 更新发货状态（管理员）
   */
  updateShippingStatus: (orderId: number, shippingStatus: ShippingStatus): Promise<ApiResponse<Order>> => {
    return api.put(`/api/v1/orders/${orderId}/shipping-status`, { shippingStatus })
  },

  // === 订单支付 ===

  /**
   * 支付订单
   */
  pay: (orderId: number, request: PayOrderRequest): Promise<ApiResponse<PaymentResult>> => {
    return api.post(`/api/v1/orders/${orderId}/pay`, request)
  },

  /**
   * 检查支付状态
   */
  checkPaymentStatus: (orderId: number): Promise<ApiResponse<{ status: PaymentStatus; transactionId?: string }>> => {
    return api.get(`/api/v1/orders/${orderId}/payment-status`)
  },

  /**
   * 申请退款
   */
  requestRefund: (orderId: number, reason: string, amount?: number): Promise<ApiResponse<Order>> => {
    return api.post(`/api/v1/orders/${orderId}/refund`, { reason, amount })
  },

  // === 订单配送 ===

  /**
   * 更新配送信息
   */
  updateShipping: (orderId: number, request: UpdateShippingRequest): Promise<ApiResponse<Order>> => {
    return api.put(`/api/v1/orders/${orderId}/shipping`, request)
  },

  /**
   * 发货（管理员）
   */
  ship: (orderId: number, shippingMethod: string, trackingNumber?: string): Promise<ApiResponse<Order>> => {
    return api.post(`/api/v1/orders/${orderId}/ship`, { shippingMethod, trackingNumber })
  },

  /**
   * 确认收货
   */
  confirmDelivery: (orderId: number): Promise<ApiResponse<Order>> => {
    return api.put(`/api/v1/orders/${orderId}/confirm-delivery`)
  },

  /**
   * 追踪物流
   */
  trackShipping: (orderId: number): Promise<ApiResponse<any>> => {
    return api.get(`/api/v1/orders/${orderId}/tracking`)
  },

  // === 订单项目操作 ===

  /**
   * 获取订单项目列表
   */
  getOrderItems: (orderId: number): Promise<ApiResponse<OrderItem[]>> => {
    return api.get(`/api/v1/orders/${orderId}/items`)
  },

  /**
   * 更新订单项目数量（待确认状态）
   */
  updateItemQuantity: (orderId: number, itemId: number, quantity: number): Promise<ApiResponse<OrderItem>> => {
    return api.put(`/api/v1/orders/${orderId}/items/${itemId}/quantity`, { quantity })
  },

  /**
   * 删除订单项目（待确认状态）
   */
  removeItem: (orderId: number, itemId: number): Promise<ApiResponse<string>> => {
    return api.delete(`/api/v1/orders/${orderId}/items/${itemId}`)
  },

  // === 订单统计 ===

  /**
   * 获取用户订单统计
   */
  getUserStatistics: (): Promise<ApiResponse<OrderStatistics>> => {
    return api.get('/api/v1/orders/user/statistics')
  },

  /**
   * 获取订单统计（管理员）
   */
  getStatistics: (startDate?: string, endDate?: string): Promise<ApiResponse<OrderStatistics>> => {
    const params: any = {}
    if (startDate) params.startDate = startDate
    if (endDate) params.endDate = endDate
    return api.get('/api/v1/orders/statistics', { params })
  },

  /**
   * 获取订单状态分布
   */
  getStatusDistribution: (): Promise<ApiResponse<Record<string, number>>> => {
    return api.get('/api/v1/orders/status-distribution')
  },

  /**
   * 获取销售趋势
   */
  getSalesTrends: (period: 'daily' | 'weekly' | 'monthly' = 'monthly'): Promise<ApiResponse<any[]>> => {
    return api.get('/api/v1/orders/sales-trends', { params: { period } })
  },

  // === 批量操作（管理员） ===

  /**
   * 批量更新订单状态
   */
  batchUpdateStatus: (orderIds: number[], status: OrderStatus): Promise<ApiResponse<string>> => {
    return api.put('/api/v1/orders/batch/status', { orderIds, status })
  },

  /**
   * 批量发货
   */
  batchShip: (orderIds: number[], shippingMethod: string): Promise<ApiResponse<string>> => {
    return api.post('/api/v1/orders/batch/ship', { orderIds, shippingMethod })
  },

  /**
   * 批量取消订单
   */
  batchCancel: (orderIds: number[], reason: string): Promise<ApiResponse<string>> => {
    return api.put('/api/v1/orders/batch/cancel', { orderIds, reason })
  },

  /**
   * 导出订单数据
   */
  export: (params: OrderSearchParams = {}): Promise<Blob> => {
    return api.get('/api/v1/orders/export', { 
      params,
      responseType: 'blob'
    })
  }
}

// === 订单工具函数 ===

/**
 * 订单工具函数集合
 */
export const orderUtils = {
  /**
   * 获取订单状态显示文本
   */
  getStatusText: (status: OrderStatus): string => {
    const statusMap = {
      [OrderStatus.PENDING]: '待确认',
      [OrderStatus.CONFIRMED]: '已确认',
      [OrderStatus.PROCESSING]: '处理中',
      [OrderStatus.SHIPPED]: '已发货',
      [OrderStatus.DELIVERED]: '已送达',
      [OrderStatus.COMPLETED]: '已完成',
      [OrderStatus.CANCELLED]: '已取消',
      [OrderStatus.REFUNDED]: '已退款'
    }
    return statusMap[status] || status
  },

  /**
   * 获取支付状态显示文本
   */
  getPaymentStatusText: (status: PaymentStatus): string => {
    const statusMap = {
      [PaymentStatus.PENDING]: '待支付',
      [PaymentStatus.PROCESSING]: '支付中',
      [PaymentStatus.PAID]: '已支付',
      [PaymentStatus.FAILED]: '支付失败',
      [PaymentStatus.REFUNDED]: '已退款',
      [PaymentStatus.PARTIALLY_REFUNDED]: '部分退款'
    }
    return statusMap[status] || status
  },

  /**
   * 获取发货状态显示文本
   */
  getShippingStatusText: (status: ShippingStatus): string => {
    const statusMap = {
      [ShippingStatus.PENDING]: '待发货',
      [ShippingStatus.PROCESSING]: '备货中',
      [ShippingStatus.SHIPPED]: '已发货',
      [ShippingStatus.IN_TRANSIT]: '运输中',
      [ShippingStatus.OUT_FOR_DELIVERY]: '派送中',
      [ShippingStatus.DELIVERED]: '已送达',
      [ShippingStatus.FAILED]: '派送失败',
      [ShippingStatus.RETURNED]: '已退回'
    }
    return statusMap[status] || status
  },

  /**
   * 获取订单类型显示文本
   */
  getOrderTypeText: (type: OrderType): string => {
    const typeMap = {
      [OrderType.RETAIL]: '零售订单',
      [OrderType.WHOLESALE]: '批发订单'
    }
    return typeMap[type] || type
  },

  /**
   * 获取订单状态颜色
   */
  getStatusColor: (status: OrderStatus): string => {
    const colorMap = {
      [OrderStatus.PENDING]: 'orange',
      [OrderStatus.CONFIRMED]: 'blue',
      [OrderStatus.PROCESSING]: 'cyan',
      [OrderStatus.SHIPPED]: 'purple',
      [OrderStatus.DELIVERED]: 'geekblue',
      [OrderStatus.COMPLETED]: 'green',
      [OrderStatus.CANCELLED]: 'red',
      [OrderStatus.REFUNDED]: 'magenta'
    }
    return colorMap[status] || 'default'
  },

  /**
   * 获取支付状态颜色
   */
  getPaymentStatusColor: (status: PaymentStatus): string => {
    const colorMap = {
      [PaymentStatus.PENDING]: 'orange',
      [PaymentStatus.PROCESSING]: 'blue',
      [PaymentStatus.PAID]: 'green',
      [PaymentStatus.FAILED]: 'red',
      [PaymentStatus.REFUNDED]: 'magenta',
      [PaymentStatus.PARTIALLY_REFUNDED]: 'purple'
    }
    return colorMap[status] || 'default'
  },

  /**
   * 检查订单是否可以取消
   */
  canCancel: (order: Order): boolean => {
    return order.status === OrderStatus.PENDING || order.status === OrderStatus.CONFIRMED
  },

  /**
   * 检查订单是否可以支付
   */
  canPay: (order: Order): boolean => {
    return order.paymentStatus === PaymentStatus.PENDING && 
           (order.status === OrderStatus.PENDING || order.status === OrderStatus.CONFIRMED)
  },

  /**
   * 检查订单是否可以申请退款
   */
  canRefund: (order: Order): boolean => {
    return order.paymentStatus === PaymentStatus.PAID &&
           (order.status === OrderStatus.CONFIRMED || 
            order.status === OrderStatus.PROCESSING ||
            order.status === OrderStatus.SHIPPED ||
            order.status === OrderStatus.COMPLETED)
  },

  /**
   * 检查订单是否可以确认收货
   */
  canConfirmDelivery: (order: Order): boolean => {
    return order.status === OrderStatus.SHIPPED || order.status === OrderStatus.DELIVERED
  },

  /**
   * 格式化订单金额
   */
  formatAmount: (amount: number, currency: string = 'USD'): string => {
    const formatter = new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currency
    })
    return formatter.format(amount)
  },

  /**
   * 计算订单总商品数量
   */
  getTotalQuantity: (order: Order): number => {
    return order.items?.reduce((total, item) => total + item.quantity, 0) || 0
  },

  /**
   * 计算订单商品种类数
   */
  getItemCount: (order: Order): number => {
    return order.items?.length || 0
  },

  /**
   * 生成订单号的显示格式
   */
  formatOrderNumber: (orderNumber: string): string => {
    // 在订单号中间添加连字符，提高可读性
    if (orderNumber.length >= 8) {
      return orderNumber.replace(/(.{3})(.{4})(.*)/, '$1-$2-$3')
    }
    return orderNumber
  }
}

export default orderApi