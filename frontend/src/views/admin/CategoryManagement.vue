<template>
  <div class="category-management">
    <div class="page-header">
      <h1 class="text-2xl font-bold text-gray-900">分类管理</h1>
      <button class="btn btn-primary">添加分类</button>
    </div>
    
    <div class="bg-white shadow rounded-lg">
      <div class="p-6">
        <div class="mb-4">
          <input
            type="text"
            placeholder="搜索分类..."
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
          >
        </div>
        
        <div class="overflow-x-auto">
          <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
              <tr>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">分类名称</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">图标</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">商品数量</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
              <tr v-for="category in categories" :key="category.id">
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                  {{ category.name }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                  {{ category.icon }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                  {{ category.count }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full bg-green-100 text-green-800">
                    启用
                  </span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <button class="text-indigo-600 hover:text-indigo-900 mr-4">编辑</button>
                  <button class="text-red-600 hover:text-red-900">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface Category {
  id: number
  name: string
  icon: string
  count: number
  status: string
}

const categories = ref<Category[]>([
  { id: 1, name: '男装', icon: '👕', count: 1250, status: 'active' },
  { id: 2, name: '女装', icon: '👗', count: 2180, status: 'active' },
  { id: 3, name: '童装', icon: '👶', count: 980, status: 'active' },
  { id: 4, name: '运动鞋', icon: '👟', count: 650, status: 'active' },
  { id: 5, name: '正装鞋', icon: '👞', count: 420, status: 'active' },
  { id: 6, name: '配饰', icon: '👒', count: 1680, status: 'active' }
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
</style>