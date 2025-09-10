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
          <div class="mx-auto flex-shrink-0 flex items-center justify-center h-12 w-12 rounded-full bg-red-100 sm:mx-0 sm:h-10 sm:w-10">
            <svg class="h-6 w-6 text-red-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.888-.833-2.598 0L3.732 16.5c-.77.833.192 2.5 1.732 2.5z" />
            </svg>
          </div>
          <div class="mt-3 text-center sm:mt-0 sm:ml-4 sm:text-left flex-1">
            <h3 class="text-lg leading-6 font-medium text-gray-900" id="modal-title">
              确认取消订单
            </h3>
            <div class="mt-2">
              <p class="text-sm text-gray-500">
                您确定要取消订单 #{{ orderNumber }} 吗？取消后无法恢复，请谨慎操作。
              </p>
            </div>
          </div>
        </div>

        <!-- 取消原因选择 -->
        <div class="mt-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">
            请选择取消原因
          </label>
          <select 
            v-model="selectedReason" 
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
            required
          >
            <option value="">请选择取消原因</option>
            <option value="change_mind">不想要了</option>
            <option value="price_issue">价格问题</option>
            <option value="shipping_issue">配送问题</option>
            <option value="product_issue">商品问题</option>
            <option value="payment_issue">支付问题</option>
            <option value="other">其他原因</option>
          </select>
        </div>

        <!-- 自定义原因输入 -->
        <div v-if="selectedReason === 'other'" class="mt-3">
          <label class="block text-sm font-medium text-gray-700 mb-2">
            请详细说明
          </label>
          <textarea
            v-model="customReason"
            rows="3"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
            placeholder="请输入取消原因..."
          ></textarea>
        </div>

        <!-- 操作按钮 -->
        <div class="mt-5 sm:mt-4 sm:flex sm:flex-row-reverse">
          <button
            @click="handleConfirm"
            :disabled="!canConfirm || loading"
            class="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-red-600 text-base font-medium text-white hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 sm:ml-3 sm:w-auto sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
          >
            <svg v-if="loading" class="animate-spin -ml-1 mr-3 h-5 w-5 text-white" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            {{ loading ? '处理中...' : '确认取消' }}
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
import { ref, computed, watch } from 'vue'

// Props
interface Props {
  orderId: number | null
  orderNumber?: string
}

const props = withDefaults(defineProps<Props>(), {
  orderNumber: ''
})

// Emits
interface Emits {
  (e: 'close'): void
  (e: 'confirm', reason: string): void
}

const emit = defineEmits<Emits>()

// 响应式数据
const visible = ref(true)
const loading = ref(false)
const selectedReason = ref('')
const customReason = ref('')

// 预定义的取消原因映射
const reasonMap: Record<string, string> = {
  change_mind: '不想要了',
  price_issue: '价格问题',
  shipping_issue: '配送问题',
  product_issue: '商品问题',
  payment_issue: '支付问题',
  other: '其他原因'
}

// 计算属性
const canConfirm = computed(() => {
  if (!selectedReason.value) return false
  if (selectedReason.value === 'other' && !customReason.value.trim()) return false
  return true
})

// 监听 props 变化
watch(() => props.orderId, (newVal) => {
  if (newVal) {
    visible.value = true
    // 重置表单
    selectedReason.value = ''
    customReason.value = ''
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
    
    // 构建取消原因
    const reason = selectedReason.value === 'other' 
      ? customReason.value.trim()
      : reasonMap[selectedReason.value]
    
    // 触发确认事件
    emit('confirm', reason)
    
  } catch (error) {
    console.error('取消订单失败:', error)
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