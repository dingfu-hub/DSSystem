<template>
  <div class="checkout-page">
    <div class="container mx-auto px-4 py-8">
      <!-- 页面标题和进度条 -->
      <div class="mb-8">
        <h1 class="text-3xl font-bold text-gray-900 mb-4">订单确认</h1>
        
        <!-- 订单流程步骤 -->
        <div class="flex items-center space-x-4 mb-6">
          <div class="flex items-center">
            <div class="flex items-center justify-center w-8 h-8 bg-green-500 text-white rounded-full text-sm font-medium">
              ✓
            </div>
            <span class="ml-2 text-sm text-gray-600">购物车</span>
          </div>
          <div class="flex-1 h-0.5 bg-green-500"></div>
          <div class="flex items-center">
            <div class="flex items-center justify-center w-8 h-8 bg-indigo-600 text-white rounded-full text-sm font-medium">
              2
            </div>
            <span class="ml-2 text-sm text-indigo-600 font-medium">确认订单</span>
          </div>
          <div class="flex-1 h-0.5 bg-gray-300"></div>
          <div class="flex items-center">
            <div class="flex items-center justify-center w-8 h-8 bg-gray-300 text-gray-500 rounded-full text-sm font-medium">
              3
            </div>
            <span class="ml-2 text-sm text-gray-500">支付</span>
          </div>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-16">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600"></div>
      </div>

      <!-- 主要内容 -->
      <div v-else class="lg:grid lg:grid-cols-12 lg:gap-x-12 xl:gap-x-16">
        <!-- 左侧：收货信息和支付方式 -->
        <div class="lg:col-span-7 space-y-6">
          <!-- 收货地址 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <div class="flex items-center justify-between mb-4">
              <h2 class="text-lg font-medium text-gray-900">收货地址</h2>
              <button
                @click="showAddressModal = true"
                class="text-sm text-indigo-600 hover:text-indigo-500"
              >
                {{ selectedAddress ? '更换地址' : '添加地址' }}
              </button>
            </div>

            <!-- 已选择的地址 -->
            <div v-if="selectedAddress" class="border border-gray-200 rounded-lg p-4">
              <div class="flex items-start justify-between">
                <div class="flex-1">
                  <div class="flex items-center space-x-2 mb-2">
                    <span class="font-medium text-gray-900">{{ selectedAddress.name }}</span>
                    <span class="text-gray-600">{{ selectedAddress.phone }}</span>
                    <span
                      v-if="selectedAddress.isDefault"
                      class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-green-100 text-green-800"
                    >
                      默认
                    </span>
                  </div>
                  <p class="text-gray-600 text-sm">
                    {{ selectedAddress.province }} {{ selectedAddress.city }} {{ selectedAddress.district }}
                    {{ selectedAddress.address }}
                  </p>
                </div>
                <button
                  @click="showAddressModal = true"
                  class="text-indigo-600 hover:text-indigo-500"
                >
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                  </svg>
                </button>
              </div>
            </div>

            <!-- 未选择地址时的提示 -->
            <div v-else class="text-center py-8">
              <svg class="mx-auto h-12 w-12 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
              <p class="text-gray-500 mb-4">请添加收货地址</p>
              <button
                @click="showAddressModal = true"
                class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700"
              >
                添加收货地址
              </button>
            </div>
          </div>

          <!-- 配送方式 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <h2 class="text-lg font-medium text-gray-900 mb-4">配送方式</h2>
            <div class="space-y-3">
              <label
                v-for="method in shippingMethods"
                :key="method.id"
                class="flex items-center p-3 border border-gray-200 rounded-lg cursor-pointer hover:border-indigo-300"
                :class="{ 'border-indigo-500 bg-indigo-50': selectedShippingMethod?.id === method.id }"
              >
                <input
                  type="radio"
                  :value="method.id"
                  v-model="selectedShippingMethod"
                  class="h-4 w-4 text-indigo-600 focus:ring-indigo-500 border-gray-300"
                >
                <div class="ml-3 flex-1">
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="text-sm font-medium text-gray-900">{{ method.name }}</p>
                      <p class="text-xs text-gray-500">{{ method.description }}</p>
                    </div>
                    <div class="text-right">
                      <p class="text-sm font-medium text-gray-900">
                        <span v-if="method.fee === 0">免费</span>
                        <span v-else>¥{{ method.fee.toFixed(2) }}</span>
                      </p>
                      <p class="text-xs text-gray-500">{{ method.estimatedTime }}</p>
                    </div>
                  </div>
                </div>
              </label>
            </div>
          </div>

          <!-- 支付方式 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <h2 class="text-lg font-medium text-gray-900 mb-4">支付方式</h2>
            <div class="space-y-3">
              <label
                v-for="method in paymentMethods"
                :key="method.id"
                class="flex items-center p-3 border border-gray-200 rounded-lg cursor-pointer hover:border-indigo-300"
                :class="{ 'border-indigo-500 bg-indigo-50': selectedPaymentMethod?.id === method.id }"
              >
                <input
                  type="radio"
                  :value="method.id"
                  v-model="selectedPaymentMethod"
                  class="h-4 w-4 text-indigo-600 focus:ring-indigo-500 border-gray-300"
                >
                <div class="ml-3 flex-1">
                  <div class="flex items-center justify-between">
                    <div class="flex items-center">
                      <img :src="method.icon" :alt="method.name" class="w-8 h-8 mr-3">
                      <div>
                        <p class="text-sm font-medium text-gray-900">{{ method.name }}</p>
                        <p class="text-xs text-gray-500">{{ method.description }}</p>
                      </div>
                    </div>
                    <div v-if="method.discount" class="text-right">
                      <span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-red-100 text-red-800">
                        立减{{ method.discount }}元
                      </span>
                    </div>
                  </div>
                </div>
              </label>
            </div>
          </div>

          <!-- 发票信息 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <div class="flex items-center justify-between mb-4">
              <h2 class="text-lg font-medium text-gray-900">发票信息</h2>
              <label class="flex items-center">
                <input
                  type="checkbox"
                  v-model="needInvoice"
                  class="h-4 w-4 text-indigo-600 focus:ring-indigo-500 border-gray-300 rounded"
                >
                <span class="ml-2 text-sm text-gray-700">需要发票</span>
              </label>
            </div>

            <div v-if="needInvoice" class="space-y-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">发票类型</label>
                <div class="flex space-x-4">
                  <label class="flex items-center">
                    <input
                      type="radio"
                      value="personal"
                      v-model="invoiceType"
                      class="h-4 w-4 text-indigo-600 focus:ring-indigo-500 border-gray-300"
                    >
                    <span class="ml-2 text-sm text-gray-700">个人</span>
                  </label>
                  <label class="flex items-center">
                    <input
                      type="radio"
                      value="company"
                      v-model="invoiceType"
                      class="h-4 w-4 text-indigo-600 focus:ring-indigo-500 border-gray-300"
                    >
                    <span class="ml-2 text-sm text-gray-700">企业</span>
                  </label>
                </div>
              </div>

              <div v-if="invoiceType === 'company'" class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">公司名称</label>
                  <input
                    type="text"
                    v-model="invoiceInfo.companyName"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
                    placeholder="请输入公司名称"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">税号</label>
                  <input
                    type="text"
                    v-model="invoiceInfo.taxNumber"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
                    placeholder="请输入税号"
                  >
                </div>
              </div>
            </div>
          </div>

          <!-- 订单备注 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <h2 class="text-lg font-medium text-gray-900 mb-4">订单备注</h2>
            <textarea
              v-model="orderNotes"
              rows="3"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
              placeholder="请输入订单备注（选填）"
            ></textarea>
          </div>
        </div>

        <!-- 右侧：订单总计 -->
        <div class="lg:col-span-5 mt-6 lg:mt-0">
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6 sticky top-4">
            <h2 class="text-lg font-medium text-gray-900 mb-4">订单总计</h2>

            <!-- 商品列表 -->
            <div class="space-y-3 mb-6">
              <h3 class="text-sm font-medium text-gray-700 mb-2">商品清单（{{ orderItems.length }}件）</h3>
              <div class="max-h-60 overflow-y-auto space-y-3">
                <div
                  v-for="item in orderItems"
                  :key="item.id"
                  class="flex items-center space-x-3 p-3 bg-gray-50 rounded-md"
                >
                  <img
                    :src="item.productImageUrl || '/placeholder-product.png'"
                    :alt="item.productName"
                    class="w-12 h-12 rounded-md object-cover"
                  >
                  <div class="flex-1 min-w-0">
                    <p class="text-sm font-medium text-gray-900 truncate">{{ item.productName }}</p>
                    <p class="text-xs text-gray-500">
                      {{ item.productSpecs }} | 数量: {{ item.quantity }}
                    </p>
                  </div>
                  <div class="text-right">
                    <p class="text-sm font-medium text-gray-900">¥{{ item.totalPrice.toFixed(2) }}</p>
                  </div>
                </div>
              </div>
            </div>

            <!-- 费用明细 -->
            <div class="space-y-3 mb-6">
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">商品总价</span>
                <span class="text-gray-900">¥{{ subtotalAmount.toFixed(2) }}</span>
              </div>
              <div class="flex justify-between text-sm" v-if="discountAmount > 0">
                <span class="text-gray-600">优惠减免</span>
                <span class="text-red-600">-¥{{ discountAmount.toFixed(2) }}</span>
              </div>
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">运费</span>
                <span class="text-gray-900">
                  <span v-if="shippingFee === 0">免运费</span>
                  <span v-else>¥{{ shippingFee.toFixed(2) }}</span>
                </span>
              </div>
              <div class="flex justify-between text-sm" v-if="paymentDiscount > 0">
                <span class="text-gray-600">支付优惠</span>
                <span class="text-red-600">-¥{{ paymentDiscount.toFixed(2) }}</span>
              </div>
            </div>

            <div class="border-t border-gray-200 pt-4 mb-6">
              <div class="flex justify-between items-center">
                <span class="text-base font-medium text-gray-900">应付金额</span>
                <span class="text-xl font-bold text-gray-900">
                  ¥{{ totalAmount.toFixed(2) }}
                </span>
              </div>
            </div>

            <!-- 提交订单按钮 -->
            <button
              @click="handleSubmitOrder"
              :disabled="!canSubmit || submitting"
              class="w-full bg-indigo-600 text-white py-3 px-4 rounded-md font-medium hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 disabled:bg-gray-300 disabled:cursor-not-allowed"
            >
              <span v-if="submitting">正在提交...</span>
              <span v-else>提交订单</span>
            </button>

            <!-- 购物保障 -->
            <div class="mt-6 pt-6 border-t border-gray-200">
              <h3 class="text-sm font-medium text-gray-900 mb-3">购物保障</h3>
              <div class="space-y-2 text-xs text-gray-600">
                <div class="flex items-center space-x-2">
                  <svg class="w-4 h-4 text-green-500" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
                  </svg>
                  <span>7天无理由退换</span>
                </div>
                <div class="flex items-center space-x-2">
                  <svg class="w-4 h-4 text-green-500" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
                  </svg>
                  <span>正品保证</span>
                </div>
                <div class="flex items-center space-x-2">
                  <svg class="w-4 h-4 text-green-500" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
                  </svg>
                  <span>极速发货</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 地址选择模态框 -->
    <AddressModal
      v-if="showAddressModal"
      :selected-id="selectedAddress?.id"
      @close="showAddressModal = false"
      @select="handleSelectAddress"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { cartApi, type CartItem } from '@/api/cart'
