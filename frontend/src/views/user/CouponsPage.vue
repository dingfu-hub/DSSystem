<template>
  <div class="coupons-page min-h-screen bg-gray-50">
    <!-- 页面标题 -->
    <div class="bg-white shadow-sm border-b">
      <div class="container mx-auto px-4 py-6">
        <h1 class="text-2xl font-bold text-gray-900">我的优惠券</h1>
        <p class="mt-1 text-sm text-gray-600">查看和管理您的优惠券</p>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="container mx-auto px-4 py-8">
      <!-- 标签导航 -->
      <div class="mb-6">
        <nav class="flex space-x-8" aria-label="Tabs">
          <button
            v-for="tab in tabs"
            :key="tab.value"
            @click="activeTab = tab.value"
            :class="[
              'whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm transition-colors',
              activeTab === tab.value
                ? 'border-orange-500 text-orange-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            ]"
          >
            {{ tab.label }}
            <span v-if="tab.count > 0" class="ml-1 bg-gray-100 text-gray-900 py-0.5 px-2 rounded-full text-xs">
              {{ tab.count }}
            </span>
          </button>
        </nav>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-16">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-orange-600"></div>
      </div>

      <!-- 空状态 -->
      <div v-else-if="coupons.length === 0" class="text-center py-16">
        <svg class="mx-auto h-24 w-24 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 14l6-6m-5.5.5h.01m4.99 5h.01M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16l3.5-2 3.5 2 3.5-2 3.5 2zM10 8.5a.5.5 0 11-1 0 .5.5 0 011 0zm5 5a.5.5 0 11-1 0 .5.5 0 011 0z" />
        </svg>
        <h3 class="text-lg font-medium text-gray-900 mb-2">
          {{ activeTab === 'available' ? '暂无可用优惠券' : 
             activeTab === 'used' ? '暂无已使用优惠券' : '暂无过期优惠券' }}
        </h3>
        <p class="text-gray-500 mb-6">
          {{ activeTab === 'available' ? '快去领取优惠券吧' : '相关优惠券会显示在这里' }}
        </p>
        <router-link
          v-if="activeTab === 'available'"
          to="/coupons"
          class="inline-flex items-center px-6 py-3 border border-transparent text-base font-medium rounded-md text-white bg-orange-600 hover:bg-orange-700"
        >
          去领取优惠券
        </router-link>
      </div>

      <!-- 优惠券列表 -->
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div
          v-for="coupon in coupons"
          :key="coupon.id"
          :class="[
            'relative bg-white rounded-lg shadow-sm border overflow-hidden transition-all duration-200',
            getCouponCardClass(coupon)
          ]"
        >
          <!-- 优惠券背景装饰 -->
          <div class="absolute top-0 right-0 w-16 h-16 overflow-hidden">
            <div :class="[
              'absolute top-2 right-2 w-8 h-8 rounded-full opacity-10',
              getCouponColorClass(coupon.type)
            ]"></div>
          </div>
          
          <!-- 折叠边效果 -->
          <div class="absolute left-0 top-1/2 transform -translate-y-1/2 w-4 h-8 bg-gray-50 rounded-r-full"></div>
          <div class="absolute right-0 top-1/2 transform -translate-y-1/2 w-4 h-8 bg-gray-50 rounded-l-full"></div>

          <div class="p-6">
            <!-- 优惠券类型标签 -->
            <div class="flex items-center justify-between mb-4">
              <span :class="[
                'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium',
                getCouponTypeBadgeClass(coupon.type)
              ]">
                {{ getCouponTypeText(coupon.type) }}
              </span>
              <span v-if="coupon.status === 'EXPIRED'" class="text-xs text-red-500 font-medium">
                已过期
              </span>
              <span v-else-if="coupon.status === 'USED'" class="text-xs text-gray-500 font-medium">
                已使用
              </span>
            </div>

            <!-- 优惠券金额/折扣 -->
            <div class="mb-4">
              <div v-if="coupon.type === 'AMOUNT'" class="flex items-baseline">
                <span class="text-3xl font-bold text-orange-600">¥{{ coupon.discountAmount }}</span>
                <span class="ml-1 text-sm text-gray-600">优惠券</span>
              </div>
              <div v-else-if="coupon.type === 'PERCENTAGE'" class="flex items-baseline">
                <span class="text-3xl font-bold text-orange-600">{{ coupon.discountPercentage }}%</span>
                <span class="ml-1 text-sm text-gray-600">折扣</span>
              </div>
              <div v-else class="flex items-baseline">
                <span class="text-2xl font-bold text-orange-600">免邮</span>
                <span class="ml-1 text-sm text-gray-600">券</span>
              </div>
            </div>

            <!-- 优惠券名称 -->
            <h3 class="text-lg font-medium text-gray-900 mb-2 line-clamp-2">
              {{ coupon.name }}
            </h3>

            <!-- 使用条件 -->
            <div class="text-sm text-gray-600 mb-4">
              <div v-if="coupon.minOrderAmount > 0" class="mb-1">
                满¥{{ coupon.minOrderAmount }}可用
              </div>
              <div v-if="coupon.maxDiscountAmount && coupon.type === 'PERCENTAGE'" class="mb-1">
                最高优惠¥{{ coupon.maxDiscountAmount }}
              </div>
              <div v-if="coupon.applicableCategories && coupon.applicableCategories.length > 0" class="mb-1">
                适用分类: {{ coupon.applicableCategories.join(', ') }}
              </div>
            </div>

            <!-- 有效期 -->
            <div class="flex items-center text-sm text-gray-500 mb-4">
              <i class="fas fa-clock mr-1"></i>
              <span>
                {{ formatDateRange(coupon.validFrom, coupon.validTo) }}
              </span>
            </div>

            <!-- 使用记录（仅已使用状态） -->
            <div v-if="coupon.status === 'USED' && coupon.usedAt" class="text-sm text-gray-500 mb-4">
              <div class="flex items-center">
                <i class="fas fa-check-circle mr-1"></i>
                <span>{{ formatDateTime(coupon.usedAt) }} 已使用</span>
              </div>
              <div v-if="coupon.orderNumber" class="ml-4 text-xs">
                订单号: {{ coupon.orderNumber }}
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="flex space-x-2">
              <button
                v-if="coupon.status === 'AVAILABLE'"
                @click="useCoupon(coupon)"
                class="flex-1 px-4 py-2 bg-orange-600 text-white text-sm font-medium rounded-md hover:bg-orange-700 transition-colors"
              >
                立即使用
              </button>
              
              <button
                v-if="coupon.status === 'AVAILABLE'"
                @click="copyCouponCode(coupon.code)"
                class="px-4 py-2 border border-gray-300 text-gray-700 text-sm font-medium rounded-md hover:bg-gray-50 transition-colors"
              >
                <i class="fas fa-copy mr-1"></i>
                复制
              </button>

              <button
                v-if="coupon.status === 'USED' && coupon.orderNumber"
                @click="viewOrder(coupon.orderNumber)"
                class="flex-1 px-4 py-2 border border-gray-300 text-gray-700 text-sm font-medium rounded-md hover:bg-gray-50 transition-colors"
              >
                查看订单
              </button>
            </div>
          </div>

          <!-- 过期遮罩 -->
          <div
            v-if="coupon.status === 'EXPIRED' || coupon.status === 'USED'"
            class="absolute inset-0 bg-gray-900 bg-opacity-20 flex items-center justify-center"
          >
            <span class="text-white font-bold text-lg opacity-50">
              {{ coupon.status === 'EXPIRED' ? '已过期' : '已使用' }}
            </span>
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
              ? 'bg-orange-600 text-white' 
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
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { userCouponApi } from '@/api'
import { useNotification } from '@/composables/useNotification'

