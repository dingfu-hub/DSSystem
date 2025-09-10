<template>
  <div class="system-settings">
    <div class="page-header">
      <h1 class="text-2xl font-bold text-gray-900">系统设置</h1>
      <button class="btn btn-primary" @click="saveSettings">保存设置</button>
    </div>
    
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <!-- 基础设置 -->
      <div class="bg-white shadow rounded-lg">
        <div class="p-6">
          <h2 class="text-lg font-medium text-gray-900 mb-4">基础设置</h2>
          
          <form class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700">站点名称</label>
              <input v-model="settings.siteName" type="text" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md">
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700">站点描述</label>
              <textarea v-model="settings.siteDescription" rows="3" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md"></textarea>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700">默认语言</label>
              <select v-model="settings.defaultLanguage" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md">
                <option value="zh-CN">中文(简体)</option>
                <option value="en-US">English</option>
                <option value="ja-JP">日本語</option>
                <option value="ko-KR">한국어</option>
              </select>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700">默认货币</label>
              <select v-model="settings.defaultCurrency" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md">
                <option value="CNY">人民币 (¥)</option>
                <option value="USD">美元 ($)</option>
                <option value="EUR">欧元 (€)</option>
                <option value="JPY">日元 (¥)</option>
              </select>
            </div>
          </form>
        </div>
      </div>
      
      <!-- 支付设置 -->
      <div class="bg-white shadow rounded-lg">
        <div class="p-6">
          <h2 class="text-lg font-medium text-gray-900 mb-4">支付设置</h2>
          
          <div class="space-y-4">
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-sm font-medium text-gray-900">支付宝</h3>
                <p class="text-sm text-gray-500">支持支付宝支付</p>
              </div>
              <input v-model="settings.paymentMethods.alipay" type="checkbox" class="h-4 w-4 text-blue-600">
            </div>
            
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-sm font-medium text-gray-900">微信支付</h3>
                <p class="text-sm text-gray-500">支持微信支付</p>
              </div>
              <input v-model="settings.paymentMethods.wechat" type="checkbox" class="h-4 w-4 text-blue-600">
            </div>
            
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-sm font-medium text-gray-900">PayPal</h3>
                <p class="text-sm text-gray-500">支持PayPal支付</p>
              </div>
              <input v-model="settings.paymentMethods.paypal" type="checkbox" class="h-4 w-4 text-blue-600">
            </div>
            
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-sm font-medium text-gray-900">Stripe</h3>
                <p class="text-sm text-gray-500">支持信用卡支付</p>
              </div>
              <input v-model="settings.paymentMethods.stripe" type="checkbox" class="h-4 w-4 text-blue-600">
            </div>
          </div>
        </div>
      </div>
      
      <!-- 邮件设置 -->
      <div class="bg-white shadow rounded-lg">
        <div class="p-6">
          <h2 class="text-lg font-medium text-gray-900 mb-4">邮件设置</h2>
          
          <form class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700">SMTP服务器</label>
              <input v-model="settings.email.smtpHost" type="text" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md">
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700">SMTP端口</label>
              <input v-model="settings.email.smtpPort" type="number" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md">
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700">发件人邮箱</label>
              <input v-model="settings.email.fromEmail" type="email" class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md">
            </div>
            
            <div class="flex items-center">
              <input v-model="settings.email.enableSSL" type="checkbox" class="h-4 w-4 text-blue-600">
              <label class="ml-2 block text-sm text-gray-900">启用SSL</label>
            </div>
          </form>
        </div>
      </div>
      
      <!-- AI设置 -->
      <div class="bg-white shadow rounded-lg">
        <div class="p-6">
          <h2 class="text-lg font-medium text-gray-900 mb-4">AI设置</h2>
          
          <div class="space-y-4">
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-sm font-medium text-gray-900">智能推荐</h3>
                <p class="text-sm text-gray-500">基于用户行为的商品推荐</p>
              </div>
              <input v-model="settings.ai.enableRecommendation" type="checkbox" class="h-4 w-4 text-blue-600">
            </div>
            
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-sm font-medium text-gray-900">自动翻译</h3>
                <p class="text-sm text-gray-500">商品信息自动翻译</p>
              </div>
              <input v-model="settings.ai.enableTranslation" type="checkbox" class="h-4 w-4 text-blue-600">
            </div>
            
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-sm font-medium text-gray-900">智能客服</h3>
                <p class="text-sm text-gray-500">AI客服机器人</p>
              </div>
              <input v-model="settings.ai.enableChatbot" type="checkbox" class="h-4 w-4 text-blue-600">
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const settings = ref({
  siteName: '全球服装电商',
  siteDescription: '企业级跨境电商平台，支持ToB批发与ToC零售双业务模式',
  defaultLanguage: 'zh-CN',
  defaultCurrency: 'CNY',
  paymentMethods: {
    alipay: true,
    wechat: true,
    paypal: true,
    stripe: false
  },
  email: {
    smtpHost: 'smtp.gmail.com',
    smtpPort: 587,
    fromEmail: 'noreply@globalfashion.com',
    enableSSL: true
  },
  ai: {
    enableRecommendation: true,
    enableTranslation: true,
    enableChatbot: false
  }
})

const saveSettings = () => {
  console.log('保存设置...', settings.value)
  // 这里调用API保存设置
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