import { orderApi, type CreateOrderRequest, OrderType } from '@/api/order'
import { useNotification } from '@/composables/useNotification'
import AddressModal from '@/components/AddressModal.vue'

// 组合式API
const route = useRoute()
const router = useRouter()
const { success, error } = useNotification()

// 响应式数据
const loading = ref(false)
const submitting = ref(false)
const showAddressModal = ref(false)
const orderItems = ref<CartItem[]>([])

// 地址信息
const selectedAddress = ref<any>(null)
const addresses = ref<any[]>([])

// 配送方式
const selectedShippingMethod = ref<any>(null)
const shippingMethods = ref([
  {
    id: 'standard',
    name: '标准快递',
    description: '3-5天到达',
    fee: 10,
    estimatedTime: '3-5个工作日'
  },
  {
    id: 'express',
    name: '极速快递',
    description: '次日到达',
    fee: 20,
    estimatedTime: '1-2个工作日'
  },
  {
    id: 'free',
    name: '免费配送',
    description: '满99元免费，5-7天到达',
    fee: 0,
    estimatedTime: '5-7个工作日'
  }
])

// 支付方式
const selectedPaymentMethod = ref<any>(null)
const paymentMethods = ref([
  {
    id: 'alipay',
    name: '支付宝',
    description: '推荐使用支付宝快捷支付',
    icon: '/images/payment/alipay.png',
    discount: 0
  },
  {
    id: 'wechat',
    name: '微信支付',
    description: '使用微信扫码支付',
    icon: '/images/payment/wechat.png',
    discount: 0
  },
  {
    id: 'unionpay',
    name: '银联支付',
    description: '支持所有银联卡',
    icon: '/images/payment/unionpay.png',
    discount: 5
  }
])

