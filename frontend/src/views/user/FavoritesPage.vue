<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 页面头部 -->
    <div class="bg-white shadow-sm border-b">
      <div class="container mx-auto px-4 py-6">
        <h1 class="text-3xl font-bold text-gray-900">我的收藏</h1>
        <p class="mt-2 text-gray-600">管理您收藏的商品</p>
      </div>
    </div>

    <!-- 收藏列表 -->
    <div class="container mx-auto px-4 py-8">
      <div v-if="favorites.length === 0" class="text-center py-16">
        <div class="w-24 h-24 mx-auto mb-4 bg-gray-100 rounded-full flex items-center justify-center">
          <svg class="w-12 h-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
          </svg>
        </div>
        <h3 class="text-lg font-medium text-gray-900 mb-2">暂无收藏商品</h3>
        <p class="text-gray-600 mb-6">您还没有收藏任何商品，去看看有什么好商品吧！</p>
        <RouterLink to="/products" class="inline-flex items-center px-6 py-3 bg-primary-600 text-white font-medium rounded-lg hover:bg-primary-700 transition-colors">
          去购物
        </RouterLink>
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        <div v-for="item in favorites" :key="item.id" 
             class="bg-white rounded-lg shadow-sm border border-gray-200 hover:shadow-md transition-shadow duration-200">
          <div class="aspect-square bg-gray-100 rounded-t-lg"></div>
          <div class="p-4">
            <h3 class="text-lg font-semibold text-gray-900 mb-2">{{ item.name }}</h3>
            <p class="text-gray-600 text-sm mb-3">{{ item.description }}</p>
            <div class="flex items-center justify-between">
              <span class="text-xl font-bold text-primary-600">¥{{ item.price }}</span>
              <div class="flex space-x-2">
                <button @click="removeFromFavorites(item.id)" 
                        class="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors">
                  <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 24 24">
                    <path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"></path>
                  </svg>
                </button>
                <button @click="addToCart(item)" 
                        class="px-4 py-2 bg-primary-600 text-white text-sm font-medium rounded-lg hover:bg-primary-700 transition-colors">
                  加入购物车
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface FavoriteItem {
  id: number
  name: string
  description: string
  price: number
  image: string
}

const favorites = ref<FavoriteItem[]>([
  {
    id: 1,
    name: '经典白衬衫',
    description: '纯棉材质，舒适透气',
    price: 299,
    image: ''
  },
  {
    id: 2,
    name: '商务西装套装',
    description: '正式场合必备',
    price: 1299,
    image: ''
  }
])

const removeFromFavorites = (id: number) => {
  const index = favorites.value.findIndex(item => item.id === id)
  if (index > -1) {
    favorites.value.splice(index, 1)
  }
}

const addToCart = (item: FavoriteItem) => {
  console.log('添加到购物车:', item)
  // TODO: 实现添加到购物车逻辑
}
</script>