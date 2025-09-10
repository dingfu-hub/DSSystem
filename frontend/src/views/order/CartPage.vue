<template>
  <div class="shopping-cart-page">
    <div class="container mx-auto px-4 py-8">
      <!-- 页面标题 -->
      <div class="mb-8">
        <h1 class="text-3xl font-bold text-gray-900 mb-2">购物车</h1>
        <p class="text-gray-600">
          <span v-if="cart">共 {{ cart.totalQuantity }} 件商品</span>
          <span v-else>购物车为空</span>
        </p>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-8">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600"></div>
      </div>

      <!-- 空购物车状态 -->
      <div v-else-if="!cart || cart.items.length === 0" class="text-center py-16">
        <svg class="mx-auto h-24 w-24 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4m2.6 8L6 5H3M7 13v4a2 2 0 002 2h6a2 2 0 002-2v-4M9 19h.01M15 19h.01" />
        </svg>
        <h3 class="text-lg font-medium text-gray-900 mb-2">购物车是空的</h3>
        <p class="text-gray-500 mb-6">快去选购您喜欢的商品吧！</p>
        <router-link to="/products" class="inline-flex items-center px-6 py-3 border border-transparent text-base font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700">
          去购物
        </router-link>
      </div>

      <!-- 购物车内容 -->
      <div v-else class="lg:grid lg:grid-cols-12 lg:gap-x-12 xl:gap-x-16">
        <!-- 购物车项目列表 -->
        <div class="lg:col-span-7">
          <!-- 全选和批量操作 -->
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-4 mb-6">
            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <input
                  type="checkbox"
                  :checked="isAllSelected"
                  @change="handleSelectAll"
                  class="h-4 w-4 text-indigo-600 focus:ring-indigo-500 border-gray-300 rounded"
                >
                <label class="ml-3 text-sm font-medium text-gray-900">
                  全选（{{ selectedItems.length }}/{{ cart.items.length }}）
                </label>
              </div>
              <div class="flex space-x-4">
                <button
                  @click="handleDeleteSelected"
                  :disabled="selectedItems.length === 0"
                  class="text-sm text-red-600 hover:text-red-500 disabled:text-gray-400 disabled:cursor-not-allowed"
                >
                  删除选中
                </button>
                <button
                  @click="handleMoveToFavorites"
                  :disabled="selectedItems.length === 0"
                  class="text-sm text-indigo-600 hover:text-indigo-500 disabled:text-gray-400 disabled:cursor-not-allowed"
                >
                  移入收藏夹
                </button>
              </div>
            </div>
          </div>

          <!-- 购物车项目 -->
          <div class="space-y-4">
            <div
              v-for="item in cart.items"
              :key="item.id"
              class="bg-white rounded-lg shadow-sm border border-gray-200 p-6"
            >
              <div class="flex items-start space-x-4">
                <!-- 选择框 -->
                <div class="flex-shrink-0 pt-2">
                  <input
                    type="checkbox"
                    :checked="item.isSelected"
                    @change="(e) => handleSelectItem(item.id, e.target.checked)"
                    class="h-4 w-4 text-indigo-600 focus:ring-indigo-500 border-gray-300 rounded"
                  >
                </div>

                <!-- 商品图片 -->
                <div class="flex-shrink-0">
                  <img
                    :src="item.productImageUrl || '/placeholder-product.png'"
                    :alt="item.productName"
                    class="h-20 w-20 rounded-md object-cover"
                  >
                </div>

                <!-- 商品信息 -->
                <div class="flex-1 min-w-0">
                  <div class="flex items-start justify-between">
                    <div class="flex-1">
                      <h3 class="text-lg font-medium text-gray-900 mb-1">
                        <router-link
                          :to="`/products/${item.productId}`"
                          class="hover:text-indigo-600"
                        >
                          {{ item.productName }}
                        </router-link>
                      </h3>
                      <p class="text-sm text-gray-600 mb-2">
                        SKU: {{ item.productSku }}
                        <span v-if="item.productSpecs" class="ml-2">
                          | {{ item.productSpecs }}
                        </span>
                      </p>
                      <p class="text-sm text-gray-500 mb-2">
                        <span :class="item.priceType === 'WHOLESALE' ? 'text-orange-600' : 'text-green-600'">
                          {{ item.priceType === 'WHOLESALE' ? '批发价' : '零售价' }}
                        </span>
                      </p>

                      <!-- 库存状态 -->
                      <div class="flex items-center space-x-2 mb-2">
                        <span
                          v-if="!item.inStock"
                          class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800"
                        >
                          缺货
                        </span>
                        <span
                          v-else-if="item.availableStock < 10"
                          class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800"
                        >
                          库存紧张（剩余{{ item.availableStock }}件）
                        </span>
                        <span
                          v-else
                          class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800"
                        >
                          有库存
                        </span>
                      </div>

                      <!-- 价格变动提示 -->
                      <div
                        v-if="item.priceOutdated"
                        class="flex items-center space-x-2 p-3 bg-yellow-50 border border-yellow-200 rounded-md mb-2"
                      >
                        <svg class="h-5 w-5 text-yellow-400" fill="currentColor" viewBox="0 0 20 20">
                          <path fill-rule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clip-rule="evenodd" />
                        </svg>
                        <div class="text-sm">
                          <p class="text-yellow-800">商品价格已变更</p>
                          <p class="text-yellow-600">
                            原价: ¥{{ item.price.toFixed(2) }} → 现价: ¥{{ item.currentPrice?.toFixed(2) }}
                          </p>
                        </div>
                        <button
                          @click="handleUpdatePrice(item.id)"
                          class="text-sm text-yellow-600 hover:text-yellow-500 font-medium"
                        >
                          更新价格
                        </button>
                      </div>
                    </div>

                    <!-- 价格和操作 -->
                    <div class="flex flex-col items-end space-y-3">
                      <!-- 价格 -->
                      <div class="text-right">
                        <div class="text-lg font-semibold text-gray-900">
                          ¥{{ item.totalPrice.toFixed(2) }}
                        </div>
                        <div class="text-sm text-gray-500">
                          单价: ¥{{ item.price.toFixed(2) }}
                        </div>
                      </div>

                      <!-- 数量控制 -->
                      <div class="flex items-center border border-gray-300 rounded-md">
                        <button
                          @click="handleUpdateQuantity(item.id, item.quantity - 1)"
                          :disabled="item.quantity <= 1 || updateLoading[item.id]"
                          class="flex items-center justify-center w-8 h-8 text-gray-600 hover:text-gray-800 disabled:text-gray-400 disabled:cursor-not-allowed"
                        >
                          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 12H4" />
                          </svg>
                        </button>
                        <input
                          type="number"
                          :value="item.quantity"
                          @blur="(e) => handleQuantityChange(item.id, e.target.value)"
                          :min="1"
                          :max="item.availableStock"
                          :disabled="updateLoading[item.id]"
                          class="w-16 h-8 text-center border-0 focus:ring-0 disabled:bg-gray-100"
                        >
                        <button
                          @click="handleUpdateQuantity(item.id, item.quantity + 1)"
                          :disabled="item.quantity >= item.availableStock || updateLoading[item.id]"
                          class="flex items-center justify-center w-8 h-8 text-gray-600 hover:text-gray-800 disabled:text-gray-400 disabled:cursor-not-allowed"
                        >
                          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                          </svg>
                        </button>
                      </div>

                      <!-- 操作按钮 -->
                      <div class="flex space-x-2">
                        <button
                          @click="handleRemoveItem(item.id)"
                          :disabled="updateLoading[item.id]"
                          class="text-sm text-red-600 hover:text-red-500 disabled:text-gray-400 disabled:cursor-not-allowed"
                        >
                          移除
                        </button>
                        <button
                          @click="handleMoveToFavorite(item.id)"
                          :disabled="updateLoading[item.id]"
                          class="text-sm text-indigo-600 hover:text-indigo-500 disabled:text-gray-400 disabled:cursor-not-allowed"
                        >
                          收藏
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 订单总计 -->
        <div class="lg:col-span-5">
          <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-6 sticky top-4">
            <h2 class="text-lg font-medium text-gray-900 mb-4">订单总计</h2>

            <!-- 选中商品信息 -->
            <div class="space-y-3 mb-6">
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">选中商品</span>
                <span class="text-gray-900">{{ selectedQuantity }} 件</span>
              </div>
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">商品总价</span>
                <span class="text-gray-900">¥{{ selectedSubtotal.toFixed(2) }}</span>
              </div>
              <div class="flex justify-between text-sm" v-if="cart.discountAmount > 0">
                <span class="text-gray-600">优惠减免</span>
                <span class="text-red-600">-¥{{ cart.discountAmount.toFixed(2) }}</span>
              </div>
              <div class="flex justify-between text-sm">
                <span class="text-gray-600">运费</span>
                <span class="text-gray-900">
                  <span v-if="selectedSubtotal >= 99">免运费</span>
                  <span v-else>¥10.00</span>
                </span>
              </div>
            </div>

            <div class="border-t border-gray-200 pt-4 mb-6">
              <div class="flex justify-between items-center">
                <span class="text-base font-medium text-gray-900">总计</span>
                <span class="text-xl font-bold text-gray-900">
                  ¥{{ totalAmount.toFixed(2) }}
                </span>
              </div>
            </div>

            <!-- 优惠券 -->
            <div class="mb-6">
              <div class="flex space-x-2">
                <input
                  v-model="couponCode"
                  type="text"
                  placeholder="输入优惠券代码"
                  class="flex-1 px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
                >
                <button
                  @click="handleApplyCoupon"
                  :disabled="!couponCode.trim() || couponLoading"
                  class="px-4 py-2 bg-gray-100 text-gray-700 text-sm font-medium rounded-md hover:bg-gray-200 disabled:bg-gray-50 disabled:text-gray-400 disabled:cursor-not-allowed"
                >
                  使用
                </button>
              </div>
              <div v-if="cart.couponCode" class="mt-2 flex items-center justify-between text-sm">
                <span class="text-green-600">已使用优惠券: {{ cart.couponCode }}</span>
                <button
                  @click="handleRemoveCoupon"
                  class="text-red-600 hover:text-red-500"
                >
                  移除
                </button>
              </div>
            </div>

            <!-- 结算按钮 -->
            <div class="space-y-3">
              <button
                @click="handleCheckout"
                :disabled="selectedItems.length === 0 || hasUnavailableItems"
                class="w-full bg-indigo-600 text-white py-3 px-4 rounded-md font-medium hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 disabled:bg-gray-300 disabled:cursor-not-allowed"
              >
                去结算（{{ selectedItems.length }}）
              </button>
              
              <div v-if="hasUnavailableItems" class="text-sm text-red-600 text-center">
                购物车中有缺货商品，请移除后再结算
              </div>

              <button
                @click="handleContinueShopping"
                class="w-full bg-white text-indigo-600 py-2 px-4 border border-indigo-600 rounded-md font-medium hover:bg-indigo-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
              >
                继续购物
              </button>
            </div>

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
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { cartApi, type Cart, type CartItem } from '@/api/cart'
import { useNotification } from '@/composables/useNotification'

