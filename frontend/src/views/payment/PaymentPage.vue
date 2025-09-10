<template>
  <div class="payment-page">
    <div class="container mx-auto px-4 py-8">
      <!-- 页面标题和进度条 -->
      <div class="mb-8">
        <h1 class="text-3xl font-bold text-gray-900 mb-4">支付</h1>
        
        <!-- 支付流程步骤 -->
        <div class="flex items-center space-x-4 mb-6">
          <div class="flex items-center">
            <div class="flex items-center justify-center w-8 h-8 bg-green-500 text-white rounded-full text-sm font-medium">
              ✓
            </div>
            <span class="ml-2 text-sm text-gray-600">购物车</span>
          </div>
          <div class="flex-1 h-0.5 bg-green-500"></div>
          <div class="flex items-center">
            <div class="flex items-center justify-center w-8 h-8 bg-green-500 text-white rounded-full text-sm font-medium">
              ✓
            </div>
            <span class="ml-2 text-sm text-gray-600">确认订单</span>
          </div>
          <div class="flex-1 h-0.5 bg-green-500"></div>
          <div class="flex items-center">
            <div class="flex items-center justify-center w-8 h-8 bg-indigo-600 text-white rounded-full text-sm font-medium">
              3
            </div>
            <span class="ml-2 text-sm text-indigo-600 font-medium">支付</span>
          </div>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-16">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600"></div>
      </div>

      <!-- 支付失败提示 -->
      <div v-else-if="errorMessage" class="bg-red-50 border border-red-200 rounded-lg p-6 mb-6">
        <div class="flex items-center">
          <svg class="w-6 h-6 text-red-600 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
          <div>
            <h3 class="text-lg font-medium text-red-800 mb-1">支付失败</h3>
            <p class="text-red-600">{{ errorMessage }}</p>
          </div>
        </div>
        <div class="mt-4">
          <button
            @click="handleRetry"
            class="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700 mr-3"
          >
            重试
          </button>
          <button
            @click="backToOrder"
            class="bg-gray-300 text-gray-700 px-4 py-2 rounded-md hover:bg-gray-400"
          >
            返回订单
          </button>
        </div>
      </div>

      <!-- 主要内容 -->
      <div v-else class="lg:grid lg:grid-cols-12 lg:gap-x-12 xl:gap-x-16">
        <!-- 左侧：支付信息 -->
        <div class="lg:col-span-7 space-y-6">
          <!-- 支付倒计时 -->
          <div v-if="payment && payment.status === 'PENDING'" class="bg-yellow-50 border border-yellow-200 rounded-lg p-6">
            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <svg class="w-6 h-6 text-yellow-600 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <span class="text-yellow-800 font-medium">请在限定时间内完成支付</span>
              </div>
              <div class="text-2xl font-bold text-yellow-600">
                {{ formatCountdown(remainingTime) }}
              </div>
            </div>
          </div>

          <!-- 支付方式选择 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <h2 class="text-lg font-medium text-gray-900 mb-4">选择支付方式</h2>
            
            <!-- 推荐支付方式 -->
            <div v-if="recommendedMethods.length > 0" class="mb-6">
              <h3 class="text-sm font-medium text-gray-700 mb-3">推荐支付方式</h3>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                <label
                  v-for="method in recommendedMethods"
                  :key="method.id"
                  class="relative flex items-center p-4 border border-gray-200 rounded-lg cursor-pointer hover:border-indigo-300 focus-within:ring-2 focus-within:ring-indigo-500"
                  :class="{ 'border-indigo-500 bg-indigo-50': selectedPaymentMethod?.id === method.id }"
                >
                  <input
                    type="radio"
                    :value="method.id"
                    v-model="selectedPaymentMethod"
                    class="sr-only"
                  >
                  <div class="flex items-center flex-1">
                    <img
                      :src="getPaymentMethodIcon(method.paymentMethod)"
                      :alt="method.displayName"
                      class="w-8 h-8 mr-3"
                    >
                    <div class="flex-1">
                      <p class="text-sm font-medium text-gray-900">{{ method.displayName }}</p>
                      <p class="text-xs text-gray-500">{{ method.description }}</p>
                    </div>
                    <div v-if="method.feeValue > 0" class="text-right">
                      <p class="text-xs text-gray-500">手续费</p>
                      <p class="text-sm font-medium text-gray-900">
                        <span v-if="method.feeType === 'PERCENTAGE'">{{ method.feeValue }}%</span>
                        <span v-else>¥{{ method.feeValue.toFixed(2) }}</span>
                      </p>
                    </div>
                  </div>
                  <div class="absolute -inset-px rounded-lg border-2 pointer-events-none"
                       :class="selectedPaymentMethod?.id === method.id ? 'border-indigo-500' : 'border-transparent'"></div>
                </label>
              </div>
            </div>

            <!-- 所有支付方式 -->
            <div v-if="availableMethods.length > 0">
              <h3 class="text-sm font-medium text-gray-700 mb-3">所有支付方式</h3>
              <div class="space-y-3">
                <label
                  v-for="method in availableMethods"
                  :key="method.id"
                  class="relative flex items-center p-4 border border-gray-200 rounded-lg cursor-pointer hover:border-indigo-300 focus-within:ring-2 focus-within:ring-indigo-500"
                  :class="{ 'border-indigo-500 bg-indigo-50': selectedPaymentMethod?.id === method.id }"
                >
                  <input
                    type="radio"
                    :value="method.id"
                    v-model="selectedPaymentMethod"
                    class="sr-only"
                  >
                  <div class="flex items-center justify-between flex-1">
                    <div class="flex items-center">
                      <img
                        :src="getPaymentMethodIcon(method.paymentMethod)"
                        :alt="method.displayName"
                        class="w-8 h-8 mr-3"
                      >
                      <div>
                        <p class="text-sm font-medium text-gray-900">{{ method.displayName }}</p>
                        <p class="text-xs text-gray-500">{{ method.description }}</p>
                      </div>
                    </div>
                    <div v-if="method.feeValue > 0" class="text-right">
                      <p class="text-xs text-gray-500">手续费</p>
                      <p class="text-sm font-medium text-gray-900">
                        <span v-if="method.feeType === 'PERCENTAGE'">{{ method.feeValue }}%</span>
                        <span v-else>¥{{ method.feeValue.toFixed(2) }}</span>
                      </p>
                    </div>
                  </div>
                  <div class="absolute -inset-px rounded-lg border-2 pointer-events-none"
                       :class="selectedPaymentMethod?.id === method.id ? 'border-indigo-500' : 'border-transparent'"></div>
                </label>
              </div>
            </div>

            <!-- 无可用支付方式 -->
            <div v-if="availableMethods.length === 0 && recommendedMethods.length === 0" class="text-center py-8">
              <svg class="mx-auto h-12 w-12 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1" />
              </svg>
              <p class="text-gray-500">暂无可用的支付方式</p>
            </div>
          </div>

          <!-- 支付确认 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <h2 class="text-lg font-medium text-gray-900 mb-4">支付确认</h2>
            
            <div class="space-y-4">
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">订单号</span>
                <span class="text-gray-900 font-mono">{{ order?.orderNumber }}</span>
              </div>
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">支付金额</span>
                <span class="text-gray-900 font-medium">¥{{ order?.totalAmount.toFixed(2) }}</span>
              </div>
              <div v-if="selectedPaymentMethod && calculateFee() > 0" class="flex justify-between text-sm">
                <span class="text-gray-600">手续费</span>
                <span class="text-gray-900">+¥{{ calculateFee().toFixed(2) }}</span>
              </div>
              <div class="flex justify-between text-base font-medium pt-2 border-t border-gray-200">
                <span class="text-gray-900">实付金额</span>
                <span class="text-gray-900">¥{{ getTotalAmount().toFixed(2) }}</span>
              </div>
            </div>

            <div class="mt-6">
              <button
                @click="handlePay"
                :disabled="!selectedPaymentMethod || paying"
                class="w-full bg-indigo-600 text-white py-3 px-4 rounded-md font-medium hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 disabled:bg-gray-300 disabled:cursor-not-allowed"
              >
                <span v-if="paying">正在处理...</span>
                <span v-else>确认支付 ¥{{ getTotalAmount().toFixed(2) }}</span>
              </button>
            </div>
          </div>
        </div>

        <!-- 右侧：订单信息 -->
        <div class="lg:col-span-5 mt-6 lg:mt-0">
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6 sticky top-4">
            <h2 class="text-lg font-medium text-gray-900 mb-4">订单信息</h2>

            <!-- 订单基本信息 -->
            <div v-if="order" class="space-y-3 mb-6">
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">订单号</span>
                <span class="text-gray-900 font-mono">{{ order.orderNumber }}</span>
              </div>
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">订单时间</span>
                <span class="text-gray-900">{{ formatDate(order.createdAt) }}</span>
              </div>
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">商品总价</span>
                <span class="text-gray-900">¥{{ order.subtotalAmount.toFixed(2) }}</span>
              </div>
              <div v-if="order.discountAmount > 0" class="flex justify-between text-sm">
                <span class="text-gray-600">优惠减免</span>
                <span class="text-red-600">-¥{{ order.discountAmount.toFixed(2) }}</span>
              </div>
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">运费</span>
                <span class="text-gray-900">
                  <span v-if="order.shippingFee === 0">免运费</span>
                  <span v-else">¥{{ order.shippingFee.toFixed(2) }}</span>
                </span>
              </div>
              <div class="border-t border-gray-200 pt-3">
                <div class="flex justify-between text-base font-medium">
                  <span class="text-gray-900">订单金额</span>
                  <span class="text-gray-900">¥{{ order.totalAmount.toFixed(2) }}</span>
                </div>
              </div>
            </div>

            <!-- 支付安全提示 -->
            <div class="mt-6 pt-6 border-t border-gray-200">
              <h3 class="text-sm font-medium text-gray-900 mb-3">支付安全</h3>
              <div class="space-y-2 text-xs text-gray-600">
                <div class="flex items-center space-x-2">
                  <svg class="w-4 h-4 text-green-500" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
                  </svg>
                  <span>SSL加密传输</span>
                </div>
                <div class="flex items-center space-x-2">
                  <svg class="w-4 h-4 text-green-500" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
                  </svg>
                  <span>官方支付通道</span>
                </div>
                <div class="flex items-center space-x-2">
                  <svg class="w-4 h-4 text-green-500" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
                  </svg>
                  <span>资金安全保障</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 支付处理模态框 -->
    <PaymentProcessModal
      v-if="showPaymentModal"
      :payment-data="paymentData"
      @close="showPaymentModal = false"
      @success="handlePaymentSuccess"
      @failure="handlePaymentFailure"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { paymentApi, type PaymentMethodConfig, type Payment, type PaymentInitResponse, PaymentMethod } from '@/api/payment'
