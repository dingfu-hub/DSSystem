<template>
  <div class="order-list-page">
    <div class="container mx-auto px-4 py-8">
      <!-- 页面标题 -->
      <div class="mb-8">
        <h1 class="text-3xl font-bold text-gray-900 mb-2">我的订单</h1>
        <p class="text-gray-600">查看和管理您的所有订单</p>
      </div>

      <!-- 订单筛选 -->
      <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6 mb-6">
        <div class="flex flex-wrap items-center gap-4">
          <!-- 订单状态筛选 -->
          <div class="flex items-center space-x-2">
            <button
              v-for="tab in statusTabs"
              :key="tab.value"
              @click="selectedStatus = tab.value"
              class="px-4 py-2 text-sm font-medium rounded-md transition-colors duration-200"
              :class="selectedStatus === tab.value 
                ? 'bg-indigo-600 text-white' 
                : 'bg-gray-100 text-gray-700 hover:bg-gray-200'"
            >
              {{ tab.label }}
              <span v-if="tab.count > 0" class="ml-1">
                ({{ tab.count }})
              </span>
            </button>
          </div>

          <!-- 搜索框 -->
          <div class="flex-1 max-w-md">
            <div class="relative">
              <input
                type="text"
                v-model="searchKeyword"
                @keyup.enter="handleSearch"
                placeholder="输入订单号或商品名称搜索"
                class="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
              >
              <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                <svg class="h-5 w-5 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                </svg>
              </div>
            </div>
          </div>

          <!-- 时间筛选 -->
          <div class="flex items-center space-x-2">
            <select
              v-model="selectedTimeRange"
              @change="handleTimeRangeChange"
              class="px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
            >
              <option value="">全部时间</option>
              <option value="7">最近7天</option>
              <option value="30">最近30天</option>
              <option value="90">最近3个月</option>
              <option value="365">最近一年</option>
            </select>
          </div>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-16">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600"></div>
      </div>

      <!-- 空状态 -->
      <div v-else-if="orders.length === 0" class="text-center py-16">
        <svg class="mx-auto h-24 w-24 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
        </svg>
        <h3 class="text-lg font-medium text-gray-900 mb-2">暂无订单</h3>
        <p class="text-gray-500 mb-6">您还没有任何订单记录</p>
        <router-link
          to="/products"
          class="inline-flex items-center px-6 py-3 border border-transparent text-base font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700"
        >
          去购物
        </router-link>
      </div>

      <!-- 订单列表 -->
      <div v-else class="space-y-6">
        <div
          v-for="order in orders"
          :key="order.id"
          class="bg-white rounded-lg shadow-sm border border-gray-200 overflow-hidden"
        >
          <!-- 订单头部 -->
          <div class="px-6 py-4 border-b border-gray-200 bg-gray-50">
            <div class="flex items-center justify-between">
              <div class="flex items-center space-x-4">
                <div>
                  <p class="text-sm font-medium text-gray-900">
                    订单号: {{ formatOrderNumber(order.orderNumber) }}
                  </p>
                  <p class="text-xs text-gray-500">
                    下单时间: {{ formatDateTime(order.createdAt) }}
                  </p>
                </div>
                <div class="flex items-center space-x-2">
                  <span
                    class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
                    :class="getStatusBadgeClass(order.status)"
                  >
                    {{ getStatusText(order.status) }}
                  </span>
                  <span
                    v-if="order.orderType === 'WHOLESALE'"
                    class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-orange-100 text-orange-800"
                  >
                    批发订单
                  </span>
                </div>
              </div>
              <div class="text-right">
                <p class="text-lg font-bold text-gray-900">¥{{ order.totalAmount.toFixed(2) }}</p>
                <p class="text-xs text-gray-500">共{{ order.totalQuantity }}件商品</p>
              </div>
            </div>
          </div>

          <!-- 订单商品 -->
          <div class="px-6 py-4">
            <div class="space-y-4">
              <div
                v-for="item in order.items.slice(0, 3)"
                :key="item.id"
                class="flex items-center space-x-4"
              >
                <img
                  :src="item.productImageUrl || '/placeholder-product.png'"
                  :alt="item.productName"
                  class="w-16 h-16 rounded-md object-cover"
                >
                <div class="flex-1 min-w-0">
                  <h4 class="text-sm font-medium text-gray-900 truncate">
                    {{ item.productName }}
                  </h4>
                  <p class="text-xs text-gray-500">
                    {{ item.productSpecs }} | 数量: {{ item.quantity }}
                  </p>
                  <p class="text-sm font-medium text-gray-900">
                    ¥{{ item.totalPrice.toFixed(2) }}
                  </p>
                </div>
              </div>

              <!-- 更多商品提示 -->
              <div v-if="order.items.length > 3" class="text-center">
                <button
                  @click="toggleOrderItems(order.id)"
                  class="text-sm text-indigo-600 hover:text-indigo-500"
                >
                  {{ expandedOrders.includes(order.id) ? '收起' : `查看全部${order.items.length}件商品` }}
                </button>
              </div>

              <!-- 展开的商品列表 -->
              <div
                v-if="expandedOrders.includes(order.id) && order.items.length > 3"
                class="space-y-4 pt-4 border-t border-gray-200"
              >
                <div
                  v-for="item in order.items.slice(3)"
                  :key="item.id"
                  class="flex items-center space-x-4"
                >
                  <img
                    :src="item.productImageUrl || '/placeholder-product.png'"
                    :alt="item.productName"
                    class="w-16 h-16 rounded-md object-cover"
                  >
                  <div class="flex-1 min-w-0">
                    <h4 class="text-sm font-medium text-gray-900 truncate">
                      {{ item.productName }}
                    </h4>
                    <p class="text-xs text-gray-500">
                      {{ item.productSpecs }} | 数量: {{ item.quantity }}
                    </p>
                    <p class="text-sm font-medium text-gray-900">
                      ¥{{ item.totalPrice.toFixed(2) }}
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 订单操作 -->
          <div class="px-6 py-4 border-t border-gray-200 bg-gray-50">
            <div class="flex items-center justify-between">
              <div class="flex items-center space-x-2 text-xs text-gray-600">
                <span v-if="order.paymentStatus === 'PAID'">
                  支付时间: {{ formatDateTime(order.paidAt) }}
                </span>
                <span v-if="order.trackingNumber">
                  物流单号: {{ order.trackingNumber }}
                </span>
              </div>
              <div class="flex items-center space-x-3">
                <!-- 查看详情 -->
                <router-link
                  :to="`/orders/${order.id}`"
                  class="text-sm text-indigo-600 hover:text-indigo-500 font-medium"
                >
                  查看详情
                </router-link>

                <!-- 物流追踪 -->
                <button
                  v-if="order.trackingNumber"
                  @click="handleTrackOrder(order.id)"
                  class="text-sm text-indigo-600 hover:text-indigo-500 font-medium"
                >
                  物流追踪
                </button>

                <!-- 再次购买 -->
                <button
                  @click="handleReorder(order.id)"
                  class="text-sm text-indigo-600 hover:text-indigo-500 font-medium"
                >
                  再次购买
                </button>

                <!-- 取消订单 -->
                <button
                  v-if="canCancel(order)"
                  @click="handleCancelOrder(order.id)"
                  class="text-sm text-red-600 hover:text-red-500 font-medium"
                >
                  取消订单
                </button>

                <!-- 申请退款 -->
                <button
                  v-if="canRefund(order)"
                  @click="handleRequestRefund(order.id)"
                  class="text-sm text-orange-600 hover:text-orange-500 font-medium"
                >
                  申请退款
                </button>

                <!-- 确认收货 -->
                <button
                  v-if="canConfirmDelivery(order)"
                  @click="handleConfirmDelivery(order.id)"
                  class="px-4 py-2 bg-green-600 text-white text-sm font-medium rounded-md hover:bg-green-700"
                >
                  确认收货
                </button>

                <!-- 立即支付 -->
                <button
                  v-if="canPay(order)"
                  @click="handlePayOrder(order.id)"
                  class="px-4 py-2 bg-indigo-600 text-white text-sm font-medium rounded-md hover:bg-indigo-700"
                >
                  立即支付
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="pagination.totalPages > 1" class="mt-8 flex justify-center">
        <nav class="flex items-center space-x-2">
          <button
            @click="goToPage(pagination.page - 1)"
            :disabled="pagination.page === 0"
            class="px-3 py-2 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:bg-gray-100 disabled:text-gray-400 disabled:cursor-not-allowed"
          >
            上一页
          </button>
          
          <button
            v-for="page in visiblePages"
            :key="page"
            @click="goToPage(page - 1)"
            class="px-3 py-2 text-sm font-medium rounded-md"
            :class="page === pagination.page + 1 
              ? 'bg-indigo-600 text-white' 
              : 'text-gray-700 bg-white border border-gray-300 hover:bg-gray-50'"
          >
            {{ page }}
          </button>
          
          <button
            @click="goToPage(pagination.page + 1)"
            :disabled="pagination.page >= pagination.totalPages - 1"
            class="px-3 py-2 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:bg-gray-100 disabled:text-gray-400 disabled:cursor-not-allowed"
          >
            下一页
          </button>
        </nav>
      </div>
    </div>

    <!-- 取消订单确认模态框 -->
    <CancelOrderModal
      v-if="showCancelModal"
      :order-id="selectedOrderId"
      :order-number="selectedOrder?.orderNumber"
      @close="showCancelModal = false"
      @confirm="handleCancelConfirm"
    />

    <!-- 退款申请模态框 -->
    <RefundModal
      v-if="showRefundModal"
      :order-id="selectedOrderId"
      :order-number="selectedOrder?.orderNumber"
      :order-amount="selectedOrder?.totalAmount"
      :max-refund-amount="selectedOrder?.totalAmount"
      @close="showRefundModal = false"
      @confirm="handleRefundConfirm"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi, type Order, OrderStatus, PaymentStatus, orderUtils } from '@/api/order'
