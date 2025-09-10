<template>
  <div class="wishlist-page min-h-screen bg-gray-50">
    <!-- 页面标题 -->
    <div class="bg-white shadow-sm border-b">
      <div class="container mx-auto px-4 py-6">
        <h1 class="text-2xl font-bold text-gray-900">我的收藏</h1>
        <p class="mt-1 text-sm text-gray-600">收藏的商品会显示在这里</p>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="container mx-auto px-4 py-8">
      <!-- 工具栏 -->
      <div class="flex items-center justify-between mb-6">
        <div class="flex items-center space-x-4">
          <!-- 全选 -->
          <label class="flex items-center">
            <input
              v-model="selectAll"
              @change="toggleSelectAll"
              type="checkbox"
              class="mr-2 text-orange-600 focus:ring-orange-500"
            />
            <span class="text-sm text-gray-700">全选</span>
          </label>
          
          <!-- 批量操作 -->
          <div v-if="selectedItems.length > 0" class="flex items-center space-x-2">
            <button
              @click="batchAddToCart"
              class="px-4 py-2 bg-orange-600 text-white text-sm font-medium rounded-md hover:bg-orange-700"
            >
              添加到购物车 ({{ selectedItems.length }})
            </button>
            <button
              @click="batchRemove"
              class="px-4 py-2 border border-gray-300 text-gray-700 text-sm font-medium rounded-md hover:bg-gray-50"
            >
              移除收藏 ({{ selectedItems.length }})
            </button>
          </div>
        </div>

        <div class="flex items-center space-x-4">
          <!-- 排序 -->
          <select
            v-model="sortBy"
            @change="handleSort"
            class="px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-orange-500 focus:border-orange-500"
          >
            <option value="created_desc">收藏时间(最新)</option>
            <option value="created_asc">收藏时间(最早)</option>
            <option value="price_asc">价格(低到高)</option>
            <option value="price_desc">价格(高到低)</option>
            <option value="sales_desc">销量(高到低)</option>
          </select>

          <!-- 视图切换 -->
          <div class="flex items-center border border-gray-300 rounded-md overflow-hidden">
            <button
              @click="viewMode = 'grid'"
              :class="[
                'px-3 py-2 text-sm transition-colors',
                viewMode === 'grid' ? 'bg-orange-600 text-white' : 'bg-white text-gray-700 hover:bg-gray-50'
              ]"
            >
              <i class="fas fa-th-large"></i>
            </button>
            <button
              @click="viewMode = 'list'"
              :class="[
                'px-3 py-2 text-sm transition-colors border-l border-gray-300',
                viewMode === 'list' ? 'bg-orange-600 text-white' : 'bg-white text-gray-700 hover:bg-gray-50'
              ]"
            >
              <i class="fas fa-list"></i>
            </button>
          </div>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-16">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-orange-600"></div>
      </div>

      <!-- 空状态 -->
      <div v-else-if="wishlistItems.length === 0" class="text-center py-16">
        <svg class="mx-auto h-24 w-24 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
        </svg>
        <h3 class="text-lg font-medium text-gray-900 mb-2">收藏夹为空</h3>
        <p class="text-gray-500 mb-6">快去收藏您喜欢的商品吧</p>
        <router-link
          to="/products"
          class="inline-flex items-center px-6 py-3 border border-transparent text-base font-medium rounded-md text-white bg-orange-600 hover:bg-orange-700"
        >
          去购物
        </router-link>
      </div>

      <!-- 网格视图 -->
      <div v-else-if="viewMode === 'grid'" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        <div
          v-for="item in wishlistItems"
          :key="item.id"
          class="bg-white rounded-lg shadow-sm border border-gray-200 overflow-hidden hover:shadow-md transition-shadow"
        >
          <!-- 商品图片 -->
          <div class="relative">
            <div class="absolute top-2 left-2 z-10">
              <input
                v-model="selectedItems"
                :value="item.id"
                type="checkbox"
                class="text-orange-600 focus:ring-orange-500"
              />
            </div>
            <div class="absolute top-2 right-2 z-10">
              <button
                @click="removeFromWishlist(item.id)"
                class="p-2 bg-white bg-opacity-80 hover:bg-opacity-100 rounded-full text-red-500 hover:text-red-600 transition-colors"
                title="移除收藏"
              >
                <i class="fas fa-heart"></i>
              </button>
            </div>
            <router-link :to="`/products/${item.productId}`">
              <img
                :src="item.product.imageUrl || '/placeholder-product.png'"
                :alt="item.product.name"
                class="w-full h-48 object-cover cursor-pointer hover:scale-105 transition-transform"
              />
            </router-link>
          </div>

          <!-- 商品信息 -->
          <div class="p-4">
            <router-link :to="`/products/${item.productId}`" class="block mb-2">
              <h3 class="text-sm font-medium text-gray-900 line-clamp-2 hover:text-orange-600">
                {{ item.product.name }}
              </h3>
            </router-link>
            
            <!-- 价格 -->
            <div class="flex items-center justify-between mb-3">
              <div class="flex items-center space-x-2">
                <span class="text-lg font-bold text-orange-600">
                  ¥{{ item.product.currentPrice.toFixed(2) }}
                </span>
                <span
                  v-if="item.product.originalPrice > item.product.currentPrice"
                  class="text-sm text-gray-500 line-through"
                >
                  ¥{{ item.product.originalPrice.toFixed(2) }}
                </span>
              </div>
            </div>

            <!-- 销量和评分 -->
            <div class="flex items-center justify-between text-xs text-gray-600 mb-3">
              <span>销量: {{ item.product.salesCount }}</span>
              <div class="flex items-center">
                <span class="text-yellow-400 mr-1">★</span>
                <span>{{ item.product.rating.toFixed(1) }}</span>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="flex space-x-2">
              <button
                @click="addToCart(item)"
                :disabled="!item.product.inStock"
                class="flex-1 px-3 py-2 bg-orange-600 text-white text-sm font-medium rounded-md hover:bg-orange-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
              >
                {{ item.product.inStock ? '加入购物车' : '缺货' }}
              </button>
            </div>

            <!-- 收藏时间 -->
            <p class="text-xs text-gray-500 mt-2">
              收藏于 {{ formatDate(item.createdAt) }}
            </p>
          </div>
        </div>
      </div>

      <!-- 列表视图 -->
      <div v-else class="bg-white rounded-lg shadow-sm border border-gray-200 overflow-hidden">
        <div
          v-for="item in wishlistItems"
          :key="item.id"
          class="border-b border-gray-200 last:border-b-0"
        >
          <div class="p-6 flex items-center space-x-4">
            <!-- 选择框 -->
            <input
              v-model="selectedItems"
              :value="item.id"
              type="checkbox"
              class="text-orange-600 focus:ring-orange-500"
            />

            <!-- 商品图片 -->
            <router-link :to="`/products/${item.productId}`">
              <img
                :src="item.product.imageUrl || '/placeholder-product.png'"
                :alt="item.product.name"
                class="w-20 h-20 object-cover rounded-md cursor-pointer"
              />
            </router-link>

            <!-- 商品信息 -->
            <div class="flex-1 min-w-0">
              <router-link :to="`/products/${item.productId}`" class="block">
                <h3 class="text-lg font-medium text-gray-900 hover:text-orange-600 mb-1">
                  {{ item.product.name }}
                </h3>
              </router-link>
              <p class="text-sm text-gray-600 mb-2">{{ item.product.description }}</p>
              
              <div class="flex items-center space-x-4 text-sm text-gray-600">
                <span>销量: {{ item.product.salesCount }}</span>
                <div class="flex items-center">
                  <span class="text-yellow-400 mr-1">★</span>
                  <span>{{ item.product.rating.toFixed(1) }}</span>
                </div>
                <span>收藏于 {{ formatDate(item.createdAt) }}</span>
              </div>
            </div>

            <!-- 价格 -->
            <div class="text-right">
              <div class="flex items-center space-x-2 mb-2">
                <span class="text-2xl font-bold text-orange-600">
                  ¥{{ item.product.currentPrice.toFixed(2) }}
                </span>
                <span
                  v-if="item.product.originalPrice > item.product.currentPrice"
                  class="text-lg text-gray-500 line-through"
                >
                  ¥{{ item.product.originalPrice.toFixed(2) }}
                </span>
              </div>
              
              <!-- 操作按钮 -->
              <div class="flex space-x-2">
                <button
                  @click="addToCart(item)"
                  :disabled="!item.product.inStock"
                  class="px-4 py-2 bg-orange-600 text-white text-sm font-medium rounded-md hover:bg-orange-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                >
                  {{ item.product.inStock ? '加入购物车' : '缺货' }}
                </button>
                <button
                  @click="removeFromWishlist(item.id)"
                  class="px-4 py-2 border border-gray-300 text-gray-700 text-sm font-medium rounded-md hover:bg-gray-50"
                >
                  移除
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
import { wishlistApi, cartApi } from '@/api'
import { useNotification } from '@/composables/useNotification'