// 发票信息
const needInvoice = ref(false)
const invoiceType = ref('personal')
const invoiceInfo = ref({
  companyName: '',
  taxNumber: ''
})

// 订单备注
const orderNotes = ref('')

// 计算属性
const subtotalAmount = computed(() => {
  return orderItems.value.reduce((total, item) => total + item.totalPrice, 0)
})

const discountAmount = computed(() => {
  // TODO: 从购物车或优惠券获取折扣金额
  return 0
})

const shippingFee = computed(() => {
  if (!selectedShippingMethod.value) return 0
  if (selectedShippingMethod.value.id === 'free' && subtotalAmount.value >= 99) {
    return 0
  }
  return selectedShippingMethod.value.fee || 0
})

const paymentDiscount = computed(() => {
  return selectedPaymentMethod.value?.discount || 0
})

const totalAmount = computed(() => {
  return subtotalAmount.value - discountAmount.value + shippingFee.value - paymentDiscount.value
})

const canSubmit = computed(() => {
  return selectedAddress.value && 
         selectedShippingMethod.value && 
         selectedPaymentMethod.value &&
         orderItems.value.length > 0 &&
         !submitting.value
})

// 方法
const loadOrderData = async () => {
  try {
    loading.value = true
    
    const cartId = route.query.cartId as string
    const itemIds = route.query.itemIds as string
    
    if (cartId && itemIds) {
      // 从购物车获取选中的商品
      const response = await cartApi.getCartById(parseInt(cartId))
      const cart = response.data
      const selectedItemIds = itemIds.split(',').map(id => parseInt(id))
      orderItems.value = cart.items.filter(item => selectedItemIds.includes(item.id))
    } else {
      // 直接购买，从产品页面跳转过来
      // TODO: 处理直接购买的情况
      error('订单信息错误', '请重新选择商品')
      router.push('/cart')
      return
    }
    
    // 加载用户地址
    await loadUserAddresses()
    
    // 设置默认选项
    selectedShippingMethod.value = shippingMethods.value[0]
    selectedPaymentMethod.value = paymentMethods.value[0]
    
  } catch (err) {
    error('加载订单信息失败', '请重试')
    router.push('/cart')
  } finally {
    loading.value = false
  }
}

