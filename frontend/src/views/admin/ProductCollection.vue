<template>
  <div class="product-collection">
    <div class="page-header">
      <h1 class="text-2xl font-bold text-gray-900">产品采集</h1>
      <button class="btn btn-primary" @click="startCollection">开始采集</button>
    </div>
    
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <!-- 采集配置 -->
      <div class="bg-white shadow rounded-lg">
        <div class="p-6">
          <h2 class="text-lg font-medium text-gray-900 mb-4">采集配置</h2>
          
          <form class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700">目标平台</label>
              <select v-model="collectionConfig.platform" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md">
                <option value="amazon">Amazon</option>
                <option value="alibaba">阿里巴巴</option>
                <option value="taobao">淘宝</option>
                <option value="1688">1688</option>
              </select>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700">商品分类</label>
              <select v-model="collectionConfig.category" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md">
                <option value="clothing">服装</option>
                <option value="shoes">鞋类</option>
                <option value="accessories">配饰</option>
              </select>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700">关键词</label>
              <input v-model="collectionConfig.keywords" type="text" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md" placeholder="输入搜索关键词">
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700">采集数量</label>
              <input v-model="collectionConfig.count" type="number" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md" min="1" max="1000">
            </div>
            
            <div class="flex items-center">
              <input v-model="collectionConfig.autoTranslate" type="checkbox" class="h-4 w-4 text-blue-600">
              <label class="ml-2 block text-sm text-gray-900">自动翻译</label>
            </div>
          </form>
        </div>
      </div>
      
      <!-- 采集状态 -->
      <div class="bg-white shadow rounded-lg">
        <div class="p-6">
          <h2 class="text-lg font-medium text-gray-900 mb-4">采集状态</h2>
          
          <div class="space-y-4">
            <div class="flex justify-between items-center">
              <span class="text-sm text-gray-500">当前状态</span>
              <span :class="getStatusClass(collectionStatus.status)" class="px-2 py-1 text-xs font-semibold rounded-full">
                {{ getStatusText(collectionStatus.status) }}
              </span>
            </div>
            
            <div class="flex justify-between items-center">
              <span class="text-sm text-gray-500">已采集</span>
              <span class="text-sm font-medium text-gray-900">{{ collectionStatus.collected }} / {{ collectionStatus.total }}</span>
            </div>
            
            <div class="flex justify-between items-center">
              <span class="text-sm text-gray-500">成功率</span>
              <span class="text-sm font-medium text-gray-900">{{ collectionStatus.successRate }}%</span>
            </div>
            
            <div class="w-full bg-gray-200 rounded-full h-2">
              <div class="bg-blue-600 h-2 rounded-full" :style="{ width: collectionStatus.progress + '%' }"></div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 采集历史 -->
    <div class="mt-6 bg-white shadow rounded-lg">
      <div class="p-6">
        <h2 class="text-lg font-medium text-gray-900 mb-4">采集历史</h2>
        
        <div class="overflow-x-auto">
          <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
              <tr>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">任务ID</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">平台</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">关键词</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">采集数量</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">创建时间</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
              <tr v-for="task in collectionTasks" :key="task.id">
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ task.id }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ task.platform }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ task.keywords }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ task.count }}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <span :class="getStatusClass(task.status)" class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full">
                    {{ getStatusText(task.status) }}
                  </span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ task.createdAt }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <button class="text-indigo-600 hover:text-indigo-900 mr-4">查看</button>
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

const collectionConfig = ref({
  platform: 'amazon',
  category: 'clothing',
  keywords: '',
  count: 100,
  autoTranslate: true
})

const collectionStatus = ref({
  status: 'idle',
  collected: 0,
  total: 0,
  successRate: 0,
  progress: 0
})

const collectionTasks = ref([
  {
    id: 'TASK-001',
    platform: 'Amazon',
    keywords: '夏季连衣裙',
    count: 100,
    status: 'completed',
    createdAt: '2025-01-01 10:30'
  },
  {
    id: 'TASK-002',
    platform: '阿里巴巴',
    keywords: '运动鞋',
    count: 200,
    status: 'running',
    createdAt: '2025-01-02 14:20'
  },
  {
    id: 'TASK-003',
    platform: '淘宝',
    keywords: '男士T恤',
    count: 150,
    status: 'failed',
    createdAt: '2025-01-03 09:15'
  }
])

const startCollection = () => {
  collectionStatus.value.status = 'running'
  collectionStatus.value.total = collectionConfig.value.count
  // 模拟采集过程
  console.log('开始采集...', collectionConfig.value)
}

const getStatusClass = (status: string) => {
  const classes = {
    idle: 'bg-gray-100 text-gray-800',
    running: 'bg-blue-100 text-blue-800',
    completed: 'bg-green-100 text-green-800',
    failed: 'bg-red-100 text-red-800'
  }
  return classes[status as keyof typeof classes] || 'bg-gray-100 text-gray-800'
}

const getStatusText = (status: string) => {
  const texts = {
    idle: '空闲',
    running: '运行中',
    completed: '已完成',
    failed: '失败'
  }
  return texts[status as keyof typeof texts] || status
}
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