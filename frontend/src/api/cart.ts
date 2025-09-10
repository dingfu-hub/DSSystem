import api from './index'
import type { ApiResponse, PageResponse } from '@/types/api'

// === 购物车相关类型定义 ===

export interface CartItem {
  id: number
  cartId: number
  productId: number
  productName: string
  productSku: string
  productImageUrl?: string
  productCategory?: string
  productBrand?: string
  quantity: number
  price: number
  priceType: 'RETAIL' | 'WHOLESALE'
  totalPrice: number
  productSpecs?: string
  isSelected: boolean
  inStock: boolean
  availableStock: number
  priceOutdated: boolean
  currentPrice?: number
  createdAt: string
  updatedAt: string
}

export interface Cart {
  id: number
  userId?: number
  sessionId?: string
  cartType: 'RETAIL' | 'WHOLESALE'
  status: 'ACTIVE' | 'EXPIRED' | 'CONVERTED' | 'ABANDONED'
  items: CartItem[]
  totalQuantity: number
  totalAmount: number
  originalAmount: number
  discountAmount: number
  couponCode?: string
  selectedQuantity?: number
  selectedAmount?: number
  expiresAt?: string
  createdAt: string
  updatedAt: string
}

export interface CartValidationIssue {
  cartItemId: number
  productName: string
  issueType: 'OUT_OF_STOCK' | 'INSUFFICIENT_STOCK' | 'PRICE_CHANGED' | 'PRODUCT_UNAVAILABLE' | 'PRODUCT_DISCONTINUED'
  message: string
}

export interface CartValidationResult {
  valid: boolean
  issues: CartValidationIssue[]
}

export interface CartStatistics {
  totalItems: number
  totalQuantity: number
  totalAmount: number
  originalAmount: number
  discountAmount: number
  selectedItems: number
  selectedQuantity: number
  selectedAmount: number
}

// === 请求参数类型 ===

export interface AddToCartRequest {
  productId: number
  quantity: number
  priceType?: 'RETAIL' | 'WHOLESALE'
}

export interface UpdateQuantityRequest {
  quantity: number
}

export interface SelectItemRequest {
  selected: boolean
}

export interface BatchOperationRequest {
  itemIds: number[]
}

export interface BatchSelectRequest {
  itemIds: number[]
  selected: boolean
}

export interface ApplyCouponRequest {
  couponCode: string
}

// === 购物车API服务 ===