// 组合式API
const router = useRouter()
const { success, error } = useNotification()

// 设置页面标题
document.title = '我的优惠券 - 全球时尚'

// 响应式数据
const loading = ref(false)
const coupons = ref([])
const activeTab = ref('available')

// 分页信息
const pagination = ref({
  page: 0,
  size: 12,
  totalElements: 0,
  totalPages: 0
})

// 标签配置
const tabs = ref([
  { label: '可用', value: 'available', count: 0 },
  { label: '已使用', value: 'used', count: 0 },
  { label: '已过期', value: 'expired', count: 0 }
])

// 计算属性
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

// 加载优惠券列表
const loadCoupons = async () => {
  try {
    loading.value = true
    
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      status: activeTab.value.toUpperCase()
    }
    
    const response = await userCouponApi.getUserCoupons(params)
    const data = response.data.data
    
    coupons.value = data.content.map(item => ({
      id: item.id,
      name: item.coupon.name,
      code: item.coupon.code,
      type: item.coupon.type,
      discountAmount: item.coupon.discountAmount,
      discountPercentage: item.coupon.discountPercentage,
      minOrderAmount: item.coupon.minOrderAmount,
      maxDiscountAmount: item.coupon.maxDiscountAmount,
      validFrom: item.coupon.validFrom,
      validTo: item.coupon.validTo,
      status: item.status,
      usedAt: item.usedAt,
      orderNumber: item.orderNumber,
      applicableCategories: item.coupon.applicableCategories || []
    }))
    
    pagination.value = {
      page: data.page,
      size: data.size,
      totalElements: data.totalElements,
      totalPages: data.totalPages
    }
    
    // 更新标签计数
    await updateTabCounts()
    
  } catch (err) {
    console.error('加载优惠券列表失败:', err)
    error('加载失败', '无法获取优惠券列表')
  } finally {
    loading.value = false
  }
}