const loadUserAddresses = async () => {
  try {
    // TODO: 调用地址API获取用户地址列表
    addresses.value = [
      {
        id: 1,
        name: '张三',
        phone: '13800138000',
        province: '北京市',
        city: '北京市',
        district: '朝阳区',
        address: '三里屯街道123号',
        isDefault: true
      }
    ]
    
    // 设置默认地址
    selectedAddress.value = addresses.value.find(addr => addr.isDefault) || addresses.value[0]
  } catch (err) {
    console.error('加载地址失败:', err)
  }
}

const handleSelectAddress = (address: any) => {
  selectedAddress.value = address
  showAddressModal.value = false
}

const handleSubmitOrder = async () => {
  if (!canSubmit.value) return
  
  try {
    submitting.value = true
    
    const orderRequest: CreateOrderRequest = {
      cartId: parseInt(route.query.cartId as string),
      cartItemIds: orderItems.value.map(item => item.id),
      orderType: OrderType.RETAIL, // TODO: 根据用户类型判断
      
      // 收货信息
      shippingName: selectedAddress.value.name,
      shippingPhone: selectedAddress.value.phone,
      shippingAddress: `${selectedAddress.value.province} ${selectedAddress.value.city} ${selectedAddress.value.district} ${selectedAddress.value.address}`,
      shippingCity: selectedAddress.value.city,
      shippingState: selectedAddress.value.province,
      shippingPostalCode: selectedAddress.value.postalCode || '',
      shippingCountry: '中国',
      shippingMethod: selectedShippingMethod.value.name,
      
      // 备注
      customerNotes: orderNotes.value
    }
    
    const response = await orderApi.createFromCart(orderRequest)
    const order = response.data
    
    success('订单创建成功', '正在跳转到支付页面')
    
    // 跳转到支付页面
    router.push({
      path: '/payment',
      query: {
        orderId: order.id,
        paymentMethod: selectedPaymentMethod.value.id
      }
    })
    
  } catch (err) {
    error('订单创建失败', '请重试')
  } finally {
    submitting.value = false
  }
}

// 生命周期
onMounted(() => {
  loadOrderData()
})
</script>

<style scoped>
.checkout-page {
  min-height: calc(100vh - 200px);
}
</style>