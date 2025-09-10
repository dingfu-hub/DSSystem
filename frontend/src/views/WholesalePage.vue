<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 页面头部 -->
    <div class="bg-gradient-to-r from-primary-600 to-primary-700 text-white">
      <div class="container mx-auto px-4 py-12">
        <h1 class="text-4xl font-bold mb-4">企业采购</h1>
        <p class="text-xl opacity-90">为企业客户提供专业的批量采购服务</p>
      </div>
    </div>

    <!-- 企业采购优势 -->
    <div class="container mx-auto px-4 py-16">
      <div class="text-center mb-12">
        <h2 class="text-3xl font-bold text-gray-900 mb-4">企业采购优势</h2>
        <p class="text-gray-600 max-w-2xl mx-auto">专业的企业服务团队，为您提供一站式采购解决方案</p>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
        <div v-for="advantage in advantages" :key="advantage.id" 
             class="bg-white rounded-lg shadow-sm border border-gray-200 p-6 text-center hover:shadow-md transition-shadow duration-200">
          <div class="w-16 h-16 mx-auto mb-4 bg-primary-100 rounded-lg flex items-center justify-center">
            <span class="text-2xl">{{ advantage.icon }}</span>
          </div>
          <h3 class="text-lg font-semibold text-gray-900 mb-2">{{ advantage.title }}</h3>
          <p class="text-gray-600">{{ advantage.description }}</p>
        </div>
      </div>
    </div>

    <!-- 采购流程 -->
    <div class="bg-white py-16">
      <div class="container mx-auto px-4">
        <div class="text-center mb-12">
          <h2 class="text-3xl font-bold text-gray-900 mb-4">采购流程</h2>
          <p class="text-gray-600">简单四步，完成企业采购</p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-4 gap-8">
          <div v-for="(step, index) in steps" :key="step.id" class="text-center">
            <div class="relative">
              <div class="w-16 h-16 mx-auto mb-4 bg-primary-600 rounded-full flex items-center justify-center text-white font-bold text-lg">
                {{ index + 1 }}
              </div>
              <div v-if="index < steps.length - 1" 
                   class="hidden md:block absolute top-8 left-1/2 w-full h-0.5 bg-gray-300 transform translate-x-1/2"></div>
            </div>
            <h3 class="text-lg font-semibold text-gray-900 mb-2">{{ step.title }}</h3>
            <p class="text-gray-600">{{ step.description }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 联系我们 -->
    <div class="bg-gray-50 py-16">
      <div class="container mx-auto px-4">
        <div class="max-w-4xl mx-auto">
          <div class="text-center mb-12">
            <h2 class="text-3xl font-bold text-gray-900 mb-4">联系我们</h2>
            <p class="text-gray-600">专业团队随时为您服务</p>
          </div>

          <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
            <!-- 联系信息 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-8">
              <h3 class="text-xl font-semibold text-gray-900 mb-6">联系方式</h3>
              <div class="space-y-4">
                <div class="flex items-center">
                  <div class="w-8 h-8 bg-primary-100 rounded-lg flex items-center justify-center mr-3">
                    <span>📞</span>
                  </div>
                  <div>
                    <p class="font-medium text-gray-900">客服热线</p>
                    <p class="text-gray-600">400-888-9999</p>
                  </div>
                </div>
                <div class="flex items-center">
                  <div class="w-8 h-8 bg-primary-100 rounded-lg flex items-center justify-center mr-3">
                    <span>✉️</span>
                  </div>
                  <div>
                    <p class="font-medium text-gray-900">邮箱</p>
                    <p class="text-gray-600">wholesale@globalfashion.com</p>
                  </div>
                </div>
                <div class="flex items-center">
                  <div class="w-8 h-8 bg-primary-100 rounded-lg flex items-center justify-center mr-3">
                    <span>🕒</span>
                  </div>
                  <div>
                    <p class="font-medium text-gray-900">服务时间</p>
                    <p class="text-gray-600">周一至周日 9:00-18:00</p>
                  </div>
                </div>
              </div>
            </div>

            <!-- 联系表单 -->
            <div class="bg-white rounded-lg shadow-sm border border-gray-200 p-8">
              <h3 class="text-xl font-semibold text-gray-900 mb-6">留言咨询</h3>
              <form @submit.prevent="submitForm" class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">公司名称</label>
                  <input v-model="form.company" type="text" 
                         class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                         required>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">联系人</label>
                  <input v-model="form.contact" type="text" 
                         class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                         required>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">联系电话</label>
                  <input v-model="form.phone" type="tel" 
                         class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                         required>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">采购需求</label>
                  <textarea v-model="form.message" rows="4" 
                            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                            placeholder="请描述您的采购需求..."></textarea>
                </div>
                <button type="submit" 
                        class="w-full bg-primary-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-primary-700 transition-colors duration-200">
                  提交咨询
                </button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface Advantage {
  id: number
  title: string
  description: string
  icon: string
}

interface Step {
  id: number
  title: string
  description: string
}

interface ContactForm {
  company: string
  contact: string
  phone: string
  message: string
}

const advantages = ref<Advantage[]>([
  {
    id: 1,
    title: '批量优惠',
    description: '根据采购数量提供阶梯式优惠价格，量大从优',
    icon: '💰'
  },
  {
    id: 2,
    title: '专属服务',
    description: '配备专业客户经理，提供一对一服务支持',
    icon: '👥'
  },
  {
    id: 3,
    title: '定制方案',
    description: '根据企业需求定制专属采购方案和产品',
    icon: '⚙️'
  },
  {
    id: 4,
    title: '快速配送',
    description: '优先配送服务，确保货物及时到达',
    icon: '🚚'
  },
  {
    id: 5,
    title: '质量保证',
    description: '严格质检流程，确保每批货物质量',
    icon: '✅'
  },
  {
    id: 6,
    title: '灵活结算',
    description: '支持多种结算方式，账期灵活',
    icon: '💳'
  }
])

const steps = ref<Step[]>([
  {
    id: 1,
    title: '需求咨询',
    description: '联系我们，描述您的采购需求'
  },
  {
    id: 2,
    title: '方案制定',
    description: '专业团队为您制定采购方案'
  },
  {
    id: 3,
    title: '确认下单',
    description: '确认方案后签订采购合同'
  },
  {
    id: 4,
    title: '配送交付',
    description: '按时配送，确保货物安全到达'
  }
])

const form = ref<ContactForm>({
  company: '',
  contact: '',
  phone: '',
  message: ''
})

const submitForm = () => {
  // 这里添加表单提交逻辑
  console.log('提交表单:', form.value)
  alert('咨询提交成功，我们会尽快联系您！')
  
  // 重置表单
  form.value = {
    company: '',
    contact: '',
    phone: '',
    message: ''
  }
}
</script>