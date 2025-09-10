<template>
  <div
    v-if="show"
    class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50"
    @click.self="handleClose"
  >
    <div class="relative top-20 mx-auto p-5 border w-11/12 md:w-3/4 lg:w-1/2 xl:w-2/5 shadow-lg rounded-md bg-white">
      <!-- 模态框头部 -->
      <div class="flex items-center justify-between border-b border-gray-200 pb-4 mb-4">
        <h3 class="text-lg font-medium text-gray-900">
          {{ getModalTitle() }}
        </h3>
        <button
          @click="handleClose"
          class="text-gray-400 hover:text-gray-600"
        >
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>

      <!-- 支付处理中状态 -->
      <div v-if="status === 'processing'" class="text-center py-8">
        <div class="animate-spin rounded-full h-16 w-16 border-b-2 border-indigo-600 mx-auto mb-4"></div>
        <h4 class="text-lg font-medium text-gray-900 mb-2">正在处理支付</h4>
        <p class="text-gray-600 mb-6">请不要关闭此窗口，支付处理中...</p>
        
        <!-- 支付信息 -->
        <div v-if="paymentData" class="bg-gray-50 rounded-lg p-4 text-left">
          <div class="grid grid-cols-2 gap-4 text-sm">
            <div>
              <span class="text-gray-500">支付金额：</span>
              <span class="font-medium">¥{{ paymentData.amount?.toFixed(2) }}</span>
            </div>
            <div>
              <span class="text-gray-500">支付方式：</span>
              <span class="font-medium">{{ getPaymentMethodName() }}</span>
            </div>
          </div>
        </div>

        <!-- 取消支付按钮 -->
        <div class="mt-6">
          <button
            @click="handleCancel"
            class="px-4 py-2 text-sm text-gray-600 hover:text-gray-800"
          >
            取消支付
          </button>
        </div>
      </div>

      <!-- 二维码支付 -->
      <div v-else-if="status === 'qr_code' && paymentData?.qrCode" class="text-center py-6">
        <h4 class="text-lg font-medium text-gray-900 mb-4">扫码支付</h4>
        
        <!-- 二维码显示区域 -->
        <div class="bg-white border-2 border-gray-200 rounded-lg p-4 inline-block mb-4">
          <div class="w-48 h-48 mx-auto flex items-center justify-center">
            <img
              v-if="qrCodeImage"
              :src="qrCodeImage"
              alt="支付二维码"
              class="w-full h-full object-contain"
            >
            <div v-else class="text-gray-400">
              <svg class="w-24 h-24 mx-auto mb-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v1m6 11h2m-6 0h-2v4m0-11v3m0 0h.01M12 12h4.01M16 20h4M4 12h4m12 0h.01M5 8h2a1 1 0 001-1V5a1 1 0 00-1-1H5a1 1 0 00-1 1v2a1 1 0 001 1zm12 0h2a1 1 0 001-1V5a1 1 0 00-1-1h-2a1 1 0 00-1 1v2a1 1 0 001 1zM5 20h2a1 1 0 001-1v-2a1 1 0 00-1-1H5a1 1 0 00-1 1v2a1 1 0 001 1z" />
              </svg>
              <p class="text-sm">生成二维码中...</p>
            </div>
          </div>
        </div>

        <div class="space-y-3 text-sm text-gray-600">
          <p>使用手机{{ getPaymentAppName() }}扫描上方二维码完成支付</p>
          <p class="font-medium text-gray-900">支付金额：¥{{ paymentData.amount?.toFixed(2) }}</p>
        </div>

        <!-- 支付状态检查 -->
        <div class="mt-6 space-y-3">
          <div class="flex items-center justify-center space-x-2 text-sm text-gray-500">
            <div class="animate-pulse w-2 h-2 bg-green-500 rounded-full"></div>
            <span>正在等待支付确认...</span>
          </div>
          
          <div class="flex space-x-4">
            <button
              @click="refreshPaymentStatus"
              class="flex-1 bg-gray-100 text-gray-700 py-2 px-4 rounded-md hover:bg-gray-200"
            >
              刷新状态
            </button>
            <button
              @click="handleCancel"
              class="flex-1 bg-gray-100 text-gray-700 py-2 px-4 rounded-md hover:bg-gray-200"
            >
              取消支付
            </button>
          </div>
        </div>
      </div>

      <!-- 支付成功 -->
      <div v-else-if="status === 'success'" class="text-center py-8">
        <div class="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-green-100 mb-4">
          <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
          </svg>
        </div>
        <h4 class="text-lg font-medium text-gray-900 mb-2">支付成功</h4>
        <p class="text-gray-600 mb-6">您的支付已成功完成</p>
        
        <div v-if="paymentResult" class="bg-green-50 rounded-lg p-4 text-left mb-6">
          <div class="grid grid-cols-2 gap-4 text-sm">
            <div>
              <span class="text-gray-500">交易号：</span>
              <span class="font-mono">{{ paymentResult.transactionId }}</span>
            </div>
            <div>
              <span class="text-gray-500">支付时间：</span>
              <span>{{ formatDate(paymentResult.paidAt) }}</span>
            </div>
          </div>
        </div>

        <button
          @click="handleSuccess"
          class="w-full bg-green-600 text-white py-3 px-4 rounded-md font-medium hover:bg-green-700"
        >
          确认
        </button>
      </div>

      <!-- 支付失败 -->
      <div v-else-if="status === 'failure'" class="text-center py-8">
        <div class="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-red-100 mb-4">
          <svg class="h-8 w-8 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </div>
        <h4 class="text-lg font-medium text-gray-900 mb-2">支付失败</h4>
        <p class="text-gray-600 mb-6">{{ failureMessage || '支付过程中发生错误' }}</p>
        
        <div class="flex space-x-4">
          <button
            @click="handleRetry"
            class="flex-1 bg-indigo-600 text-white py-3 px-4 rounded-md font-medium hover:bg-indigo-700"
          >
            重试
          </button>
          <button
            @click="handleClose"
            class="flex-1 bg-gray-300 text-gray-700 py-3 px-4 rounded-md font-medium hover:bg-gray-400"
          >
            取消
          </button>
        </div>
      </div>

      <!-- 第三方页面跳转 -->
      <div v-else-if="status === 'redirect'" class="text-center py-8">
        <div class="animate-pulse">
          <div class="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-blue-100 mb-4">
            <svg class="h-8 w-8 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7l5 5m0 0l-5 5m5-5H6" />
            </svg>
          </div>
        </div>
        <h4 class="text-lg font-medium text-gray-900 mb-2">正在跳转到支付页面</h4>
        <p class="text-gray-600 mb-6">请稍候，即将跳转到{{ getPaymentProviderName() }}完成支付</p>
        
        <div class="text-sm text-gray-500">
          <p>如果页面没有自动跳转，请点击下方按钮</p>
        </div>
        
        <div class="mt-6">
          <button
            v-if="paymentData?.paymentUrl"
            @click="redirectToPayment"
            class="bg-indigo-600 text-white py-3 px-6 rounded-md font-medium hover:bg-indigo-700 mr-4"
          >
            手动跳转
          </button>
          <button
            @click="handleCancel"
            class="bg-gray-300 text-gray-700 py-3 px-6 rounded-md font-medium hover:bg-gray-400"
          >
            取消支付
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { paymentApi, type PaymentInitResponse, type Payment, PaymentMethod } from '@/api/payment'
import { paymentUtils } from '@/api/payment'