import { orderApi, type Order } from '@/api/order'
import { useNotification } from '@/composables/useNotification'
import { paymentUtils } from '@/api/payment'
import PaymentProcessModal from '@/components/PaymentProcessModal.vue'

// 组合式API
const route = useRoute()
const router = useRouter()
const { success, error } = useNotification()

// 响应式数据
const loading = ref(false)
const paying = ref(false)
const errorMessage = ref('')
const order = ref<Order | null>(null)
const payment = ref<Payment | null>(null)
const availableMethods = ref<PaymentMethodConfig[]>([])
const recommendedMethods = ref<PaymentMethodConfig[]>([])
const selectedPaymentMethod = ref<PaymentMethodConfig | null>(null)
const remainingTime = ref(0)
const showPaymentModal = ref(false)
const paymentData = ref<PaymentInitResponse | null>(null)

// 计时器
let countdownTimer: NodeJS.Timeout | null = null

// 计算属性
const totalAmount = computed(() => {
  if (!order.value) return 0
  return order.value.totalAmount
})

// 方法
const loadData = async () => {
  try {
    loading.value = true
    errorMessage.value = ''

    const orderId = route.params.orderId as string
    if (!orderId) {
      throw new Error('订单ID不能为空')
    }

    // 加载订单信息
    const orderResponse = await orderApi.getById(parseInt(orderId))
    order.value = orderResponse.data

    // 检查订单状态
    if (order.value.paymentStatus === 'PAID') {
      error('订单已支付', '该订单已经完成支付')
      router.push(`/orders/${orderId}`)
      return
    }

    // 加载可用支付方式
    await loadPaymentMethods()

    // 检查是否已有支付记录
    const paymentsResponse = await paymentApi.getPaymentsByOrderId(parseInt(orderId))
    const payments = paymentsResponse.data
    const pendingPayment = payments.find(p => p.status === 'PENDING' || p.status === 'PROCESSING')
    
    if (pendingPayment) {
      payment.value = pendingPayment
      startCountdown()
    }

  } catch (err: any) {
    errorMessage.value = err.message || '加载失败，请重试'
  } finally {
    loading.value = false
  }
}

