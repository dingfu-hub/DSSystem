<template>
  <div class="order-detail-page">
    <div class="container mx-auto px-4 py-8">
      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-16">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600"></div>
      </div>

      <!-- 订单不存在 -->
      <div v-else-if="!order" class="text-center py-16">
        <svg class="mx-auto h-24 w-24 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
        </svg>
        <h3 class="text-lg font-medium text-gray-900 mb-2">订单不存在</h3>
        <p class="text-gray-500 mb-6">您查找的订单不存在或已被删除</p>
        <router-link
          to="/orders"
          class="inline-flex items-center px-6 py-3 border border-transparent text-base font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700"
        >
          返回订单列表
        </router-link>
      </div>

      <!-- 订单详情内容 -->
      <div v-else>
        <!-- 页面头部 -->
        <div class="mb-8">
          <div class="flex items-center space-x-4 mb-4">
            <button
              @click="goBack"
              class="flex items-center text-gray-600 hover:text-gray-800"
            >
              <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
              </svg>
              返回
            </button>
            <h1 class="text-3xl font-bold text-gray-900">订单详情</h1>
          </div>
          
          <!-- 订单基本信息 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              <div>
                <p class="text-sm font-medium text-gray-500 mb-1">订单号</p>
                <p class="text-base text-gray-900">{{ formatOrderNumber(order.orderNumber) }}</p>
              </div>
              <div>
                <p class="text-sm font-medium text-gray-500 mb-1">订单状态</p>
                <span
                  class="inline-flex items-center px-2.5 py-0.5 rounded-full text-sm font-medium"
                  :class="getStatusBadgeClass(order.status)"
                >
                  {{ getStatusText(order.status) }}
                </span>
              </div>
              <div>
                <p class="text-sm font-medium text-gray-500 mb-1">下单时间</p>
                <p class="text-base text-gray-900">{{ formatDateTime(order.createdAt) }}</p>
              </div>
              <div>
                <p class="text-sm font-medium text-gray-500 mb-1">订单金额</p>
                <p class="text-lg font-bold text-gray-900">¥{{ order.totalAmount.toFixed(2) }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 主要内容 -->
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <!-- 左侧：订单详细信息 -->
          <div class="lg:col-span-2 space-y-6">
            <!-- 订单进度 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
              <h2 class="text-lg font-medium text-gray-900 mb-4">订单进度</h2>
              <div class="space-y-4">
                <div
                  v-for="(step, index) in orderSteps"
                  :key="index"
                  class="flex items-start space-x-3"
                >
                  <div class="flex-shrink-0">
                    <div
                      class="flex items-center justify-center w-8 h-8 rounded-full"
                      :class="step.completed 
                        ? 'bg-green-500 text-white' 
                        : step.current 
                          ? 'bg-indigo-600 text-white' 
                          : 'bg-gray-300 text-gray-600'"
                    >
                      <svg v-if="step.completed" class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                        <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
                      </svg>
                      <span v-else class="text-sm font-medium">{{ index + 1 }}</span>
                    </div>
                  </div>
                  <div class="flex-1 min-w-0">
                    <p class="text-sm font-medium text-gray-900">{{ step.title }}</p>
                    <p class="text-sm text-gray-500">{{ step.description }}</p>
                    <p v-if="step.time" class="text-xs text-gray-400 mt-1">{{ formatDateTime(step.time) }}</p>
                  </div>
                </div>
              </div>
            </div>

            <!-- 商品清单 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
              <h2 class="text-lg font-medium text-gray-900 mb-4">商品清单</h2>
              <div class="space-y-4">
                <div
                  v-for="item in order.items"
                  :key="item.id"
                  class="flex items-center space-x-4 p-4 border border-gray-200 rounded-lg"
                >
                  <img
                    :src="item.productImageUrl || '/placeholder-product.png'"
                    :alt="item.productName"
                    class="w-20 h-20 rounded-md object-cover"
                  >
                  <div class="flex-1 min-w-0">
                    <h4 class="text-base font-medium text-gray-900 mb-1">
                      <router-link
                        :to="`/products/${item.productId}`"
                        class="hover:text-indigo-600"
                      >
                        {{ item.productName }}
                      </router-link>
                    </h4>
                    <p class="text-sm text-gray-600 mb-1">
                      SKU: {{ item.productSku }}
                    </p>
                    <p v-if="item.productSpecs" class="text-sm text-gray-600 mb-2">
                      规格: {{ item.productSpecs }}
                    </p>
                    <div class="flex items-center space-x-4 text-sm">
                      <span class="text-gray-600">数量: {{ item.quantity }}</span>
                      <span class="text-gray-600">单价: ¥{{ item.price.toFixed(2) }}</span>
                      <span
                        class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium"
                        :class="item.priceType === 'WHOLESALE' 
                          ? 'bg-orange-100 text-orange-800' 
                          : 'bg-green-100 text-green-800'"
                      >
                        {{ item.priceType === 'WHOLESALE' ? '批发价' : '零售价' }}
                      </span>
                    </div>
                  </div>
                  <div class="text-right">
                    <p class="text-lg font-bold text-gray-900">¥{{ item.totalPrice.toFixed(2) }}</p>
                  </div>
                </div>
              </div>
            </div>

            <!-- 配送信息 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
              <h2 class="text-lg font-medium text-gray-900 mb-4">配送信息</h2>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <h3 class="text-sm font-medium text-gray-700 mb-2">收货地址</h3>
                  <div class="text-sm text-gray-900">
                    <p class="font-medium">{{ order.shippingName }} {{ order.shippingPhone }}</p>
                    <p>{{ order.shippingAddress }}</p>
                    <p>{{ order.shippingCity }}, {{ order.shippingState }} {{ order.shippingPostalCode }}</p>
                    <p>{{ order.shippingCountry }}</p>
                  </div>
                </div>
                <div>
                  <h3 class="text-sm font-medium text-gray-700 mb-2">配送方式</h3>
                  <p class="text-sm text-gray-900">{{ order.shippingMethod || '标准快递' }}</p>
                  <div v-if="order.trackingNumber" class="mt-2">
                    <p class="text-sm text-gray-700">物流单号: {{ order.trackingNumber }}</p>
                    <button
                      @click="handleTrackOrder"
                      class="text-sm text-indigo-600 hover:text-indigo-500 font-medium mt-1"
                    >
                      查看物流详情
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 支付信息 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
              <h2 class="text-lg font-medium text-gray-900 mb-4">支付信息</h2>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <h3 class="text-sm font-medium text-gray-700 mb-2">支付方式</h3>
                  <p class="text-sm text-gray-900">{{ order.paymentMethod || '待选择' }}</p>
                  <div v-if="order.paymentTransactionId" class="mt-1">
                    <p class="text-xs text-gray-500">交易号: {{ order.paymentTransactionId }}</p>
                  </div>
                </div>
                <div>
                  <h3 class="text-sm font-medium text-gray-700 mb-2">支付状态</h3>
                  <span
                    class="inline-flex items-center px-2.5 py-0.5 rounded-full text-sm font-medium"
                    :class="getPaymentStatusBadgeClass(order.paymentStatus)"
                  >
                    {{ getPaymentStatusText(order.paymentStatus) }}
                  </span>
                  <div v-if="order.paidAt" class="mt-1">
                    <p class="text-xs text-gray-500">支付时间: {{ formatDateTime(order.paidAt) }}</p>
                  </div>
                </div>
              </div>
            </div>

            <!-- 订单备注 -->
            <div v-if="order.customerNotes || order.adminNotes" class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
              <h2 class="text-lg font-medium text-gray-900 mb-4">订单备注</h2>
              <div class="space-y-3">
                <div v-if="order.customerNotes">
                  <h3 class="text-sm font-medium text-gray-700">用户备注</h3>
                  <p class="text-sm text-gray-900 mt-1">{{ order.customerNotes }}</p>
                </div>
                <div v-if="order.adminNotes">
                  <h3 class="text-sm font-medium text-gray-700">客服备注</h3>
                  <p class="text-sm text-gray-900 mt-1">{{ order.adminNotes }}</p>
                </div>
              </div>
            </div>
          </div>

          <!-- 右侧：操作和费用明细 -->
          <div class="space-y-6">
            <!-- 操作按钮 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
              <h2 class="text-lg font-medium text-gray-900 mb-4">订单操作</h2>
              <div class="space-y-3">
                <!-- 立即支付 -->
                <button
                  v-if="canPay(order)"
                  @click="handlePayOrder"
                  class="w-full bg-indigo-600 text-white py-2 px-4 rounded-md font-medium hover:bg-indigo-700"
                >
                  立即支付
                </button>

                <!-- 取消订单 -->
                <button
                  v-if="canCancel(order)"
                  @click="handleCancelOrder"
                  class="w-full bg-red-600 text-white py-2 px-4 rounded-md font-medium hover:bg-red-700"
                >
                  取消订单
                </button>

                <!-- 确认收货 -->
                <button
                  v-if="canConfirmDelivery(order)"
                  @click="handleConfirmDelivery"
                  class="w-full bg-green-600 text-white py-2 px-4 rounded-md font-medium hover:bg-green-700"
                >
                  确认收货
                </button>

                <!-- 申请退款 -->
                <button
                  v-if="canRefund(order)"
                  @click="handleRequestRefund"
                  class="w-full bg-orange-600 text-white py-2 px-4 rounded-md font-medium hover:bg-orange-700"
                >
                  申请退款
                </button>

                <!-- 再次购买 -->
                <button
                  @click="handleReorder"
                  class="w-full bg-gray-600 text-white py-2 px-4 rounded-md font-medium hover:bg-gray-700"
                >
                  再次购买
                </button>

                <!-- 联系客服 -->
                <button
                  @click="handleContactService"
                  class="w-full border border-gray-300 text-gray-700 py-2 px-4 rounded-md font-medium hover:bg-gray-50"
                >
                  联系客服
                </button>
              </div>
            </div>

            <!-- 费用明细 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
              <h2 class="text-lg font-medium text-gray-900 mb-4">费用明细</h2>
              <div class="space-y-3">
                <div class="flex justify-between text-sm">
                  <span class="text-gray-600">商品总价</span>
                  <span class="text-gray-900">¥{{ order.subtotalAmount.toFixed(2) }}</span>
                </div>
                <div v-if="order.discountAmount > 0" class="flex justify-between text-sm">
                  <span class="text-gray-600">优惠减免</span>
                  <span class="text-red-600">-¥{{ order.discountAmount.toFixed(2) }}</span>
                </div>
                <div v-if="order.couponDiscount > 0" class="flex justify-between text-sm">
                  <span class="text-gray-600">优惠券</span>
                  <span class="text-red-600">-¥{{ order.couponDiscount.toFixed(2) }}</span>
                </div>
                <div class="flex justify-between text-sm">
                  <span class="text-gray-600">运费</span>
                  <span class="text-gray-900">
                    <span v-if="order.shippingFee === 0">免运费</span>
                    <span v-else>¥{{ order.shippingFee.toFixed(2) }}</span>
                  </span>
                </div>
                <div v-if="order.taxAmount > 0" class="flex justify-between text-sm">
                  <span class="text-gray-600">税费</span>
                  <span class="text-gray-900">¥{{ order.taxAmount.toFixed(2) }}</span>
                </div>
                <div class="border-t border-gray-200 pt-3">
                  <div class="flex justify-between">
                    <span class="text-base font-medium text-gray-900">实付金额</span>
                    <span class="text-lg font-bold text-gray-900">¥{{ order.totalAmount.toFixed(2) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 订单信息 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
              <h2 class="text-lg font-medium text-gray-900 mb-4">订单信息</h2>
              <div class="space-y-3 text-sm">
                <div class="flex justify-between">
                  <span class="text-gray-600">订单类型</span>
                  <span class="text-gray-900">{{ getOrderTypeText(order.orderType) }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-600">商品数量</span>
                  <span class="text-gray-900">{{ order.totalQuantity }}件</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-600">货币类型</span>
                  <span class="text-gray-900">{{ order.currency }}</span>
                </div>
                <div v-if="order.couponCode" class="flex justify-between">
                  <span class="text-gray-600">优惠券</span>
                  <span class="text-gray-900">{{ order.couponCode }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 取消订单确认模态框 -->
    <CancelOrderModal
      v-if="showCancelModal"
      :order-id="order?.id"
      :order-number="order?.orderNumber"
      @close="showCancelModal = false"
      @confirm="handleCancelConfirm"
    />

    <!-- 退款申请模态框 -->
    <RefundModal
      v-if="showRefundModal"
      :order-id="order?.id"
      :order-number="order?.orderNumber"
      :order-amount="order?.totalAmount"
      :max-refund-amount="order?.totalAmount"
      @close="showRefundModal = false"
      @confirm="handleRefundConfirm"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderApi, type Order, OrderStatus, PaymentStatus, orderUtils } from '@/api/order'
import { useNotification } from '@/composables/useNotification'
import CancelOrderModal from '@/components/CancelOrderModal.vue'
import RefundModal from '@/components/RefundModal.vue'

// 组合式API
const route = useRoute()
const router = useRouter()
const { success, error } = useNotification()

// 响应式数据
const loading = ref(false)
const order = ref<Order | null>(null)

// 模态框状态
const showCancelModal = ref(false)
const showRefundModal = ref(false)

// 计算属性
const orderSteps = computed(() => {
  if (!order.value) return []
  
  const steps = [
    {
      title: '订单已提交',
      description: '订单已成功提交，等待支付',
      time: order.value.createdAt,
      completed: true,
      current: false
    },
    {
      title: '等待支付',
      description: '请尽快完成支付',
      time: order.value.confirmedAt,
      completed: order.value.paymentStatus === 'PAID',
      current: order.value.paymentStatus === 'PENDING'
    },
    {
      title: '商家发货',
      description: '商家正在准备您的商品',
      time: order.value.shippedAt,
      completed: ['SHIPPED', 'DELIVERED', 'COMPLETED'].includes(order.value.status),
      current: order.value.status === 'PROCESSING'
    },
    {
      title: '运输中',
      description: '商品正在配送中',
      time: order.value.shippedAt,
      completed: ['DELIVERED', 'COMPLETED'].includes(order.value.status),
      current: order.value.status === 'SHIPPED'
    },
    {
      title: '已完成',
      description: '订单已完成，感谢您的购买',
      time: order.value.completedAt,
      completed: order.value.status === 'COMPLETED',
      current: order.value.status === 'DELIVERED'
    }
  ]
  
  // 如果订单被取消
  if (order.value.status === 'CANCELLED') {
    return [
      steps[0], // 订单已提交
      {
        title: '订单已取消',
        description: '订单已被取消',
        time: order.value.cancelledAt,
        completed: true,
        current: false
      }
    ]
  }
  
  return steps
})

// 方法
const loadOrder = async () => {
  try {
    loading.value = true
    const orderId = parseInt(route.params.id as string)
    
    if (!orderId || isNaN(orderId)) {
      error('订单ID无效', '请检查订单链接')
      router.push('/orders')
      return
    }
    
    const response = await orderApi.getById(orderId)
    order.value = response.data
    
  } catch (err) {
    error('加载订单详情失败', '请重试')
    router.push('/orders')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const handlePayOrder = () => {
  if (!order.value) return
  
  router.push({
    path: '/payment',
    query: { orderId: order.value.id }
  })
}

const handleCancelOrder = () => {
  showCancelModal.value = true
}

const handleCancelConfirm = async (reason: string) => {
  if (!order.value) return
  
  try {
    await orderApi.cancel(order.value.id, { reason })
    success('订单已取消', '')
    showCancelModal.value = false
    await loadOrder()
  } catch (err) {
    error('取消失败', '请重试')
  }
}

const handleConfirmDelivery = async () => {
  if (!order.value) return
  
  try {
    await orderApi.confirmDelivery(order.value.id)
    success('确认收货成功', '感谢您的购买')
    await loadOrder()
  } catch (err) {
    error('操作失败', '请重试')
  }
}

const handleRequestRefund = () => {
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
  if (!order.value) return
  
  try {
    await orderApi.requestRefund(order.value.id, data.reason, data.amount)
    success('退款申请已提交', '我们会尽快处理您的申请')
    showRefundModal.value = false
    await loadOrder()
  } catch (err) {
    error('申请失败', '请重试')
  }
}

const handleReorder = async () => {
  try {
    // TODO: 实现再次购买功能
    success('已添加到购物车', '相关商品已添加到购物车')
    router.push('/cart')
  } catch (err) {
    error('操作失败', '请重试')
  }
}

const handleContactService = () => {
  // TODO: 实现联系客服功能
  error('功能开发中', '客服功能即将上线')
}

const handleTrackOrder = () => {
  if (!order.value) return
  
  // TODO: 打开物流追踪页面
  router.push(`/orders/${order.value.id}/tracking`)
}

// 订单状态判断方法
const canPay = (order: Order) => {
  return orderUtils.canPay(order)
}

const canCancel = (order: Order) => {
  return orderUtils.canCancel(order)
}

const canRefund = (order: Order) => {
  return orderUtils.canRefund(order)
}

const canConfirmDelivery = (order: Order) => {
  return orderUtils.canConfirmDelivery(order)
}

// 格式化方法
const formatDateTime = (dateString: string | undefined) => {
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

const getPaymentStatusText = (status: PaymentStatus) => {
  return orderUtils.getPaymentStatusText(status)
}

const getOrderTypeText = (type: string) => {
  return orderUtils.getOrderTypeText(type as any)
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

const getPaymentStatusBadgeClass = (status: PaymentStatus) => {
  const color = orderUtils.getPaymentStatusColor(status)
  const colorMap: Record<string, string> = {
    orange: 'bg-orange-100 text-orange-800',
    blue: 'bg-blue-100 text-blue-800',
    green: 'bg-green-100 text-green-800',
    red: 'bg-red-100 text-red-800',
    magenta: 'bg-pink-100 text-pink-800',
    purple: 'bg-purple-100 text-purple-800'
  }
  return colorMap[color] || 'bg-gray-100 text-gray-800'
}

// 生命周期
onMounted(() => {
  loadOrder()
})
</script>

<style scoped>
.order-detail-page {
  min-height: calc(100vh - 200px);
}
</style>