// 组合式API
const router = useRouter()
const { success, error } = useNotification()

// 设置页面标题
document.title = '我的收藏 - 全球时尚'

// 响应式数据
const loading = ref(false)
const wishlistItems = ref([])
const selectedItems = ref([])
const selectAll = ref(false)
const viewMode = ref('grid') // 'grid' | 'list'
const sortBy = ref('created_desc')

// 分页信息
const pagination = ref({
  page: 0,
  size: 20,
  totalElements: 0,
  totalPages: 0
})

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

// 加载收藏列表
const loadWishlist = async () => {
  try {
    loading.value = true
    
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      sort: sortBy.value
    }
    
    const response = await wishlistApi.getWishlist(params)
    const data = response.data.data
    
    wishlistItems.value = data.content.map(item => ({
      id: item.id,
      productId: item.product.id,
      createdAt: item.createdAt,
      product: {
        id: item.product.id,
        name: item.product.name,
        description: item.product.description,
        imageUrl: item.product.imageUrl,
        currentPrice: item.product.retailPrice,
        originalPrice: item.product.originalPrice || item.product.retailPrice,
        salesCount: item.product.salesCount || 0,
        rating: item.product.averageRating || 5.0,
        inStock: item.product.stockQuantity > 0
      }
    }))
    
    pagination.value = {
      page: data.page,
      size: data.size,
      totalElements: data.totalElements,
      totalPages: data.totalPages
    }
    
  } catch (err) {
    console.error('加载收藏列表失败:', err)
    error('加载失败', '无法获取收藏列表')
  } finally {
    loading.value = false
  }
}