import { useNotification } from '@/composables/useNotification'
import CancelOrderModal from '@/components/CancelOrderModal.vue'
import RefundModal from '@/components/RefundModal.vue'

// 组合式API
const router = useRouter()
const { success, error } = useNotification()

// 响应式数据
const loading = ref(false)
const orders = ref<Order[]>([])
const selectedStatus = ref('')
const searchKeyword = ref('')
const selectedTimeRange = ref('')
const expandedOrders = ref<number[]>([])

// 模态框状态
const showCancelModal = ref(false)
const showRefundModal = ref(false)
const selectedOrderId = ref<number | null>(null)

// 分页信息
const pagination = ref({
  page: 0,
  size: 10,
  totalElements: 0,
  totalPages: 0
})

// 状态标签
const statusTabs = ref([
  { label: '全部', value: '', count: 0 },
  { label: '待支付', value: 'PENDING', count: 0 },
  { label: '待发货', value: 'CONFIRMED', count: 0 },
  { label: '待收货', value: 'SHIPPED', count: 0 },
  { label: '已完成', value: 'COMPLETED', count: 0 },
  { label: '已取消', value: 'CANCELLED', count: 0 }
])

// 计算属性
const selectedOrder = computed(() => {
  return selectedOrderId.value ? orders.value.find(order => order.id === selectedOrderId.value) : null
})