const loadPaymentMethods = async () => {
  try {
    // 加载推荐支付方式
    const recommendedResponse = await paymentApi.getRecommendedPaymentMethods(3)
    recommendedMethods.value = recommendedResponse.data

    // 加载所有可用支付方式
    const availableResponse = await paymentApi.getAvailablePaymentMethods({
      amount: order.value?.totalAmount,
      currency: order.value?.currency || 'CNY',
      country: 'CN'
    })
    
    // 过滤掉已在推荐列表中的方式
    const recommendedIds = recommendedMethods.value.map(m => m.id)
    availableMethods.value = availableResponse.data.filter(m => !recommendedIds.includes(m.id))

    // 默认选择第一个推荐方式
    if (recommendedMethods.value.length > 0) {
      selectedPaymentMethod.value = recommendedMethods.value[0]
    } else if (availableMethods.value.length > 0) {
      selectedPaymentMethod.value = availableMethods.value[0]
    }

  } catch (err) {
    console.error('加载支付方式失败:', err)
  }
}

const handlePay = async () => {
  if (!selectedPaymentMethod.value || !order.value) return

  try {
    paying.value = true

    // 如果没有支付记录，先创建
    if (!payment.value) {
      const createResponse = await paymentApi.createPaymentForOrder(order.value.id, {
        paymentMethod: selectedPaymentMethod.value.paymentMethod
      })
      payment.value = createResponse.data
    }

    // 初始化支付
    const initResponse = await paymentApi.initializePayment(payment.value.id, {
      return_url: `${window.location.origin}/payment/success`,
      cancel_url: `${window.location.origin}/payment/cancel`
    })

    paymentData.value = initResponse.data

    // 根据支付方式处理
    if (initResponse.data.paymentUrl) {
      // 跳转到支付页面
      window.location.href = initResponse.data.paymentUrl
    } else if (initResponse.data.qrCode) {
      // 显示二维码支付
      showPaymentModal.value = true
    } else {
      // 其他支付方式
      showPaymentModal.value = true
    }

  } catch (err: any) {
    error('支付失败', err.message || '支付初始化失败，请重试')
  } finally {
    paying.value = false
  }
}