// 组合式API
const router = useRouter()
const { success, error } = useNotification()

// 响应式数据
const loading = ref(false)
const cart = ref<Cart | null>(null)
const updateLoading = reactive<Record<number, boolean>>({})
const couponCode = ref('')
const couponLoading = ref(false)

// 计算属性
const selectedItems = computed(() => {
  return cart.value?.items.filter(item => item.isSelected) || []
})

const isAllSelected = computed(() => {
  if (!cart.value?.items.length) return false
  return cart.value.items.every(item => item.isSelected)
})

const selectedQuantity = computed(() => {
  return selectedItems.value.reduce((total, item) => total + item.quantity, 0)
})

const selectedSubtotal = computed(() => {
  return selectedItems.value.reduce((total, item) => total + item.totalPrice, 0)
})

const shippingFee = computed(() => {
  return selectedSubtotal.value >= 99 ? 0 : 10
})

const totalAmount = computed(() => {
  const subtotal = selectedSubtotal.value
  const discount = cart.value?.discountAmount || 0
  return subtotal - discount + shippingFee.value
})

const hasUnavailableItems = computed(() => {
  return selectedItems.value.some(item => !item.inStock)
})

// 方法
const loadCart = async () => {
  try {
    loading.value = true
    const response = await cartApi.getUserCart()
    cart.value = response.data
  } catch (err) {
    error('加载购物车失败', '请刷新页面重试')
  } finally {
    loading.value = false
  }
}