const visiblePages = computed(() => {
  const current = pagination.value.page + 1
  const total = pagination.value.totalPages
  const delta = 2
  const range = []
  const start = Math.max(1, current - delta)
  const end = Math.min(total, current + delta)
  
  for (let i = start; i <= end; i++) {
    range.push(i)
  }
  
  return range
})

// 方法
const loadOrders = async () => {
  try {
    loading.value = true
    
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      status: selectedStatus.value || undefined,
      orderNumber: searchKeyword.value || undefined,
      ...(selectedTimeRange.value && {
        startDate: getStartDate(selectedTimeRange.value),
        endDate: new Date().toISOString().split('T')[0]
      })
    }
    
    const response = await orderApi.getUserOrders(params)
    const data = response.data
    
    orders.value = data.content
    pagination.value = {
      page: data.page,
      size: data.size,
      totalElements: data.totalElements,
      totalPages: data.totalPages
    }
    
    // 更新状态计数
    await updateStatusCounts()
    
  } catch (err) {
    error('加载订单失败', '请刷新页面重试')
  } finally {
    loading.value = false
  }
}

const updateStatusCounts = async () => {
  try {
    // TODO: 调用API获取各状态的订单数量
    const counts = {
      '': 0,
      'PENDING': 0,
      'CONFIRMED': 0,
      'SHIPPED': 0,
      'COMPLETED': 0,
      'CANCELLED': 0
    }
    
    statusTabs.value.forEach(tab => {
      tab.count = counts[tab.value] || 0
    })
  } catch (err) {
    console.error('更新状态计数失败:', err)
  }
}

