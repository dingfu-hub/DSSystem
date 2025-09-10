<template>
  <div v-if="visible" class="fixed inset-0 z-50 overflow-y-auto" aria-labelledby="modal-title" role="dialog" aria-modal="true">
    <!-- 背景遮罩 -->
    <div class="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
      <div class="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" @click="handleClose"></div>

      <!-- 居中显示模态框 -->
      <span class="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
      
      <div class="relative inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
        <!-- 图标和标题 -->
        <div class="sm:flex sm:items-start">
          <div class="mx-auto flex-shrink-0 flex items-center justify-center h-12 w-12 rounded-full bg-orange-100 sm:mx-0 sm:h-10 sm:w-10">
            <svg class="h-6 w-6 text-orange-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1" />
            </svg>
          </div>
          <div class="mt-3 text-center sm:mt-0 sm:ml-4 sm:text-left flex-1">
            <h3 class="text-lg leading-6 font-medium text-gray-900" id="modal-title">
              申请退款
            </h3>
            <div class="mt-2">
              <p class="text-sm text-gray-500">
                订单 #{{ orderNumber }}，请填写退款信息。我们将在3-5个工作日内处理您的申请。
              </p>
            </div>
          </div>
        </div>

        <!-- 订单信息 -->
        <div class="mt-4 p-3 bg-gray-50 rounded-lg">
          <div class="text-sm text-gray-600">
            <div class="flex justify-between mb-1">
              <span>订单总额：</span>
              <span class="font-medium">¥{{ orderAmount?.toFixed(2) }}</span>
            </div>
            <div class="flex justify-between">
              <span>可退款金额：</span>
              <span class="font-medium text-green-600">¥{{ maxRefundAmount?.toFixed(2) }}</span>
            </div>
          </div>
        </div>

        <!-- 退款金额 -->
        <div class="mt-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">
            退款金额 <span class="text-red-500">*</span>
          </label>
          <div class="relative">
            <span class="absolute left-3 top-2 text-gray-500">¥</span>
            <input
              v-model.number="refundAmount"
              type="number"
              step="0.01"
              :max="maxRefundAmount"
              class="w-full pl-8 pr-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500"
              placeholder="请输入退款金额"
              required
            />
          </div>
          <p class="mt-1 text-xs text-gray-500">
            最大可退款金额：¥{{ maxRefundAmount?.toFixed(2) }}
          </p>
        </div>

        <!-- 退款原因 -->
        <div class="mt-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">
            退款原因 <span class="text-red-500">*</span>
          </label>
          <select 
            v-model="selectedReason" 
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500"
            required
          >
            <option value="">请选择退款原因</option>
            <option value="quality_issue">商品质量问题</option>
            <option value="not_as_described">与描述不符</option>
            <option value="wrong_item">发错商品</option>
            <option value="damaged_shipping">运输损坏</option>
            <option value="size_issue">尺寸问题</option>
            <option value="change_mind">不喜欢/不需要了</option>
            <option value="delayed_shipping">发货延迟</option>
            <option value="other">其他原因</option>
          </select>
        </div>

        <!-- 详细说明 -->
        <div class="mt-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">
            详细说明 {{ selectedReason === 'other' ? '*' : '' }}
          </label>
          <textarea
            v-model="refundDescription"
            rows="4"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500"
            placeholder="请详细描述退款原因，有助于我们更快处理您的申请..."
            :required="selectedReason === 'other'"
          ></textarea>
        </div>

        <!-- 退款方式 -->
        <div class="mt-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">
            退款方式
          </label>
          <div class="space-y-2">
            <label class="flex items-center">
              <input
                v-model="refundMethod"
                type="radio"
                value="original"
                class="mr-2 text-orange-600 focus:ring-orange-500"
              />
              <span class="text-sm text-gray-700">退回原支付方式</span>
            </label>
            <label class="flex items-center">
              <input
                v-model="refundMethod"
                type="radio"
                value="bank"
                class="mr-2 text-orange-600 focus:ring-orange-500"
              />
              <span class="text-sm text-gray-700">银行转账</span>
            </label>
            <label class="flex items-center">
              <input
                v-model="refundMethod"
                type="radio"
                value="alipay"
                class="mr-2 text-orange-600 focus:ring-orange-500"
              />
              <span class="text-sm text-gray-700">支付宝</span>
            </label>
          </div>
        </div>

        <!-- 银行账号信息（仅银行转账时显示） -->
        <div v-if="refundMethod === 'bank'" class="mt-4 space-y-3">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              收款人姓名 <span class="text-red-500">*</span>
            </label>
            <input
              v-model="bankInfo.accountName"
              type="text"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500"
              placeholder="请输入收款人姓名"
              required
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              银行卡号 <span class="text-red-500">*</span>
            </label>
            <input
              v-model="bankInfo.accountNumber"
              type="text"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500"
              placeholder="请输入银行卡号"
              required
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              开户银行 <span class="text-red-500">*</span>
            </label>
            <input
              v-model="bankInfo.bankName"
              type="text"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500"
              placeholder="请输入开户银行"
              required
            />
          </div>
        </div>

        <!-- 支付宝账号信息（仅支付宝时显示） -->
        <div v-if="refundMethod === 'alipay'" class="mt-4">
          <label class="block text-sm font-medium text-gray-700 mb-1">
            支付宝账号 <span class="text-red-500">*</span>
          </label>
          <input
            v-model="alipayAccount"
            type="text"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500"
            placeholder="请输入支付宝账号"
            required
          />
        </div>

        <!-- 操作按钮 -->
        <div class="mt-6 sm:flex sm:flex-row-reverse">
          <button
            @click="handleConfirm"
            :disabled="!canConfirm || loading"
            class="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-orange-600 text-base font-medium text-white hover:bg-orange-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-orange-500 sm:ml-3 sm:w-auto sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
          >
            <svg v-if="loading" class="animate-spin -ml-1 mr-3 h-5 w-5 text-white" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            {{ loading ? '提交中...' : '提交申请' }}
          </button>
          <button
            @click="handleClose"
            :disabled="loading"
            class="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:mt-0 sm:w-auto sm:text-sm disabled:opacity-50"
          >
            取消
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, reactive } from 'vue'