const handleSelectAll = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const selected = target.checked
  
  if (!cart.value) return
  
  try {
    if (selected) {
      await cartApi.selectAllCartItems(cart.value.id)
    } else {
      await cartApi.unselectAllCartItems(cart.value.id)
    }
    await loadCart()
  } catch (err) {
    error('操作失败', '请重试')
  }
}

const handleSelectItem = async (itemId: number, selected: boolean) => {
  try {
    await cartApi.selectCartItem(itemId, { selected })
    await loadCart()
  } catch (err) {
    error('操作失败', '请重试')
  }
}

const handleUpdateQuantity = async (itemId: number, quantity: number) => {
  if (quantity < 1) {
    handleRemoveItem(itemId)
    return
  }
  
  try {
    updateLoading[itemId] = true
    await cartApi.updateCartItemQuantity(itemId, { quantity })
    await loadCart()
    success('更新成功', '商品数量已更新')
  } catch (err) {
    error('更新失败', '请重试')
  } finally {
    updateLoading[itemId] = false
  }
}

const handleQuantityChange = (itemId: number, value: string) => {
  const quantity = parseInt(value) || 1
  handleUpdateQuantity(itemId, quantity)
}

const handleRemoveItem = async (itemId: number) => {
  try {
    updateLoading[itemId] = true
    await cartApi.removeCartItem(itemId)
    await loadCart()
    success('移除成功', '商品已从购物车移除')
  } catch (err) {
    error('移除失败', '请重试')
  } finally {
    updateLoading[itemId] = false
  }
}

