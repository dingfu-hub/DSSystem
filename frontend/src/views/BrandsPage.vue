<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 页面头部 -->
    <div class="bg-white shadow-sm border-b">
      <div class="container mx-auto px-4 py-6">
        <h1 class="text-3xl font-bold text-gray-900">品牌专区</h1>
        <p class="mt-2 text-gray-600">发现全球精选时尚品牌</p>
      </div>
    </div>

    <!-- 品牌网格 -->
    <div class="container mx-auto px-4 py-8">
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        <div v-for="brand in brands" :key="brand.id" 
             class="bg-white rounded-lg shadow-sm border border-gray-200 hover:shadow-md transition-shadow duration-200 cursor-pointer">
          <div class="p-6">
            <div class="w-16 h-16 mx-auto mb-4 bg-gray-100 rounded-lg flex items-center justify-center">
              <span class="text-2xl">{{ brand.logo }}</span>
            </div>
            <h3 class="text-lg font-semibold text-center text-gray-900 mb-2">{{ brand.name }}</h3>
            <p class="text-sm text-gray-600 text-center mb-2">{{ brand.country }}</p>
            <p class="text-xs text-gray-500 text-center">{{ brand.productCount }}+ 商品</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface Brand {
  id: number
  name: string
  logo: string
  country: string
  productCount: number
}

const brands = ref<Brand[]>([
  { id: 1, name: 'Nike', logo: '✔️', country: '美国', productCount: 245 },
  { id: 2, name: 'Adidas', logo: '👟', country: '德国', productCount: 198 },
  { id: 3, name: 'Zara', logo: '👔', country: '西班牙', productCount: 312 },
  { id: 4, name: 'H&M', logo: '👗', country: '瑞典', productCount: 267 },
  { id: 5, name: 'Uniqlo', logo: '👕', country: '日本', productCount: 189 },
  { id: 6, name: 'Gucci', logo: '💼', country: '意大利', productCount: 98 },
  { id: 7, name: 'Louis Vuitton', logo: '👜', country: '法国', productCount: 156 },
  { id: 8, name: 'Chanel', logo: '💄', country: '法国', productCount: 87 }
])
</script>