// Props
interface Props {
  orderId: number | null
  orderNumber?: string
  orderAmount?: number
  maxRefundAmount?: number
}

const props = withDefaults(defineProps<Props>(), {
  orderNumber: '',
  orderAmount: 0,
  maxRefundAmount: 0
})

// Emits
interface Emits {
  (e: 'close'): void
  (e: 'confirm', data: RefundFormData): void
}

const emit = defineEmits<Emits>()

// 退款表单数据类型
interface RefundFormData {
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
}

// 响应式数据
const visible = ref(true)
const loading = ref(false)
const refundAmount = ref<number>()
const selectedReason = ref('')
const refundDescription = ref('')
const refundMethod = ref('original')
const alipayAccount = ref('')

// 银行信息
const bankInfo = reactive({
  accountName: '',
  accountNumber: '',
  bankName: ''
})

// 预定义的退款原因映射
const reasonMap: Record<string, string> = {
  quality_issue: '商品质量问题',
  not_as_described: '与描述不符',
  wrong_item: '发错商品',
  damaged_shipping: '运输损坏',
  size_issue: '尺寸问题',
  change_mind: '不喜欢/不需要了',
  delayed_shipping: '发货延迟',
  other: '其他原因'
}

// 计算属性
const canConfirm = computed(() => {
  // 基本字段验证
  if (!refundAmount.value || !selectedReason.value) return false
  
  // 退款金额验证
  if (refundAmount.value <= 0 || refundAmount.value > props.maxRefundAmount) return false
  
  // 其他原因必须填写描述
  if (selectedReason.value === 'other' && !refundDescription.value.trim()) return false
  
  // 银行转账必须填写银行信息
  if (refundMethod.value === 'bank') {
    if (!bankInfo.accountName.trim() || !bankInfo.accountNumber.trim() || !bankInfo.bankName.trim()) {
      return false
    }
  }
  
  // 支付宝必须填写账号
  if (refundMethod.value === 'alipay' && !alipayAccount.value.trim()) return false
  
  return true
})

// 监听 props 变化
watch(() => props.orderId, (newVal) => {
  if (newVal) {
    visible.value = true
    // 重置表单
    refundAmount.value = props.maxRefundAmount || 0
    selectedReason.value = ''
    refundDescription.value = ''
    refundMethod.value = 'original'
    alipayAccount.value = ''
    Object.assign(bankInfo, {
      accountName: '',
      accountNumber: '',
      bankName: ''
    })
  }
})

// 方法
const handleClose = () => {
  if (loading.value) return
  visible.value = false
  emit('close')
}

const handleConfirm = async () => {
  if (!canConfirm.value || loading.value) return
  
  try {
    loading.value = true
    
    // 构建退款申请数据
    const formData: RefundFormData = {
      amount: refundAmount.value!,
      reason: selectedReason.value === 'other' 
        ? refundDescription.value.trim()
        : reasonMap[selectedReason.value],
      description: refundDescription.value.trim(),
      method: refundMethod.value
    }
    
    // 根据退款方式添加额外信息
    if (refundMethod.value === 'bank') {
      formData.bankInfo = { ...bankInfo }
    } else if (refundMethod.value === 'alipay') {
      formData.alipayAccount = alipayAccount.value.trim()
    }
    
    // 触发确认事件
    emit('confirm', formData)
    
  } catch (error) {
    console.error('提交退款申请失败:', error)
  } finally {
    loading.value = false
  }
}

// 键盘事件监听
const handleKeydown = (event: KeyboardEvent) => {
  if (event.key === 'Escape') {
    handleClose()
  }
}

// 组件挂载时添加键盘监听
import { onMounted, onUnmounted } from 'vue'

onMounted(() => {
  document.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
})
</script>

<style scoped>
/* 进入和离开动画 */
.modal-enter-active, .modal-leave-active {
  transition: opacity 0.3s ease;
}

.modal-enter-from, .modal-leave-to {
  opacity: 0;
}

.modal-enter-active .modal-content,
.modal-leave-active .modal-content {
  transition: transform 0.3s ease;
}

.modal-enter-from .modal-content,
.modal-leave-to .modal-content {
  transform: translateY(-50px) scale(0.95);
}
</style>