// 更新标签计数
const updateTabCounts = async () => {
  try {
    const counts = await Promise.all([
      userCouponApi.getCouponCount('AVAILABLE'),
      userCouponApi.getCouponCount('USED'),
      userCouponApi.getCouponCount('EXPIRED')
    ])
    
    tabs.value[0].count = counts[0].data.data || 0
    tabs.value[1].count = counts[1].data.data || 0
    tabs.value[2].count = counts[2].data.data || 0
  } catch (err) {
    console.error('更新标签计数失败:', err)
  }
}

// 分页处理
const goToPage = (page: number) => {
  pagination.value.page = page
  loadCoupons()
}

// 使用优惠券
const useCoupon = (coupon: any) => {
  // 跳转到购物车或商品页面，并携带优惠券代码
  router.push({
    path: '/cart',
    query: { coupon: coupon.code }
  })
}

// 复制优惠券代码
const copyCouponCode = async (code: string) => {
  try {
    await navigator.clipboard.writeText(code)
    success('复制成功', `优惠券代码 ${code} 已复制到剪贴板`)
  } catch (err) {
    // 降级处理
    const textArea = document.createElement('textarea')
    textArea.value = code
    document.body.appendChild(textArea)
    textArea.select()
    document.execCommand('copy')
    document.body.removeChild(textArea)
    success('复制成功', `优惠券代码 ${code} 已复制到剪贴板`)
  }
}

// 查看订单
const viewOrder = (orderNumber: string) => {
  // TODO: 根据订单号查找订单ID，然后跳转
  router.push(`/orders?orderNumber=${orderNumber}`)
}

// 获取优惠券卡片样式
const getCouponCardClass = (coupon: any) => {
  if (coupon.status === 'AVAILABLE') {
    return 'border-orange-200 hover:border-orange-300 hover:shadow-md'
  } else if (coupon.status === 'USED') {
    return 'border-gray-200 opacity-75'
  } else {
    return 'border-red-200 opacity-75'
  }
}

// 获取优惠券颜色类
const getCouponColorClass = (type: string) => {
  const colorMap = {
    'AMOUNT': 'bg-orange-500',
    'PERCENTAGE': 'bg-blue-500',
    'FREE_SHIPPING': 'bg-green-500'
  }
  return colorMap[type] || 'bg-gray-500'
}

// 获取优惠券类型标签样式
const getCouponTypeBadgeClass = (type: string) => {
  const classMap = {
    'AMOUNT': 'bg-orange-100 text-orange-800',
    'PERCENTAGE': 'bg-blue-100 text-blue-800',
    'FREE_SHIPPING': 'bg-green-100 text-green-800'
  }
  return classMap[type] || 'bg-gray-100 text-gray-800'
}

// 获取优惠券类型文本
const getCouponTypeText = (type: string) => {
  const textMap = {
    'AMOUNT': '满减券',
    'PERCENTAGE': '折扣券',
    'FREE_SHIPPING': '包邮券'
  }
  return textMap[type] || '优惠券'
}

// 格式化日期范围
const formatDateRange = (startDate: string, endDate: string) => {
  const start = new Date(startDate).toLocaleDateString('zh-CN')
  const end = new Date(endDate).toLocaleDateString('zh-CN')
  return `${start} - ${end}`
}

// 格式化日期时间
const formatDateTime = (dateString: string) => {
  return new Date(dateString).toLocaleString('zh-CN')
}

// 监听标签切换
watch(activeTab, () => {
  pagination.value.page = 0
  loadCoupons()
})

// 生命周期
onMounted(() => {
  loadCoupons()
})
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>