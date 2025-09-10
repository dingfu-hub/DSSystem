import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { 
  Order, 
  OrderItem, 
  OrderStatus, 
  PaymentStatus, 
  ShippingStatus,
  PaginatedResponse
} from '../api/order'
import { orderApi } from '../api/order'
import { useToast } from '../composables/useToast'
import { useAuthStore } from './authStore'

export const useOrderStore = defineStore('order', () => {
  // 状态
  const orders = ref<Order[]>([])
  const currentOrder = ref<Order | null>(null)
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  
  // 分页状态
  const currentPage = ref(0)
  const pageSize = ref(10)
  const totalElements = ref(0)
  const totalPages = ref(0)
  
  // 筛选状态
  const filterStatus = ref<OrderStatus | ''>('')
  const filterPaymentStatus = ref<PaymentStatus | ''>('')
  const filterShippingStatus = ref<ShippingStatus | ''>('')

  // 获取通知组件和认证store
  const { showSuccess, showError } = useToast()
  const authStore = useAuthStore()

  // 计算属性
  const pendingOrders = computed(() => 
    orders.value.filter(order => order.status === 'PENDING')
  )
  
  const processingOrders = computed(() => 
    orders.value.filter(order => order.status === 'PROCESSING')
  )
  
  const shippedOrders = computed(() => 
    orders.value.filter(order => order.status === 'SHIPPED')
  )
  
  const deliveredOrders = computed(() => 
    orders.value.filter(order => order.status === 'DELIVERED')
  )
  
  const completedOrders = computed(() => 
    orders.value.filter(order => order.status === 'COMPLETED')
  )
  
  const cancelledOrders = computed(() => 
    orders.value.filter(order => order.status === 'CANCELLED')
  )
  
  const refundedOrders = computed(() => 
    orders.value.filter(order => order.status === 'REFUNDED')
  )
  
  const unpaidOrders = computed(() => 
    orders.value.filter(order => order.paymentStatus === 'PENDING')
  )
  
  const paidOrders = computed(() => 
    orders.value.filter(order => order.paymentStatus === 'PAID')
  )

  // Actions
  /**
   * 获取订单列表
   */
  const fetchOrders = async (
    page: number = 0, 
    size: number = 10, 
    status?: OrderStatus,
    paymentStatus?: PaymentStatus,
    shippingStatus?: ShippingStatus
  ) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.getOrders({
        page,
        size,
        status,
        paymentStatus,
        shippingStatus
      })
      
      if (response.data.success) {
        const paginatedData = response.data.data as PaginatedResponse<Order>
        orders.value = paginatedData.content
        currentPage.value = paginatedData.page
        pageSize.value = paginatedData.size
        totalElements.value = paginatedData.totalElements
        totalPages.value = paginatedData.totalPages
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '获取订单列表失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取订单详情
   */
  const fetchOrder = async (orderId: number) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.getOrder(orderId)
      
      if (response.data.success) {
        currentOrder.value = response.data.data
        // 如果订单列表中已存在该订单，则更新它
        const index = orders.value.findIndex(o => o.id === orderId)
        if (index !== -1) {
          orders.value[index] = response.data.data
        }
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '获取订单详情失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 创建订单
   */
  const createOrder = async (request: any) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return null
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.createOrder(request)
      
      if (response.data.success) {
        const newOrder = response.data.data
        orders.value.unshift(newOrder)
        currentOrder.value = newOrder
        showSuccess('订单创建成功')
        return newOrder
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '订单创建失败'
      error.value = errorMessage
      showError(errorMessage)
      return null
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 取消订单
   */
  const cancelOrder = async (orderId: number, reason?: string) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return false
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.cancelOrder(orderId, reason)
      
      if (response.data.success) {
        // 更新订单状态
        const index = orders.value.findIndex(o => o.id === orderId)
        if (index !== -1) {
          orders.value[index].status = 'CANCELLED'
          orders.value[index].cancelledAt = new Date().toISOString()
        }
        
        if (currentOrder.value?.id === orderId) {
          currentOrder.value.status = 'CANCELLED'
          currentOrder.value.cancelledAt = new Date().toISOString()
        }
        
        showSuccess('订单取消成功')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '订单取消失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 确认订单
   */
  const confirmOrder = async (orderId: number) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return false
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.confirmOrder(orderId)
      
      if (response.data.success) {
        // 更新订单状态
        const index = orders.value.findIndex(o => o.id === orderId)
        if (index !== -1) {
          orders.value[index].status = 'CONFIRMED'
          orders.value[index].confirmedAt = new Date().toISOString()
        }
        
        if (currentOrder.value?.id === orderId) {
          currentOrder.value.status = 'CONFIRMED'
          currentOrder.value.confirmedAt = new Date().toISOString()
        }
        
        showSuccess('订单确认成功')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '订单确认失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 标记为已发货
   */
  const markAsShipped = async (orderId: number, trackingNumber?: string) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return false
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.markAsShipped(orderId, trackingNumber)
      
      if (response.data.success) {
        // 更新订单状态
        const index = orders.value.findIndex(o => o.id === orderId)
        if (index !== -1) {
          orders.value[index].status = 'SHIPPED'
          orders.value[index].shippingStatus = 'SHIPPED'
          orders.value[index].shippedAt = new Date().toISOString()
          if (trackingNumber) {
            orders.value[index].trackingNumber = trackingNumber
          }
        }
        
        if (currentOrder.value?.id === orderId) {
          currentOrder.value.status = 'SHIPPED'
          currentOrder.value.shippingStatus = 'SHIPPED'
          currentOrder.value.shippedAt = new Date().toISOString()
          if (trackingNumber) {
            currentOrder.value.trackingNumber = trackingNumber
          }
        }
        
        showSuccess('订单发货成功')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '订单发货失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 标记为已完成
   */
  const markAsCompleted = async (orderId: number) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return false
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.markAsCompleted(orderId)
      
      if (response.data.success) {
        // 更新订单状态
        const index = orders.value.findIndex(o => o.id === orderId)
        if (index !== -1) {
          orders.value[index].status = 'COMPLETED'
          orders.value[index].completedAt = new Date().toISOString()
        }
        
        if (currentOrder.value?.id === orderId) {
          currentOrder.value.status = 'COMPLETED'
          currentOrder.value.completedAt = new Date().toISOString()
        }
        
        showSuccess('订单完成标记成功')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '订单完成标记失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 申请退款
   */
  const requestRefund = async (orderId: number, amount?: number, reason?: string) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return false
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.requestRefund(orderId, amount, reason)
      
      if (response.data.success) {
        showSuccess('退款申请已提交')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '退款申请失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取订单统计信息
   */
  const getOrderStatistics = async () => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return null
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.getOrderStatistics()
      
      if (response.data.success) {
        return response.data.data
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '获取订单统计信息失败'
      error.value = errorMessage
      showError(errorMessage)
      return null
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 搜索订单
   */
  const searchOrders = async (keyword: string, page: number = 0, size: number = 10) => {
    if (!authStore.isAuthenticated) {
      error.value = '用户未登录'
      return
    }

    isLoading.value = true
    error.value = null

    try {
      const response = await orderApi.searchOrders(keyword, {
        page,
        size
      })
      
      if (response.data.success) {
        const paginatedData = response.data.data as PaginatedResponse<Order>
        orders.value = paginatedData.content
        currentPage.value = paginatedData.page
        pageSize.value = paginatedData.size
        totalElements.value = paginatedData.totalElements
        totalPages.value = paginatedData.totalPages
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '搜索订单失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 设置筛选条件
   */
  const setFilter = (
    status?: OrderStatus,
    paymentStatus?: PaymentStatus,
    shippingStatus?: ShippingStatus
  ) => {
    if (status !== undefined) filterStatus.value = status
    if (paymentStatus !== undefined) filterPaymentStatus.value = paymentStatus
    if (shippingStatus !== undefined) filterShippingStatus.value = shippingStatus
  }

  /**
   * 清除筛选条件
   */
  const clearFilter = () => {
    filterStatus.value = ''
    filterPaymentStatus.value = ''
    filterShippingStatus.value = ''
  }

  /**
   * 重置状态
   */
  const reset = () => {
    orders.value = []
    currentOrder.value = null
    isLoading.value = false
    error.value = null
    currentPage.value = 0
    pageSize.value = 10
    totalElements.value = 0
    totalPages.value = 0
    filterStatus.value = ''
    filterPaymentStatus.value = ''
    filterShippingStatus.value = ''
  }

  return {
    // 状态
    orders,
    currentOrder,
    isLoading,
    error,
    currentPage,
    pageSize,
    totalElements,
    totalPages,
    filterStatus,
    filterPaymentStatus,
    filterShippingStatus,
    
    // 计算属性
    pendingOrders,
    processingOrders,
    shippedOrders,
    deliveredOrders,
    completedOrders,
    cancelledOrders,
    refundedOrders,
    unpaidOrders,
    paidOrders,
    
    // Actions
    fetchOrders,
    fetchOrder,
    createOrder,
    cancelOrder,
    confirmOrder,
    markAsShipped,
    markAsCompleted,
    requestRefund,
    getOrderStatistics,
    searchOrders,
    setFilter,
    clearFilter,
    reset
  }
})