// Props
interface Props {
  show: boolean
  paymentData: PaymentInitResponse | null
}

const props = defineProps<Props>()

// Emits
const emit = defineEmits<{
  close: []
  success: [result: any]
  failure: [error: any]
}>()

// 响应式数据
const status = ref<'processing' | 'qr_code' | 'redirect' | 'success' | 'failure'>('processing')
const qrCodeImage = ref('')
const paymentResult = ref<any>(null)
const failureMessage = ref('')
const statusCheckTimer = ref<NodeJS.Timeout | null>(null)

// 计算属性
const paymentMethod = computed(() => {
  return props.paymentData?.paymentMethod
})

// 方法
const getModalTitle = (): string => {
  switch (status.value) {
    case 'processing':
      return '支付处理中'
    case 'qr_code':
      return '扫码支付'
    case 'redirect':
      return '跳转支付'
    case 'success':
      return '支付成功'
    case 'failure':
      return '支付失败'
    default:
      return '支付'
  }
}

const getPaymentMethodName = (): string => {
  if (!paymentMethod.value) return ''
  return paymentUtils.getPaymentMethodName(paymentMethod.value)
}

const getPaymentAppName = (): string => {
  if (!paymentMethod.value) return ''
  
  switch (paymentMethod.value) {
    case PaymentMethod.ALIPAY:
    case PaymentMethod.ALIPAY_WAP:
      return '支付宝'
    case PaymentMethod.WECHAT_PAY:
    case PaymentMethod.WECHAT_JSAPI:
      return '微信'
    default:
      return '相应的支付应用'
  }
}

