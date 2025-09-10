<template>
  <div class="payment-result-page">
    <div class="container mx-auto px-4 py-16">
      <div class="max-w-md mx-auto text-center">
        <!-- 成功图标 -->
        <div class="mx-auto flex items-center justify-center h-24 w-24 rounded-full bg-green-100 mb-6">
          <svg class="h-12 w-12 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
          </svg>
        </div>

        <!-- 成功信息 -->
        <h1 class="text-3xl font-bold text-gray-900 mb-4">支付成功！</h1>
        <p class="text-gray-600 mb-8">恭喜您，订单支付已完成，我们将尽快为您发货。</p>

        <!-- 订单信息卡片 -->
        <div v-if="order" class="bg-white border border-gray-200 rounded-lg p-6 mb-8 text-left">
          <h3 class="text-lg font-medium text-gray-900 mb-4">订单信息</h3>
          <div class="space-y-3">
            <div class="flex justify-between">
              <span class="text-gray-600">订单号</span>
              <span class="text-gray-900 font-mono">{{ order.orderNumber }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-600">支付金额</span>
              <span class="text-gray-900 font-medium">¥{{ order.totalAmount.toFixed(2) }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-600">支付时间</span>
              <span class="text-gray-900">{{ formatDate(order.updatedAt) }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-600">支付方式</span>
              <span class="text-gray-900">{{ getPaymentMethodText(payment?.paymentMethod) }}</span>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="space-y-3">
          <button
            @click="viewOrder"
            class="w-full bg-indigo-600 text-white py-3 px-4 rounded-md font-medium hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
          >
            查看订单详情
          </button>
          <button
            @click="continueShopping"
            class="w-full bg-white text-indigo-600 py-3 px-4 border border-indigo-600 rounded-md font-medium hover:bg-indigo-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
          >
            继续购物
          </button>
        </div>

        <!-- 温馨提示 -->
        <div class="mt-12 text-left bg-blue-50 border border-blue-200 rounded-lg p-4">
          <h4 class="text-sm font-medium text-blue-900 mb-2">温馨提示</h4>
          <ul class="text-sm text-blue-700 space-y-1">
            <li>• 您可以在"我的订单"中查看订单状态</li>
            <li>• 商品将在1-2个工作日内发货</li>
            <li>• 发货后将通过短信/邮件通知您</li>
            <li>• 如有问题请联系客服：400-xxx-xxxx</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderApi, type Order } from '@/api/order'
import { paymentApi, type Payment, PaymentMethod } from '@/api/payment'
import { paymentUtils } from '@/api/payment'

const route = useRoute()
const router = useRouter()

const order = ref<Order | null>(null)
const payment = ref<Payment | null>(null)

const loadOrderInfo = async () => {
  try {
    const orderId = route.query.orderId as string
    if (!orderId) {
      router.push('/orders')
      return
    }

    // 加载订单信息
    const orderResponse = await orderApi.getById(parseInt(orderId))
    order.value = orderResponse.data

    // 加载支付信息
    const paymentsResponse = await paymentApi.getPaymentsByOrderId(parseInt(orderId))
    const payments = paymentsResponse.data
    payment.value = payments.find(p => p.status === 'SUCCEEDED') || payments[0]

  } catch (err) {
    console.error('加载订单信息失败:', err)
    router.push('/orders')
  }
}

const viewOrder = () => {
  if (order.value) {
    router.push(`/orders/${order.value.id}`)
  }
}

const continueShopping = () => {
  router.push('/products')
}

const formatDate = (dateString: string): string => {
  return new Date(dateString).toLocaleString('zh-CN')
}

const getPaymentMethodText = (method?: PaymentMethod): string => {
  return method ? paymentUtils.getPaymentMethodText(method) : '未知'
}

onMounted(() => {
  loadOrderInfo()
})
</script>

<style scoped>
.payment-result-page {
  min-height: calc(100vh - 200px);
  background-color: #f9fafb;
}
</style>