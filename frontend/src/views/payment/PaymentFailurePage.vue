<template>
  <div class="payment-failure-page">
    <div class="container mx-auto px-4 py-8">
      <div class="max-w-2xl mx-auto">
        <!-- 失败图标和标题 -->
        <div class="text-center mb-8">
          <div class="mx-auto flex items-center justify-center h-24 w-24 rounded-full bg-red-100 mb-6">
            <svg class="h-12 w-12 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </div>
          <h1 class="text-3xl font-bold text-gray-900 mb-2">支付失败</h1>
          <p class="text-lg text-gray-600">很抱歉，您的支付未能成功完成</p>
        </div>

        <!-- 失败详情卡片 -->
        <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6 mb-6">
          <div class="space-y-4">
            <!-- 失败原因 -->
            <div class="bg-red-50 border border-red-200 rounded-lg p-4">
              <div class="flex items-start">
                <svg class="flex-shrink-0 h-5 w-5 text-red-400 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                  <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd" />
                </svg>
                <div class="ml-3">
                  <h3 class="text-sm font-medium text-red-800">支付失败原因</h3>
                  <p class="mt-1 text-sm text-red-700">{{ failureReason || '支付过程中发生错误，请稍后重试' }}</p>
                </div>
              </div>
            </div>

            <!-- 支付信息 -->
            <div v-if="payment" class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div class="space-y-3">
                <div>
                  <label class="text-sm font-medium text-gray-500">订单号</label>
                  <p class="text-gray-900 font-mono">{{ payment.orderId }}</p>
                </div>
                <div>
                  <label class="text-sm font-medium text-gray-500">支付金额</label>
                  <p class="text-gray-900 font-medium">¥{{ payment.amount.toFixed(2) }}</p>
                </div>
                <div>
                  <label class="text-sm font-medium text-gray-500">支付方式</label>
                  <p class="text-gray-900">{{ getPaymentMethodName(payment.paymentMethod) }}</p>
                </div>
              </div>
              <div class="space-y-3">
                <div>
                  <label class="text-sm font-medium text-gray-500">交易号</label>
                  <p class="text-gray-900 font-mono">{{ payment.transactionId }}</p>
                </div>
                <div>
                  <label class="text-sm font-medium text-gray-500">失败时间</label>
                  <p class="text-gray-900">{{ formatDate(payment.updatedAt) }}</p>
                </div>
                <div>
                  <label class="text-sm font-medium text-gray-500">支付状态</label>
                  <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                    支付失败
                  </span>
                </div>
              </div>
            </div>

            <!-- 错误码信息 -->
            <div v-if="errorCode" class="bg-gray-50 rounded-lg p-4">
              <div class="flex items-center justify-between">
                <div>
                  <h4 class="text-sm font-medium text-gray-900">错误代码</h4>
                  <p class="text-sm text-gray-600 font-mono">{{ errorCode }}</p>
                </div>
                <button
                  @click="copyErrorCode"
                  class="text-sm text-indigo-600 hover:text-indigo-500"
                >
                  复制
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- 解决方案建议 -->
        <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6 mb-6">
          <h2 class="text-lg font-medium text-gray-900 mb-4">解决方案</h2>
          <div class="space-y-4">
            <div class="flex items-start space-x-3">
              <div class="flex-shrink-0">
                <div class="flex items-center justify-center h-6 w-6 rounded-full bg-blue-100 text-blue-600 text-sm font-medium">
                  1
                </div>
              </div>
              <div>
                <h3 class="text-sm font-medium text-gray-900">检查支付信息</h3>
                <p class="text-sm text-gray-600">确认银行卡余额充足，支付密码正确</p>
              </div>
            </div>
            <div class="flex items-start space-x-3">
              <div class="flex-shrink-0">
                <div class="flex items-center justify-center h-6 w-6 rounded-full bg-blue-100 text-blue-600 text-sm font-medium">
                  2
                </div>
              </div>
              <div>
                <h3 class="text-sm font-medium text-gray-900">重新尝试支付</h3>
                <p class="text-sm text-gray-600">返回支付页面，选择其他支付方式或重试当前方式</p>
              </div>
            </div>
            <div class="flex items-start space-x-3">
              <div class="flex-shrink-0">
                <div class="flex items-center justify-center h-6 w-6 rounded-full bg-blue-100 text-blue-600 text-sm font-medium">
                  3
                </div>
              </div>
              <div>
                <h3 class="text-sm font-medium text-gray-900">联系客服</h3>
                <p class="text-sm text-gray-600">如问题持续存在，请联系客服获取帮助</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="flex flex-col sm:flex-row gap-4">
          <button
            @click="retryPayment"
            class="flex-1 bg-indigo-600 text-white py-3 px-6 rounded-md font-medium hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
          >
            重新支付
          </button>
          <button
            @click="changePaymentMethod"
            class="flex-1 bg-gray-100 text-gray-900 py-3 px-6 rounded-md font-medium hover:bg-gray-200 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-gray-500"
          >
            更换支付方式
          </button>
        </div>

        <!-- 其他操作 -->
        <div class="mt-6 text-center space-x-4">
          <button
            @click="viewOrder"
            class="text-sm text-gray-600 hover:text-gray-900"
          >
            查看订单详情
          </button>
          <span class="text-gray-300">|</span>
          <button
            @click="contactSupport"
            class="text-sm text-gray-600 hover:text-gray-900"
          >
            联系客服
          </button>
          <span class="text-gray-300">|</span>
          <button
            @click="backToHome"
            class="text-sm text-gray-600 hover:text-gray-900"
          >
            返回首页
          </button>
        </div>

        <!-- 温馨提示 -->
        <div class="mt-8 bg-blue-50 border border-blue-200 rounded-lg p-4">
          <div class="flex items-start">
            <svg class="flex-shrink-0 h-5 w-5 text-blue-400 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
              <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clip-rule="evenodd" />
            </svg>
            <div class="ml-3">
              <h3 class="text-sm font-medium text-blue-800">温馨提示</h3>
              <div class="mt-1 text-sm text-blue-700">
                <ul class="list-disc list-inside space-y-1">
                  <li>订单将为您保留30分钟，请及时完成支付</li>
                  <li>如需帮助，可通过在线客服或电话400-XXX-XXXX联系我们</li>
                  <li>支付失败不会产生任何费用，请放心重试</li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { paymentApi, type Payment, PaymentMethod } from '@/api/payment'