const handleRetry = () => {
  errorMessage.value = ''
  loadData()
}

const backToOrder = () => {
  if (order.value) {
    router.push(`/orders/${order.value.id}`)
  } else {
    router.push('/orders')
  }
}

const handlePaymentSuccess = (paymentResult: any) => {
  showPaymentModal.value = false
  success('支付成功', '订单支付完成')
  router.push(`/payment/success?orderId=${order.value?.id}`)
}

const handlePaymentFailure = (error: any) => {
  showPaymentModal.value = false
  errorMessage.value = error.message || '支付失败'
}

const calculateFee = (): number => {
  if (!selectedPaymentMethod.value || !order.value) return 0

  const method = selectedPaymentMethod.value
  const amount = order.value.totalAmount

  if (method.feeValue <= 0) return 0

  switch (method.feeType) {
    case 'PERCENTAGE':
      return amount * method.feeValue / 100
    case 'FIXED':
      return method.feeValue
    case 'MIXED':
      return (method.minFee || 0) + amount * method.feeValue / 100
    default:
      return 0
  }
}

const getTotalAmount = (): number => {
  return totalAmount.value + calculateFee()
}

const startCountdown = () => {
  if (!payment.value?.expiresAt) return

  const updateCountdown = () => {
    if (!payment.value?.expiresAt) return

    const now = new Date().getTime()
    const expires = new Date(payment.value.expiresAt).getTime()
    const remaining = Math.max(0, expires - now)

    remainingTime.value = Math.floor(remaining / 1000)

    if (remaining <= 0) {
      clearInterval(countdownTimer!)
      errorMessage.value = '支付已超时，请重新发起支付'
    }
  }

  updateCountdown()
  countdownTimer = setInterval(updateCountdown, 1000)
}

const formatCountdown = (seconds: number): string => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = seconds % 60
  return `${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}`
}

const formatDate = (dateString: string): string => {
  return new Date(dateString).toLocaleString('zh-CN')
}

const getPaymentMethodIcon = (method: PaymentMethod): string => {
  return paymentUtils.getPaymentMethodIcon(method)
}

// 生命周期
onMounted(() => {
  loadData()
})

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
.payment-page {
  min-height: calc(100vh - 200px);
}
</style>