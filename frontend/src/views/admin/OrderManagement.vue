<template>
  <div class="order-management">
    <div class="page-header">
      <h1 class="text-2xl font-bold text-gray-900">订单管理</h1>
      <div class="flex space-x-2">
        <select class="px-3 py-2 border border-gray-300 rounded-md">
          <option value="">全部状态</option>
          <option value="pending">待付款</option>
          <option value="paid">已付款</option>
          <option value="shipped">已发货</option>
          <option value="delivered">已送达</option>
          <option value="cancelled">已取消</option>
        </select>
        <button class="btn btn-primary">导出订单</button>
      </div>
    </div>
    
    <div class="bg-white shadow rounded-lg">
      <div class="p-6">
        <div class="mb-4">
          <input
            type="text"
            placeholder="搜索订单号、用户名..."
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
          >
        </div>
        
        <div class="overflow-x-auto">
          <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
              <tr>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">订单号</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">用户</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">金额</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">下单时间</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
              <tr v-for="order in orders" :key="order.id">
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                  {{ order.orderNumber }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                  {{ order.userName }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                  ¥{{ order.amount }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <span :class="getStatusClass(order.status)" class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full">
                    {{ getStatusText(order.status) }}
                  </span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                  {{ order.createdAt }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <button class="text-indigo-600 hover:text-indigo-900 mr-4">查看</button>
                  <button class="text-green-600 hover:text-green-900 mr-4">处理</button>
                  <button class="text-red-600 hover:text-red-900">取消</button>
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

interface Order {
  id: number
  orderNumber: string
  userName: string
  amount: number
  status: string
  createdAt: string
}

const orders = ref<Order[]>([
  { id: 1, orderNumber: 'ORD-2025-0001', userName: '张三', amount: 299, status: 'paid', createdAt: '2025-01-01 10:30' },
  { id: 2, orderNumber: 'ORD-2025-0002', userName: '李四', amount: 459, status: 'shipped', createdAt: '2025-01-01 14:20' },
  { id: 3, orderNumber: 'ORD-2025-0003', userName: '王五', amount: 699, status: 'pending', createdAt: '2025-01-02 09:15' },
  { id: 4, orderNumber: 'ORD-2025-0004', userName: '赵六', amount: 899, status: 'delivered', createdAt: '2025-01-02 16:45' },
  { id: 5, orderNumber: 'ORD-2025-0005', userName: '钱七', amount: 359, status: 'cancelled', createdAt: '2025-01-03 11:20' }
])

const getStatusClass = (status: string) => {
  const classes = {
    pending: 'bg-yellow-100 text-yellow-800',
    paid: 'bg-blue-100 text-blue-800',
    shipped: 'bg-purple-100 text-purple-800',
    delivered: 'bg-green-100 text-green-800',
    cancelled: 'bg-red-100 text-red-800'
  }
  return classes[status as keyof typeof classes] || 'bg-gray-100 text-gray-800'
}

const getStatusText = (status: string) => {
  const texts = {
    pending: '待付款',
    paid: '已付款',
    shipped: '已发货',
    delivered: '已送达',
    cancelled: '已取消'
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