export const cartApi = {
  // === 购物车基本操作 ===

  /**
   * 获取用户购物车
   */
  getUserCart: (cartType: string = 'RETAIL'): Promise<ApiResponse<Cart>> => {
    return api.get('/cart/user', { 
      params: { cartType } 
    })
  },

  /**
   * 获取游客购物车
   */
  getGuestCart: (cartType: string = 'RETAIL'): Promise<ApiResponse<Cart>> => {
    return api.get('/cart/guest', { 
      params: { cartType } 
    })
  },

  /**
   * 根据ID获取购物车
   */
  getCartById: (cartId: number): Promise<ApiResponse<Cart>> => {
    return api.get(`/cart/${cartId}`)
  },

  /**
   * 清空购物车
   */
  clearCart: (cartId: number): Promise<ApiResponse<string>> => {
    return api.delete(`/cart/${cartId}/clear`)
  },

  // === 购物车项目操作 ===

  /**
   * 添加商品到购物车
   */
  addItemToCart: (request: AddToCartRequest): Promise<ApiResponse<CartItem>> => {
    return api.post('/cart/items', request)
  },

  /**
   * 添加商品到游客购物车
   */
  addItemToGuestCart: (request: AddToCartRequest): Promise<ApiResponse<CartItem>> => {
    return api.post('/cart/guest/items', request)
  },

  /**
   * 更新购物车项目数量
   */
  updateCartItemQuantity: (itemId: number, request: UpdateQuantityRequest): Promise<ApiResponse<CartItem>> => {
    return api.put(`/cart/items/${itemId}/quantity`, request)
  },

  /**
   * 删除购物车项目
   */
  removeCartItem: (itemId: number): Promise<ApiResponse<string>> => {
    return api.delete(`/cart/items/${itemId}`)
  },

  /**
   * 批量删除购物车项目
   */
  removeCartItems: (request: BatchOperationRequest): Promise<ApiResponse<string>> => {
    return api.delete('/cart/items/batch', { data: request })
  },

  /**
   * 选中/取消选中购物车项目
   */
  selectCartItem: (itemId: number, request: SelectItemRequest): Promise<ApiResponse<string>> => {
    return api.put(`/cart/items/${itemId}/select`, request)
  },

  /**
   * 批量选中/取消选中购物车项目
   */
  selectCartItems: (request: BatchSelectRequest): Promise<ApiResponse<string>> => {
    return api.put('/cart/items/batch/select', request)
  },

  /**
   * 全选购物车项目
   */
  selectAllCartItems: (cartId: number): Promise<ApiResponse<string>> => {
    return api.put(`/cart/${cartId}/select-all`)
  },

  /**
   * 取消全选购物车项目
   */
  unselectAllCartItems: (cartId: number): Promise<ApiResponse<string>> => {
    return api.put(`/cart/${cartId}/unselect-all`)
  },

  // === 购物车合并和同步 ===

  /**
   * 合并游客购物车到用户购物车
   */
  mergeGuestCart: (): Promise<ApiResponse<Cart>> => {
    return api.post('/cart/merge')
  },

  /**
   * 同步购物车商品信息
   */
  syncCartItems: (cartId: number): Promise<ApiResponse<string>> => {
    return api.post(`/cart/${cartId}/sync`)
  },

  // === 购物车验证 ===

  /**
   * 验证购物车
   */
  validateCart: (cartId: number): Promise<ApiResponse<CartValidationResult>> => {
    return api.get(`/cart/${cartId}/validate`)
  },

  /**
   * 验证选中的购物车项目
   */
  validateSelectedItems: (cartId: number): Promise<ApiResponse<CartValidationResult>> => {
    return api.get(`/cart/${cartId}/validate-selected`)
  },

  // === 优惠券操作 ===

  /**
   * 应用优惠券
   */
  applyCoupon: (cartId: number, request: ApplyCouponRequest): Promise<ApiResponse<Cart>> => {
    return api.post(`/cart/${cartId}/coupon`, request)
  },

  /**
   * 移除优惠券
   */
  removeCoupon: (cartId: number): Promise<ApiResponse<Cart>> => {
    return api.delete(`/cart/${cartId}/coupon`)
  },

  // === 购物车统计 ===

  /**
   * 获取购物车统计信息
   */
  getCartStatistics: (cartId: number): Promise<ApiResponse<CartStatistics>> => {
    return api.get(`/cart/${cartId}/statistics`)
  },

  /**
   * 获取用户购物车数量
   */
  getUserCartItemCount: (): Promise<ApiResponse<number>> => {
    return api.get('/cart/user/count')
  },

  /**
   * 获取游客购物车数量
   */
  getGuestCartItemCount: (): Promise<ApiResponse<number>> => {
    return api.get('/cart/guest/count')
  },

  // === 管理员功能 ===

  /**
   * 获取所有购物车
   */
  getAllCarts: (page: number = 0, size: number = 20): Promise<ApiResponse<PageResponse<Cart>>> => {
    return api.get('/cart/admin/all', {
      params: { page, size }
    })
  },

  /**
   * 获取放弃的购物车
   */
  getAbandonedCarts: (days: number = 7, page: number = 0, size: number = 20): Promise<ApiResponse<PageResponse<Cart>>> => {
    return api.get('/cart/admin/abandoned', {
      params: { days, page, size }
    })
  },

  /**
   * 获取高价值购物车
   */
  getHighValueCarts: (minAmount: number, page: number = 0, size: number = 20): Promise<ApiResponse<PageResponse<Cart>>> => {
    return api.get('/cart/admin/high-value', {
      params: { minAmount, page, size }
    })
  },

  /**
   * 清理过期购物车
   */
  cleanupExpiredCarts: (): Promise<ApiResponse<number>> => {
    return api.post('/cart/admin/cleanup/expired')
  },

  /**
   * 清理空购物车
   */
  cleanupEmptyCarts: (): Promise<ApiResponse<number>> => {
    return api.post('/cart/admin/cleanup/empty')
  }
}

// === 购物车工具函数 ===

export const cartUtils = {
  /**
   * 计算购物车选中商品总价
   */
  calculateSelectedAmount: (items: CartItem[]): number => {
    return items
      .filter(item => item.isSelected)
      .reduce((total, item) => total + item.totalPrice, 0)
  },

  /**
   * 计算购物车选中商品总数量
   */
  calculateSelectedQuantity: (items: CartItem[]): number => {
    return items
      .filter(item => item.isSelected)
      .reduce((total, item) => total + item.quantity, 0)
  },

  /**
   * 检查购物车是否为空
   */
  isEmpty: (cart: Cart): boolean => {
    return !cart.items || cart.items.length === 0 || cart.totalQuantity === 0
  },

  /**
   * 检查是否有选中的商品
   */
  hasSelectedItems: (items: CartItem[]): boolean => {
    return items.some(item => item.isSelected)
  },

  /**
   * 获取库存不足的商品
   */
  getOutOfStockItems: (items: CartItem[]): CartItem[] => {
    return items.filter(item => !item.inStock || item.quantity > item.availableStock)
  },

  /**
   * 获取价格过期的商品
   */
  getOutdatedPriceItems: (items: CartItem[]): CartItem[] => {
    return items.filter(item => item.priceOutdated)
  },

  /**
   * 检查购物车是否需要刷新
   */
  needsRefresh: (items: CartItem[]): boolean => {
    return items.some(item => 
      item.priceOutdated || 
      !item.inStock || 
      item.quantity > item.availableStock
    )
  },

  /**
   * 格式化价格显示
   */
  formatPrice: (price: number, currency: string = '¥'): string => {
    return `${currency}${price.toFixed(2)}`
  },

  /**
   * 获取商品价格类型显示文本
   */
  getPriceTypeText: (priceType: string): string => {
    const typeMap: Record<string, string> = {
      'RETAIL': '零售价',
      'WHOLESALE': '批发价'
    }
    return typeMap[priceType] || priceType
  }
}

export default cartApi