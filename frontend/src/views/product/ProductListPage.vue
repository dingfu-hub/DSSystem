<template>
  <div class="min-h-screen bg-gray-50">
    <!-- Enterprise Header -->
    <div class="bg-gradient-to-r from-brand-900 to-brand-800 text-white">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div class="text-center">
          <h1 class="text-4xl lg:text-5xl font-bold mb-4">商品中心</h1>
          <p class="text-xl text-white/80 max-w-2xl mx-auto">
            精选全球优质服装品牌，为企业和个人客户提供专业服装解决方案
          </p>
          
          <!-- Search Bar -->
          <div class="mt-8 max-w-2xl mx-auto">
            <div class="relative">
              <input 
                type="text" 
                placeholder="搜索商品、品牌或分类..."
                class="w-full pl-12 pr-6 py-4 bg-white/10 backdrop-blur-sm border border-white/20 rounded-xl text-white placeholder-white/70 focus:ring-2 focus:ring-commerce-400 focus:border-commerce-400 transition-all duration-200"
              />
              <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none">
                <svg class="h-6 w-6 text-white/70" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
                </svg>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Filters & Categories -->
    <div class="bg-white border-b border-gray-200 sticky top-0 z-40">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
        <div class="flex flex-wrap items-center gap-4">
          <!-- Category Filters -->
          <div class="flex gap-2 flex-wrap">
            <button 
              v-for="category in categories" 
              :key="category.id"
              class="px-4 py-2 border border-gray-300 rounded-lg hover:border-primary-500 hover:bg-primary-50 transition-colors text-sm font-medium text-brand-700"
              :class="{ 'bg-primary-50 border-primary-500 text-primary-700': category.active }"
            >
              {{ category.name }}
            </button>
          </div>
          
          <!-- Sort Options -->
          <div class="ml-auto flex items-center gap-4">
            <select class="px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-primary-500 focus:border-primary-500">
              <option>最新上架</option>
              <option>价格从低到高</option>
              <option>价格从高到低</option>
              <option>热销推荐</option>
              <option>评分最高</option>
            </select>
            
            <div class="flex border border-gray-300 rounded-lg overflow-hidden">
              <button class="p-2 bg-primary-50 text-primary-600 border-r border-gray-300">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z"></path>
                </svg>
              </button>
              <button class="p-2 text-brand-600">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 10h16M4 14h16M4 18h16"></path>
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Products Grid -->
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div class="mb-6">
        <div class="flex items-center justify-between">
          <h2 class="text-2xl font-semibold text-brand-900">全部商品</h2>
          <p class="text-brand-600">共找到 {{ totalProducts }} 件商品</p>
        </div>
      </div>
      
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        <!-- Product Cards using Enterprise Components -->
        <ProductCard 
          v-for="product in products" 
          :key="product.id" 
          :product="product"
          @quickView="handleQuickView(product)"
          @toggleWishlist="handleToggleWishlist(product)"
          @addToCart="handleAddToCart(product)"
        />
      </div>
      
      <!-- Pagination -->
      <div class="mt-12 flex justify-center">
        <div class="flex items-center gap-2">
          <button class="px-3 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors text-sm">
            上一页
          </button>
          <button 
            v-for="page in 5" 
            :key="page"
            class="px-3 py-2 border border-gray-300 rounded-lg transition-colors text-sm"
            :class="page === 1 ? 'bg-primary-600 text-white border-primary-600' : 'hover:bg-gray-50'"
          >
            {{ page }}
          </button>
          <button class="px-3 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors text-sm">
            下一页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import ProductCard from '@/components/enterprise/ProductCard.vue'

// 分类筛选
const categories = ref([
  { id: 'all', name: '全部分类', active: true },
  { id: 'business', name: '商务正装', active: false },
  { id: 'casual', name: '休闲服装', active: false },
  { id: 'sports', name: '运动装备', active: false },
  { id: 'accessories', name: '时尚配饰', active: false },
  { id: 'children', name: '童装系列', active: false }
])

// 商品数据
const products = ref([
  {
    id: 1,
    name: '高端商务西装套装',
    category: '商务正装',
    price: 1599,
    originalPrice: 2199,
    rating: 5,
    reviews: 126,
    badge: '热销',
    discount: 20,
    iconPath: 'M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z'
  },
  {
    id: 2,
    name: '时尚商务衬衫',
    category: '商务正装',
    price: 459,
    rating: 4,
    reviews: 89,
    badge: '新品',
    iconPath: 'M12 14l9-5-9-5-9 5 9 5z M12 14l6.16-3.422a12.083 12.083 0 01.665 6.479A11.952 11.952 0 0012 20.055a11.952 11.952 0 00-6.824-2.998 12.078 12.078 0 01.665-6.479L12 14z'
  },
  {
    id: 3,
    name: '专业运动套装',
    category: '运动装备',
    price: 699,
    rating: 5,
    reviews: 203,
    iconPath: 'M13 10V3L4 14h7v7l9-11h-7z'
  },
  {
    id: 4,
    name: '舒适休闲外套',
    category: '休闲服装',
    price: 899,
    originalPrice: 1199,
    rating: 4,
    reviews: 157,
    badge: '限时优惠',
    discount: 25,
    iconPath: 'M12 14l9-5-9-5-9 5 9 5z M12 14l6.16-3.422a12.083 12.083 0 01.665 6.479A11.952 11.952 0 0012 20.055a11.952 11.952 0 00-6.824-2.998 12.078 12.078 0 01.665-6.479L12 14z'
  },
  {
    id: 5,
    name: '经典牛仔裤',
    category: '休闲服装',
    price: 359,
    rating: 4,
    reviews: 94,
    iconPath: 'M12 14l9-5-9-5-9 5 9 5z'
  },
  {
    id: 6,
    name: '时尚皮带套装',
    category: '时尚配饰',
    price: 199,
    rating: 5,
    reviews: 67,
    badge: '推荐',
    iconPath: 'M5 3a2 2 0 00-2 2v2a2 2 0 002 2h2a2 2 0 002-2V5a2 2 0 00-2-2H5z'
  },
  {
    id: 7,
    name: '儿童卡通T恤',
    category: '童装系列',
    price: 89,
    originalPrice: 129,
    rating: 4,
    reviews: 45,
    discount: 30,
    iconPath: 'M7 4V2a1 1 0 011-1h4a1 1 0 011 1v2h4a1 1 0 011 1v2a1 1 0 01-1 1h-1v10a2 2 0 01-2 2H6a2 2 0 01-2-2V8H3a1 1 0 01-1-1V5a1 1 0 011-1h4z'
  },
  {
    id: 8,
    name: '专业跑步鞋',
    category: '运动装备',
    price: 599,
    rating: 5,
    reviews: 178,
    badge: '热销',
    iconPath: 'M13 10V3L4 14h7v7l9-11h-7z'
  }
])

// 商品总数
const totalProducts = computed(() => products.value.length)

// 事件处理函数
const handleQuickView = (product: any) => {
  console.log('Quick view product:', product)
  // 实现快速查看逻辑
}

const handleToggleWishlist = (product: any) => {
  console.log('Toggle wishlist for product:', product)
  // 实现收藏切换逻辑
}

const handleAddToCart = (product: any) => {
  console.log('Add to cart product:', product)
  // 实现加入购物车逻辑
}
</script>