const getStartDate = (range: string): string => {
  const date = new Date()
  date.setDate(date.getDate() - parseInt(range))
  return date.toISOString().split('T')[0]
}

const handleSearch = () => {
  pagination.value.page = 0
  loadOrders()
}

const handleTimeRangeChange = () => {
  pagination.value.page = 0
  loadOrders()
}

const goToPage = (page: number) => {
  pagination.value.page = page
  loadOrders()
}

const toggleOrderItems = (orderId: number) => {
  const index = expandedOrders.value.indexOf(orderId)
  if (index > -1) {
    expandedOrders.value.splice(index, 1)
  } else {
    expandedOrders.value.push(orderId)
  }
}

const handleTrackOrder = (orderId: number) => {
  // TODO: 打开物流追踪页面或模态框
  router.push(`/orders/${orderId}/tracking`)
}

const handleReorder = async (orderId: number) => {
  try {
    // TODO: 实现再次购买功能
    success('已添加到购物车', '相关商品已添加到购物车')
    router.push('/cart')
  } catch (err) {
    error('操作失败', '请重试')
  }
}

const handleCancelOrder = (orderId: number) => {
  selectedOrderId.value = orderId
  showCancelModal.value = true
}

const handleCancelConfirm = async (reason: string) => {
  if (!selectedOrderId.value) return
  
  try {
    await orderApi.cancel(selectedOrderId.value, { reason })
    success('订单已取消', '')
    showCancelModal.value = false
    selectedOrderId.value = null
    await loadOrders()
  } catch (err) {
    error('取消失败', '请重试')
  }
}

const handleRequestRefund = (orderId: number) => {
  selectedOrderId.value = orderId
  showRefundModal.value = true
}

const handleRefundConfirm = async (data: {
  amount: number
  reason: string
  description: string
  method: string
  bankInfo?: {
    accountName: string
    accountNumber: string
    bankName: string
  }
  alipayAccount?: string
}) => {
  if (!selectedOrderId.value) return
  
  try {
    await orderApi.requestRefund(selectedOrderId.value, data.reason, data.amount)
    success('退款申请已提交', '我们会尽快处理您的申请')
    showRefundModal.value = false
    selectedOrderId.value = null
    await loadOrders()
  } catch (err) {
    error('申请失败', '请重试')
  }
}

const handleConfirmDelivery = async (orderId: number) => {
  try {
    await orderApi.confirmDelivery(orderId)
    success('确认收货成功', '感谢您的购买')
    await loadOrders()
  } catch (err) {
    error('操作失败', '请重试')
  }
}

const handlePayOrder = (orderId: number) => {
  router.push({
    path: '/payment',
    query: { orderId }
  })
}

// 订单状态判断方法
const canCancel = (order: Order) => {
  return orderUtils.canCancel(order)
}

const canRefund = (order: Order) => {
  return orderUtils.canRefund(order)
}

const canConfirmDelivery = (order: Order) => {
  return orderUtils.canConfirmDelivery(order)
}

const canPay = (order: Order) => {
  return orderUtils.canPay(order)
}

// 格式化方法
const formatDateTime = (dateString: string) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatOrderNumber = (orderNumber: string) => {
  return orderUtils.formatOrderNumber(orderNumber)
}

const getStatusText = (status: OrderStatus) => {
  return orderUtils.getStatusText(status)
}

const getStatusBadgeClass = (status: OrderStatus) => {
  const color = orderUtils.getStatusColor(status)
  const colorMap: Record<string, string> = {
    orange: 'bg-orange-100 text-orange-800',
    blue: 'bg-blue-100 text-blue-800',
    cyan: 'bg-cyan-100 text-cyan-800',
    purple: 'bg-purple-100 text-purple-800',
    geekblue: 'bg-indigo-100 text-indigo-800',
    green: 'bg-green-100 text-green-800',
    red: 'bg-red-100 text-red-800',
    magenta: 'bg-pink-100 text-pink-800'
  }
  return colorMap[color] || 'bg-gray-100 text-gray-800'
}

// 监听状态变化
watch(selectedStatus, () => {
  pagination.value.page = 0
  loadOrders()
})

// 生命周期
onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-list-page {
  min-height: calc(100vh - 200px);
}
</style>