const getPaymentProviderName = (): string => {
  if (!paymentMethod.value) return ''
  
  switch (paymentMethod.value) {
    case PaymentMethod.STRIPE_CARD:
    case PaymentMethod.APPLE_PAY:
    case PaymentMethod.GOOGLE_PAY:
      return 'Stripe'
    case PaymentMethod.PAYPAL:
      return 'PayPal'
    default:
      return '第三方支付平台'
  }
}

const handleClose = () => {
  stopStatusCheck()
  emit('close')
}

const handleSuccess = () => {
  stopStatusCheck()
  emit('success', paymentResult.value)
}

const handleFailure = (error: any) => {
  stopStatusCheck()
  emit('failure', error)
}

const handleRetry = () => {
  status.value = 'processing'
  initializePayment()
}

const handleCancel = () => {
  handleClose()
}

const redirectToPayment = () => {
  if (props.paymentData?.paymentUrl) {
    window.location.href = props.paymentData.paymentUrl
  }
}

const initializePayment = () => {
  if (!props.paymentData) return

  // 根据支付数据类型设置状态
  if (props.paymentData.qrCode) {
    status.value = 'qr_code'
    generateQRCode(props.paymentData.qrCode)
    startStatusCheck()
  } else if (props.paymentData.paymentUrl) {
    status.value = 'redirect'
    // 自动跳转
    setTimeout(() => {
      redirectToPayment()
    }, 2000)
  } else {
    // 其他类型的支付处理
    status.value = 'processing'
    startStatusCheck()
  }
}

const generateQRCode = async (qrData: string) => {
  try {
    // 这里可以使用第三方库生成二维码，或者调用后端接口
    // 简化实现：假设后端返回的就是二维码图片URL
    if (qrData.startsWith('http')) {
      qrCodeImage.value = qrData
    } else {
      // 生成二维码图片（这里需要集成二维码生成库，如 qrcode.js）
      qrCodeImage.value = await generateQRCodeImage(qrData)
    }
  } catch (error) {
    console.error('生成二维码失败:', error)
  }
}

const generateQRCodeImage = async (data: string): Promise<string> => {
  // 这里应该使用二维码生成库
  // 简化实现：返回占位符
  return `data:image/svg+xml;base64,${btoa(`
    <svg width="200" height="200" xmlns="http://www.w3.org/2000/svg">
      <rect width="200" height="200" fill="white"/>
      <text x="100" y="100" text-anchor="middle" fill="black">二维码</text>
    </svg>
  `)}`
}

const startStatusCheck = () => {
  if (!props.paymentData?.paymentId) return

  statusCheckTimer.value = setInterval(async () => {
    await checkPaymentStatus()
  }, 3000) // 每3秒检查一次
}

const stopStatusCheck = () => {
  if (statusCheckTimer.value) {
    clearInterval(statusCheckTimer.value)
    statusCheckTimer.value = null
  }
}

const checkPaymentStatus = async () => {
  if (!props.paymentData?.paymentId) return

  try {
    const response = await paymentApi.getById(props.paymentData.paymentId)
    const payment = response.data

    switch (payment.status) {
      case 'SUCCEEDED':
        status.value = 'success'
        paymentResult.value = {
          transactionId: payment.transactionId,
          paidAt: payment.paidAt || new Date().toISOString()
        }
        stopStatusCheck()
        break

      case 'FAILED':
      case 'CANCELLED':
        status.value = 'failure'
        failureMessage.value = payment.failureReason || '支付失败'
        stopStatusCheck()
        break

      case 'PROCESSING':
      case 'PENDING':
        // 继续等待
        break

      default:
        console.log('未知支付状态:', payment.status)
        break
    }
  } catch (error) {
    console.error('检查支付状态失败:', error)
  }
}

const refreshPaymentStatus = () => {
  checkPaymentStatus()
}

const formatDate = (dateString: string): string => {
  return new Date(dateString).toLocaleString('zh-CN')
}

// 监听器
watch(() => props.show, (newShow) => {
  if (newShow && props.paymentData) {
    initializePayment()
  } else if (!newShow) {
    stopStatusCheck()
  }
})

// 生命周期
onMounted(() => {
  if (props.show && props.paymentData) {
    initializePayment()
  }
})

onUnmounted(() => {
  stopStatusCheck()
})
</script>

<style scoped>
.animate-pulse {
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: .5;
  }
}
</style>