import { useNotification } from '@/composables/useNotification'
import { paymentUtils } from '@/api/payment'

// 组合式API
const route = useRoute()
const router = useRouter()
const { success, error } = useNotification()

// 响应式数据
const payment = ref<Payment | null>(null)
const failureReason = ref('')
const errorCode = ref('')
const loading = ref(false)

// 方法
const loadPaymentInfo = async () => {
  try {
    loading.value = true
    
    const paymentId = route.query.paymentId as string
    const orderId = route.query.orderId as string
    const reason = route.query.reason as string
    const code = route.query.errorCode as string

    if (paymentId) {
      const response = await paymentApi.getById(parseInt(paymentId))
      payment.value = response.data
    }

    failureReason.value = reason || '支付过程中发生未知错误'
    errorCode.value = code || ''

  } catch (err: any) {
    console.error('加载支付信息失败:', err)
    error('加载失败', '无法获取支付信息')
  } finally {
    loading.value = false
  }
}

const retryPayment = () => {
  if (payment.value) {
    router.push(`/payment/${payment.value.orderId}`)
  } else {
    const orderId = route.query.orderId as string
    if (orderId) {
      router.push(`/payment/${orderId}`)
    } else {
      router.push('/orders')
    }
  }
}

const changePaymentMethod = () => {
  if (payment.value) {
    router.push(`/payment/${payment.value.orderId}?changeMethod=true`)
  } else {
    retryPayment()
  }
}

const viewOrder = () => {
  if (payment.value) {
    router.push(`/orders/${payment.value.orderId}`)
  } else {
    const orderId = route.query.orderId as string
    if (orderId) {
      router.push(`/orders/${orderId}`)
    } else {
      router.push('/orders')
    }
  }
}

const contactSupport = () => {
  // 这里可以打开客服聊天窗口或跳转到客服页面
  window.open('/support', '_blank')
}

const backToHome = () => {
  router.push('/')
}

const copyErrorCode = async () => {
  if (!errorCode.value) return
  
  try {
    await navigator.clipboard.writeText(errorCode.value)
    success('复制成功', '错误代码已复制到剪贴板')
  } catch (err) {
    // 降级处理
    const textArea = document.createElement('textarea')
    textArea.value = errorCode.value
    document.body.appendChild(textArea)
    textArea.select()
    document.execCommand('copy')
    document.body.removeChild(textArea)
    success('复制成功', '错误代码已复制到剪贴板')
  }
}

const getPaymentMethodName = (method: PaymentMethod): string => {
  return paymentUtils.getPaymentMethodName(method)
}

const formatDate = (dateString: string): string => {
  return new Date(dateString).toLocaleString('zh-CN')
}

// 生命周期
onMounted(() => {
  loadPaymentInfo()
})
</script>

<style scoped>
.payment-failure-page {
  min-height: calc(100vh - 200px);
  background-color: #f9fafb;
}
</style>