const handleDeleteSelected = async () => {
  if (selectedItems.value.length === 0) return
  
  const itemIds = selectedItems.value.map(item => item.id)
  
  try {
    await cartApi.removeCartItems({ itemIds })
    await loadCart()
    success('删除成功', `已删除 ${itemIds.length} 件商品`)
  } catch (err) {
    error('删除失败', '请重试')
  }
}

const handleMoveToFavorites = () => {
  // TODO: 实现移入收藏夹功能
  error('功能开发中', '收藏夹功能即将上线')
}

const handleMoveToFavorite = () => {
  // TODO: 实现单个商品移入收藏夹功能
  error('功能开发中', '收藏夹功能即将上线')
}

const handleUpdatePrice = async (itemId: number) => {
  try {
    updateLoading[itemId] = true
    await cartApi.syncCartItems(cart.value!.id)
    await loadCart()
    success('价格已更新', '商品价格已同步最新价格')
  } catch (err) {
    error('更新失败', '请重试')
  } finally {
    updateLoading[itemId] = false
  }
}

const handleApplyCoupon = async () => {
  if (!cart.value || !couponCode.value.trim()) return
  
  try {
    couponLoading.value = true
    await cartApi.applyCoupon(cart.value.id, { couponCode: couponCode.value.trim() })
    await loadCart()
    success('优惠券使用成功', `已应用优惠券: ${couponCode.value}`)
    couponCode.value = ''
  } catch (err) {
    error('优惠券使用失败', '请检查优惠券代码是否正确')
  } finally {
    couponLoading.value = false
  }
}

const handleRemoveCoupon = async () => {
  if (!cart.value) return
  
  try {
    await cartApi.removeCoupon(cart.value.id)
    await loadCart()
    success('优惠券已移除', '')
  } catch (err) {
    error('移除失败', '请重试')
  }
}

const handleCheckout = () => {
  if (selectedItems.value.length === 0) {
    error('请选择商品', '请先选择要结算的商品')
    return
  }
  
  if (hasUnavailableItems.value) {
    error('存在缺货商品', '请移除缺货商品后再结算')
    return
  }
  
  // 跳转到结算页面
  router.push({
    path: '/checkout',
    query: {
      cartId: cart.value?.id,
      itemIds: selectedItems.value.map(item => item.id).join(',')
    }
  })
}

const handleContinueShopping = () => {
  router.push('/products')
}

// 生命周期
onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.shopping-cart-page {
  min-height: calc(100vh - 200px);
}

/* 自定义数量输入框样式 */
input[type="number"]::-webkit-outer-spin-button,
input[type="number"]::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

input[type="number"] {
  -moz-appearance: textfield;
}
</style>