// 排序处理
const handleSort = () => {
  pagination.value.page = 0
  loadWishlist()
}

// 分页处理
const goToPage = (page: number) => {
  pagination.value.page = page
  loadWishlist()
}

// 全选处理
const toggleSelectAll = () => {
  if (selectAll.value) {
    selectedItems.value = wishlistItems.value.map(item => item.id)
  } else {
    selectedItems.value = []
  }
}

// 监听选中项变化，更新全选状态
watch(selectedItems, (newVal) => {
  selectAll.value = newVal.length === wishlistItems.value.length && wishlistItems.value.length > 0
}, { deep: true })

// 添加到购物车
const addToCart = async (item: any) => {
  try {
    await cartApi.addToCart({
      productId: item.productId,
      quantity: 1
    })
    success('已添加到购物车', '')
  } catch (err) {
    console.error('添加到购物车失败:', err)
    error('添加失败', '请重试')
  }
}

// 批量添加到购物车
const batchAddToCart = async () => {
  try {
    const promises = selectedItems.value.map(id => {
      const item = wishlistItems.value.find(item => item.id === id)
      if (item && item.product.inStock) {
        return cartApi.addToCart({
          productId: item.productId,
          quantity: 1
        })
      }
      return Promise.resolve()
    })
    
    await Promise.all(promises)
    success('已添加到购物车', `${selectedItems.value.length}件商品已添加`)
    selectedItems.value = []
  } catch (err) {
    console.error('批量添加失败:', err)
    error('添加失败', '请重试')
  }
}

// 移除收藏
const removeFromWishlist = async (itemId: number) => {
  try {
    await wishlistApi.removeFromWishlist(itemId)
    success('已移除收藏', '')
    
    // 从列表中移除
    const index = wishlistItems.value.findIndex(item => item.id === itemId)
    if (index > -1) {
      wishlistItems.value.splice(index, 1)
    }
    
    // 从选中列表中移除
    const selectedIndex = selectedItems.value.indexOf(itemId)
    if (selectedIndex > -1) {
      selectedItems.value.splice(selectedIndex, 1)
    }
  } catch (err) {
    console.error('移除收藏失败:', err)
    error('移除失败', '请重试')
  }
}

// 批量移除收藏
const batchRemove = async () => {
  try {
    const promises = selectedItems.value.map(id => wishlistApi.removeFromWishlist(id))
    await Promise.all(promises)
    
    success('已移除收藏', `${selectedItems.value.length}件商品已移除`)
    
    // 从列表中移除
    wishlistItems.value = wishlistItems.value.filter(item => !selectedItems.value.includes(item.id))
    selectedItems.value = []
  } catch (err) {
    console.error('批量移除失败:', err)
    error('移除失败', '请重试')
  }
}

// 格式化日期
const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

// 生命周期
onMounted(() => {
  loadWishlist()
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