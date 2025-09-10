<template>
  <div class="min-h-screen bg-white">
    <!-- Enterprise Hero Section -->
    <section class="relative bg-gradient-to-br from-brand-900 via-brand-800 to-primary-900 text-white overflow-hidden">
      <!-- Background Pattern -->
      <div class="absolute inset-0 opacity-50" style="background-image: url('data:image/svg+xml,%3Csvg width=&quot;60&quot; height=&quot;60&quot; viewBox=&quot;0 0 60 60&quot; xmlns=&quot;http://www.w3.org/2000/svg&quot;%3E%3Cg fill=&quot;none&quot; fill-rule=&quot;evenodd&quot;%3E%3Cg fill=&quot;%23ffffff&quot; fill-opacity=&quot;0.03&quot;%3E%3Cpath d=&quot;m36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z&quot;/%3E%3C/g%3E%3C/g%3E%3C/svg%3E')"></div>
      
      <div class="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-24 lg:py-32">
        <div class="text-center">
          <!-- Brand Logo -->
          <div class="flex justify-center mb-8">
            <div class="w-20 h-20 bg-gradient-to-br from-commerce-400 to-commerce-500 rounded-2xl flex items-center justify-center shadow-enterprise-xl">
              <svg class="w-10 h-10 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-4m-5 0H9m0 0H5m4 0v-2a2 2 0 011-1h2a2 2 0 011 1v2m-6 0v-2a2 2 0 012-2h2a2 2 0 012 2v2"></path>
              </svg>
            </div>
          </div>
          
          <h1 class="text-5xl lg:text-7xl font-bold mb-6 leading-tight">
            关于
            <span class="bg-gradient-to-r from-commerce-400 to-commerce-500 bg-clip-text text-transparent">GlobalFashion</span>
          </h1>
          
          <p class="text-xl lg:text-2xl text-white/80 mb-8 max-w-4xl mx-auto leading-relaxed">
            作为全球领先的服装综合服务商，我们致力于为企业和个人客户<br>
            提供最优质的服装解决方案和专业服务。
          </p>
          
          <!-- Stats -->
          <div class="grid grid-cols-2 md:grid-cols-4 gap-8 max-w-3xl mx-auto">
            <div class="text-center">
              <div class="text-3xl lg:text-4xl font-bold text-commerce-400">15+</div>
              <div class="text-white/70 text-sm">年行业经验</div>
            </div>
            <div class="text-center">
              <div class="text-3xl lg:text-4xl font-bold text-commerce-400">500K+</div>
              <div class="text-white/70 text-sm">全球客户</div>
            </div>
            <div class="text-center">
              <div class="text-3xl lg:text-4xl font-bold text-commerce-400">50+</div>
              <div class="text-white/70 text-sm">国家地区</div>
            </div>
            <div class="text-center">
              <div class="text-3xl lg:text-4xl font-bold text-commerce-400">99.9%</div>
              <div class="text-white/70 text-sm">客户满意度</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Company Story -->
    <section class="py-24 bg-gray-50">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="grid lg:grid-cols-2 gap-16 items-center">
          <!-- Content -->
          <div>
            <h2 class="text-4xl font-bold text-brand-900 mb-6">我们的故事</h2>
            <div class="space-y-6 text-lg text-brand-700 leading-relaxed">
              <p>
                GlobalFashion 成立于 2009 年，从一个小型服装工作室起步，
                经过十多年的发展，已成为全球知名的服装综合服务商。
              </p>
              <p>
                我们始终坚持“品质第一、服务至上”的经营理念，
                通过不断创新和优化，为客户提供超出期望的产品和服务。
              </p>
              <p>
                今天，GlobalFashion 已在全球 50 多个国家和地区设立了服务网点，
                服务超过 50 万家企业和个人客户。
              </p>
            </div>
            
            <!-- Key Achievements -->
            <div class="mt-8 grid grid-cols-2 gap-6">
              <div class="bg-white p-6 rounded-xl shadow-enterprise">
                <div class="flex items-center mb-3">
                  <div class="w-10 h-10 bg-commerce-100 rounded-lg flex items-center justify-center">
                    <svg class="w-6 h-6 text-commerce-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path>
                    </svg>
                  </div>
                  <h3 class="ml-3 text-lg font-semibold text-brand-900">ISO 认证</h3>
                </div>
                <p class="text-brand-600">已通过 ISO 9001 质量管理体系认证</p>
              </div>
              
              <div class="bg-white p-6 rounded-xl shadow-enterprise">
                <div class="flex items-center mb-3">
                  <div class="w-10 h-10 bg-primary-100 rounded-lg flex items-center justify-center">
                    <svg class="w-6 h-6 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1"></path>
                    </svg>
                  </div>
                  <h3 class="ml-3 text-lg font-semibold text-brand-900">年收入</h3>
                </div>
                <p class="text-brand-600">超过 10 亿人民币年营业收入</p>
              </div>
            </div>
          </div>
          
          <!-- Visual -->
          <div class="relative">
            <div class="aspect-square bg-gradient-to-br from-gray-100 to-gray-200 rounded-2xl flex items-center justify-center shadow-enterprise-xl">
              <svg class="w-32 h-32 text-brand-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="0.5" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-4m-5 0H9m0 0H5m4 0v-2a2 2 0 011-1h2a2 2 0 011 1v2m-6 0v-2a2 2 0 012-2h2a2 2 0 012 2v2"></path>
              </svg>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Our Mission & Values -->
    <section class="py-24 bg-white">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="text-center mb-16">
          <h2 class="text-4xl font-bold text-brand-900 mb-6">使命与价值观</h2>
          <p class="text-xl text-brand-600 max-w-3xl mx-auto">
            我们的使命是为全球客户提供最优质的服装产品和服务，
            让每一个人都能找到适合自己的风格和品味。
          </p>
        </div>
        
        <div class="grid md:grid-cols-2 lg:grid-cols-3 gap-8">
          <!-- Mission Items -->
          <div v-for="mission in missions" :key="mission.id" class="text-center group">
            <div class="w-16 h-16 bg-gradient-to-br from-primary-100 to-primary-200 rounded-2xl flex items-center justify-center mx-auto mb-6 group-hover:from-primary-500 group-hover:to-primary-600 transition-all duration-300 shadow-enterprise">
              <svg class="w-8 h-8 text-primary-600 group-hover:text-white transition-colors duration-300" 
                   fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="mission.iconPath"></path>
              </svg>
            </div>
            <h3 class="text-xl font-semibold text-brand-900 mb-4">{{ mission.title }}</h3>
            <p class="text-brand-600 leading-relaxed">{{ mission.description }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Team & Leadership -->
    <section class="py-24 bg-gradient-to-br from-gray-50 to-white">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="text-center mb-16">
          <h2 class="text-4xl font-bold text-brand-900 mb-6">核心团队</h2>
          <p class="text-xl text-brand-600 max-w-3xl mx-auto">
            我们拥有一支经验丰富、专业精湛的团队，
            为客户提供全方位的服装解决方案。
          </p>
        </div>
        
        <div class="grid md:grid-cols-2 lg:grid-cols-4 gap-8">
          <div v-for="member in teamMembers" :key="member.id" 
               class="bg-white rounded-2xl p-8 shadow-enterprise hover:shadow-enterprise-lg transition-all duration-300 text-center group">
            <div class="w-20 h-20 bg-gradient-to-br from-gray-200 to-gray-300 rounded-full mx-auto mb-6 flex items-center justify-center group-hover:from-primary-200 group-hover:to-primary-300 transition-all duration-300">
              <svg class="w-10 h-10 text-gray-600 group-hover:text-primary-600 transition-colors duration-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
              </svg>
            </div>
            <h3 class="text-lg font-semibold text-brand-900 mb-1">{{ member.name }}</h3>
            <p class="text-primary-600 font-medium mb-3">{{ member.position }}</p>
            <p class="text-sm text-brand-600 leading-relaxed">{{ member.description }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Contact CTA -->
    <section class="py-24 bg-gradient-to-r from-brand-900 to-brand-800 text-white">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
        <h2 class="text-4xl font-bold mb-6">开启合作之旅</h2>
        <p class="text-xl text-white/80 mb-8 max-w-2xl mx-auto">
          无论您是企业采购还是个人客户，我们都能为您提供专业的服装解决方案。
          联系我们，开启您的时尚之旅。
        </p>
        
        <div class="flex flex-col sm:flex-row gap-4 justify-center">
          <button class="px-8 py-4 bg-commerce-500 hover:bg-commerce-600 text-white font-semibold rounded-lg shadow-enterprise-lg hover:shadow-enterprise-xl transition-all duration-300 transform hover:-translate-y-0.5">
            企业合作
          </button>
          <button class="px-8 py-4 border-2 border-white/30 text-white font-semibold rounded-lg hover:bg-white/10 backdrop-blur-sm transition-all duration-300">
            个人购买
          </button>
        </div>
        
        <!-- Contact Info -->
        <div class="mt-16 grid md:grid-cols-3 gap-8">
          <div class="text-center">
            <div class="w-12 h-12 bg-white/10 rounded-lg flex items-center justify-center mx-auto mb-4">
              <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 4.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"></path>
              </svg>
            </div>
            <h3 class="font-semibold mb-2">邮箱联系</h3>
            <p class="text-white/80">info@globalfashion.com</p>
          </div>
          
          <div class="text-center">
            <div class="w-12 h-12 bg-white/10 rounded-lg flex items-center justify-center mx-auto mb-4">
              <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z"></path>
              </svg>
            </div>
            <h3 class="font-semibold mb-2">电话咨询</h3>
            <p class="text-white/80">400-888-9999</p>
          </div>
          
          <div class="text-center">
            <div class="w-12 h-12 bg-white/10 rounded-lg flex items-center justify-center mx-auto mb-4">
              <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z"></path>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z"></path>
              </svg>
            </div>
            <h3 class="font-semibold mb-2">公司地址</h3>
            <p class="text-white/80">上海市浦东新区</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

// 使命与价值观
const missions = ref([
  {
    id: 1,
    title: '品质保障',
    description: '始终坚持高品质标准，从设计到生产，每一个环节都严格把控，确保客户得到最优质的产品。',
    iconPath: 'M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z'
  },
  {
    id: 2,
    title: '全球服务',
    description: '在全球 50+ 国家和地区提供专业服务，24/7 客户支持，让您在任何地方都能享受到一流的服务。',
    iconPath: 'M3.055 11H5a2 2 0 012 2v1a2 2 0 002 2 2 2 0 012 2v2.945M8 3.935V5.5A2.5 2.5 0 0010.5 8h.5a2 2 0 012 2 2 2 0 104 0 2 2 0 012-2h1.064M15 20.488V18a2 2 0 012-2h3.064M21 12a9 9 0 11-18 0 9 9 0 0118 0z'
  },
  {
    id: 3,
    title: '持续创新',
    description: '不断投入研发，引入最新的设计理念和技术，为客户提供更加时尚、舒适的服装选择。',
    iconPath: 'M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z'
  },
  {
    id: 4,
    title: '环保责任',
    description: '积极履行企业社会责任，采用可持续材料和生产工艺，为保护环境贡献力量。',
    iconPath: 'M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z'
  },
  {
    id: 5,
    title: '客户至上',
    description: '以客户需求为中心，提供个性化的服务和解决方案，让每一位客户都能获得满意的购物体验。',
    iconPath: 'M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z'
  },
  {
    id: 6,
    title: 'AI 智能',
    description: '运用人工智能技术，为客户提供个性化推荐、智能搭配和精准尺码预测，提升购物体验。',
    iconPath: 'M12 6V4m0 2a2 2 0 100 4m0-4a2 2 0 110 4m-6 8a2 2 0 100-4m0 4a2 2 0 100 4m0-4v2m0-6V4m6 6v10m6-2a2 2 0 100-4m0 4a2 2 0 100 4m0-4v2m0-6V4'
  }
])

// 团队成员
const teamMembers = ref([
  {
    id: 1,
    name: '张伟明',
    position: '创始人兼 CEO',
    description: '15年时尚行业经验，曾在多家国际知名服装品牌担任高管职位'
  },
  {
    id: 2,
    name: '李美娜',
    position: '设计总监',
    description: '毕业于伦敦时尚学院，10年国际高端时尚设计经验'
  },
  {
    id: 3,
    name: '王志强',
    position: '技术总监',
    description: '前阿里巴巴高级架构师，专注于电商平台和AI技术'
  },
  {
    id: 4,
    name: '陈思雨',
    position: '市场总监',
    description: '8年全球市场营销经验，擅长品牌建设和数字化营销'
  }
])
</script>