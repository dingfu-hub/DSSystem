<template>
  <div class="brand-management">
    <div class="page-header">
      <h1 class="text-2xl font-bold text-gray-900">品牌管理</h1>
      <button class="btn btn-primary">添加品牌</button>
    </div>
    
    <div class="bg-white shadow rounded-lg">
      <div class="p-6">
        <div class="mb-4">
          <input
            type="text"
            placeholder="搜索品牌..."
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
          >
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div v-for="brand in brands" :key="brand.id" class="brand-card">
            <div class="p-4">
              <div class="flex items-center space-x-3">
                <div class="flex-shrink-0">
                  <div class="w-12 h-12 bg-gray-100 rounded-lg flex items-center justify-center">
                    <span class="text-xl">{{ brand.logo }}</span>
                  </div>
                </div>
                <div class="flex-1">
                  <h3 class="text-sm font-medium text-gray-900">{{ brand.name }}</h3>
                  <p class="text-sm text-gray-500">{{ brand.country }}</p>
                </div>
              </div>
              <div class="mt-4">
                <div class="text-sm text-gray-500">
                  商品数量: <span class="font-medium text-gray-900">{{ brand.productCount }}</span>
                </div>
                <div class="flex justify-between items-center mt-2">
                  <span class="px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                    {{ brand.status }}
                  </span>
                  <div class="flex space-x-2">
                    <button class="text-indigo-600 hover:text-indigo-900 text-sm">编辑</button>
                    <button class="text-red-600 hover:text-red-900 text-sm">删除</button>
                  </div>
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
import { ref } from 'vue'

interface Brand {
  id: number
  name: string
  logo: string
  country: string
  productCount: number
  status: string
}

const brands = ref<Brand[]>([
  { id: 1, name: 'Nike', logo: '✔️', country: '美国', productCount: 245, status: '启用' },
  { id: 2, name: 'Adidas', logo: '👟', country: '德国', productCount: 198, status: '启用' },
  { id: 3, name: 'Zara', logo: '👔', country: '西班牙', productCount: 312, status: '启用' },
  { id: 4, name: 'H&M', logo: '👗', country: '瑞典', productCount: 267, status: '启用' },
  { id: 5, name: 'Uniqlo', logo: '👕', country: '日本', productCount: 189, status: '启用' },
  { id: 6, name: 'Gucci', logo: '💼', country: '意大利', productCount: 98, status: '启用' }
])
</script>

<style scoped>
.page-header {
  @apply flex justify-between items-center mb-6;
}

.btn {
  @apply px-4 py-2 rounded-md font-medium transition-colors;
}

.btn-primary {
  @apply bg-blue-600 text-white hover:bg-blue-700;
}

.brand-card {
  @apply bg-white border border-gray-200 rounded-lg hover:shadow-md transition-shadow;
}
</style>