<template>
  <div class="min-h-screen bg-white">
    <!-- Enterprise Header -->
    <header class="bg-white border-b border-gray-200 sticky top-0 z-50 backdrop-blur-sm bg-white/95">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex items-center justify-between h-16">
          <!-- Logo & Brand -->
          <div class="flex items-center space-x-4">
            <div class="flex items-center space-x-3">
              <div class="w-10 h-10 bg-gradient-to-br from-primary-600 to-primary-700 rounded-lg flex items-center justify-center shadow-enterprise">
                <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-4m-5 0H9m0 0H5m4 0v-2a2 2 0 011-1h2a2 2 0 011 1v2m-6 0v-2a2 2 0 012-2h2a2 2 0 012 2v2"></path>
                </svg>
              </div>
              <div class="hidden sm:block">
                <h1 class="text-xl font-bold text-brand-900">GlobalFashion</h1>
                <p class="text-xs text-brand-600 -mt-1">{{ t('common.siteDescription') }}</p>
              </div>
            </div>
          </div>

          <!-- Desktop Navigation -->
          <nav class="hidden lg:flex items-center space-x-8">
            <RouterLink v-for="item in navigationItems" :key="item.name" 
               :to="item.href" 
               class="text-brand-700 hover:text-primary-600 font-medium text-sm transition-colors duration-200">
              {{ item.name }}
            </RouterLink>
          </nav>

          <!-- Actions -->
          <div class="flex items-center space-x-4">
            <!-- Language Switch -->
            <LanguageSwitch />
            
            <!-- Search -->
            <div class="hidden md:block relative">
              <input type="text" 
                     :placeholder="t('home.hero.searchPlaceholder')"
                     class="w-64 pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 text-sm">
              <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                <svg class="h-4 w-4 text-brand-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
                </svg>
              </div>
            </div>

            <!-- Cart -->
            <RouterLink to="/cart" class="relative p-2 text-brand-700 hover:text-primary-600 transition-colors">
              <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4m0 0L7 13m0 0l-2.5 5M7 13l2.5 5m6-5v6a2 2 0 11-4 0v-6m-6 0V9a2 2 0 012-2h4a2 2 0 012 2v4.01"></path>
              </svg>
              <span class="absolute -top-1 -right-1 bg-commerce-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center font-medium">{{ cartCount }}</span>
            </RouterLink>

            <!-- Account -->
            <RouterLink to="/login" class="flex items-center space-x-2 text-brand-700 hover:text-primary-600 transition-colors">
              <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
              </svg>
              <span class="hidden sm:inline text-sm font-medium">{{ t('auth.login') }}</span>
            </RouterLink>
          </div>
        </div>
      </div>
    </header>

    <!-- Enterprise Hero Section -->
    <section class="relative bg-gradient-to-br from-brand-900 via-brand-800 to-primary-900 overflow-hidden">
      <!-- Background Pattern -->
      <div class="absolute inset-0 bg-white bg-opacity-5 opacity-50"></div>
      
      <div class="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-24 lg:py-32">
        <div class="grid lg:grid-cols-2 gap-12 items-center">
          <!-- Content -->
          <div class="text-center lg:text-left">
            <!-- Badge -->
            <div class="inline-flex items-center px-4 py-2 rounded-full bg-white/10 backdrop-blur-sm border border-white/20 mb-6">
              <svg class="w-4 h-4 text-commerce-400 mr-2" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M11.3 1.046A1 1 0 0112 2v5h4a1 1 0 01.82 1.573l-7 10A1 1 0 018 18v-5H4a1 1 0 01-.82-1.573l7-10a1 1 0 011.12-.38z" clip-rule="evenodd"></path>
              </svg>
              <span class="text-white/90 text-sm font-medium">{{ t('home.quickFilters.newArrivals') }} · {{ t('home.products.newProduct') }}</span>
            </div>
            
            <h1 class="text-4xl lg:text-6xl font-bold text-white mb-6 leading-tight" v-html="t('home.hero.title')">
            </h1>
            
            <p class="text-xl text-white/80 mb-8 leading-relaxed max-w-xl" v-html="t('home.hero.subtitle')">
            </p>
            
            <!-- CTA Buttons -->
            <div class="flex flex-col sm:flex-row gap-4 justify-center lg:justify-start">
              <RouterLink to="/products" class="px-8 py-4 bg-commerce-500 hover:bg-commerce-600 text-white font-semibold rounded-lg shadow-enterprise-lg hover:shadow-enterprise-xl transition-all duration-300 transform hover:-translate-y-0.5 text-center">
                {{ t('home.hero.browseCatalog') }}
              </RouterLink>
              <RouterLink to="/about" class="px-8 py-4 border-2 border-white/30 text-white font-semibold rounded-lg hover:bg-white/10 backdrop-blur-sm transition-all duration-300 text-center">
                {{ t('home.hero.learnMore') }}
              </RouterLink>
            </div>
            
            <!-- Stats -->
            <div class="mt-12 grid grid-cols-3 gap-8 lg:max-w-md">
              <div class="text-center lg:text-left">
                <div class="text-2xl lg:text-3xl font-bold text-white">500K+</div>
                <div class="text-white/70 text-sm">{{ t('home.hero.globalCustomers') }}</div>
              </div>
              <div class="text-center lg:text-left">
                <div class="text-2xl lg:text-3xl font-bold text-white">50+</div>
                <div class="text-white/70 text-sm">{{ t('home.hero.countries') }}</div>
              </div>
              <div class="text-center lg:text-left">
                <div class="text-2xl lg:text-3xl font-bold text-white">99.9%</div>
                <div class="text-white/70 text-sm">{{ t('home.hero.satisfaction') }}</div>
              </div>
            </div>
          </div>
          
          <!-- Hero Image/Visual -->
          <div class="relative lg:ml-8">
            <div class="relative z-10">
              <!-- Main Product Showcase -->
              <div class="bg-white rounded-2xl shadow-enterprise-xl p-8 transform rotate-3 hover:rotate-0 transition-transform duration-500">
                <div class="aspect-square bg-gradient-to-br from-gray-50 to-gray-100 rounded-xl mb-4 flex items-center justify-center">
                  <svg class="w-16 h-16 text-brand-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M16 11V7a4 4 0 00-8 0v4M8 11v6a2 2 0 002 2h4a2 2 0 002-2v-6M8 11h8"></path>
                  </svg>
                </div>
                <h3 class="text-lg font-semibold text-brand-900 mb-2">{{ t('home.products.businessSuit') }}</h3>
                <p class="text-brand-600 text-sm mb-4">{{ t('home.categories.business') }}</p>
                <div class="flex items-center justify-between">
                  <span class="text-xl font-bold text-primary-600">￥999</span>
                  <button @click="addToCart" class="px-4 py-2 bg-primary-600 text-white rounded-lg text-sm font-medium hover:bg-primary-700 transition-colors">
                    {{ t('home.hero.addToCart') }}
                  </button>
                </div>
              </div>
            </div>
            
            <!-- Floating Elements -->
            <div class="absolute -top-4 -right-4 w-20 h-20 bg-commerce-500 rounded-full opacity-20 animate-float"></div>
            <div class="absolute -bottom-4 -left-4 w-16 h-16 bg-primary-500 rounded-full opacity-20 animate-float" style="animation-delay: 2s"></div>
          </div>
        </div>
      </div>
    </section>

    <!-- Advanced Search Section -->
    <section class="bg-white border-b border-gray-100 py-6">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex flex-col lg:flex-row lg:items-center gap-6">
          <!-- Main Search -->
          <div class="flex-1 relative">
            <input type="text" 
                   :placeholder="t('home.hero.searchPlaceholder')"
                   class="w-full pl-12 pr-6 py-4 border border-gray-300 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-primary-500 text-base shadow-enterprise">
            <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none">
              <svg class="h-6 w-6 text-brand-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
              </svg>
            </div>
          </div>
          
          <!-- Quick Filters -->
          <div class="flex gap-3 overflow-x-auto lg:overflow-visible">
            <button v-for="filter in quickFilters" :key="filter.id"
                    class="flex-shrink-0 px-4 py-2 border border-gray-300 rounded-lg hover:border-primary-500 hover:bg-primary-50 transition-colors duration-200 text-sm font-medium text-brand-700">
              {{ filter.name }}
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- Categories Grid -->
    <section class="bg-gray-50 py-16">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="text-center mb-12">
          <h2 class="text-3xl font-bold text-brand-900 mb-4">{{ t('home.categories.title') }}</h2>
          <p class="text-lg text-brand-600 max-w-2xl mx-auto">{{ t('home.categories.subtitle') }}</p>
        </div>
        
        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-6">
          <div v-for="category in enterpriseCategories" :key="category.id" 
               class="group cursor-pointer">
            <div class="bg-white rounded-2xl p-6 shadow-enterprise hover:shadow-enterprise-lg transition-all duration-300 transform group-hover:-translate-y-1 text-center">
              <div class="w-16 h-16 mx-auto mb-4 bg-gradient-to-br from-primary-100 to-primary-200 rounded-xl flex items-center justify-center group-hover:from-primary-500 group-hover:to-primary-600 transition-all duration-300">
                <svg class="w-8 h-8 text-primary-600 group-hover:text-white transition-colors duration-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="category.icon"></path>
                </svg>
              </div>
              <h3 class="text-base font-semibold text-brand-900 mb-2">{{ category.name }}</h3>
              <p class="text-sm text-brand-600">{{ category.count }}+ {{ t('home.categories.products') }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Featured Products -->
    <section class="bg-white py-16">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <!-- Section Header -->
        <div class="flex items-center justify-between mb-12">
          <div>
            <h2 class="text-3xl font-bold text-brand-900 mb-2">精选推荐</h2>
            <p class="text-brand-600">基于AI算法为您精选的优质商品</p>
          </div>
          <div class="flex gap-2">
            <button class="px-6 py-2 border border-gray-300 rounded-lg hover:border-primary-500 hover:bg-primary-50 transition-colors text-sm font-medium text-brand-700">
              全部分类
            </button>
            <button class="px-6 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors text-sm font-medium">
              查看全部
            </button>
          </div>
        </div>
        
        <!-- Products Grid -->
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          <div v-for="product in featuredProducts" :key="product.id" 
               class="group cursor-pointer bg-white rounded-xl border border-gray-200 hover:border-primary-300 hover:shadow-enterprise-lg transition-all duration-300 overflow-hidden">
            <!-- Product Image -->
            <div class="aspect-square bg-gradient-to-br from-gray-50 to-gray-100 relative overflow-hidden">
              <div class="absolute inset-0 flex items-center justify-center">
                <svg class="w-16 h-16 text-brand-300 group-hover:text-primary-400 transition-colors duration-300" 
                     fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" :d="product.iconPath"></path>
                </svg>
              </div>
              
              <!-- Hover Actions -->
              <div class="absolute inset-0 bg-black/20 opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-center justify-center">
                <div class="flex gap-2">
                  <button class="p-2 bg-white rounded-lg shadow-enterprise hover:scale-110 transition-transform duration-200">
                    <svg class="w-5 h-5 text-brand-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
                    </svg>
                  </button>
                  <button class="p-2 bg-white rounded-lg shadow-enterprise hover:scale-110 transition-transform duration-200">
                    <svg class="w-5 h-5 text-brand-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
                    </svg>
                  </button>
                </div>
              </div>
              
              <!-- Badge -->
              <div v-if="product.badge" class="absolute top-3 left-3">
                <span class="px-2 py-1 bg-commerce-500 text-white text-xs font-medium rounded-lg">
                  {{ product.badge }}
                </span>
              </div>
            </div>
            
            <!-- Product Info -->
            <div class="p-4">
              <div class="mb-2">
                <h3 class="text-base font-semibold text-brand-900 mb-1 group-hover:text-primary-600 transition-colors duration-200 line-clamp-2">
                  {{ product.name }}
                </h3>
                <p class="text-sm text-brand-600">{{ product.category }}</p>
              </div>
              
              <!-- Rating -->
              <div class="flex items-center gap-1 mb-3">
                <div class="flex">
                  <svg v-for="i in 5" :key="i" 
                       class="w-4 h-4" 
                       :class="i <= product.rating ? 'text-commerce-400' : 'text-gray-300'"
                       fill="currentColor" viewBox="0 0 20 20">
                    <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z"></path>
                  </svg>
                </div>
                <span class="text-sm text-brand-600 ml-1">({{ product.reviews }})</span>
              </div>
              
              <!-- Price & Action -->
              <div class="flex items-center justify-between">
                <div class="flex items-baseline gap-2">
                  <span class="text-lg font-bold text-brand-900">￥{{ product.price }}</span>
                  <span v-if="product.originalPrice" class="text-sm text-brand-500 line-through">￥{{ product.originalPrice }}</span>
                </div>
                <button class="px-4 py-2 bg-primary-600 hover:bg-primary-700 text-white rounded-lg text-sm font-medium transition-all duration-200 transform hover:scale-105 shadow-button hover:shadow-button-hover">
                  加入购物车
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Enterprise Features -->
    <section class="bg-gradient-to-br from-gray-50 to-white py-16">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="text-center mb-12">
          <h2 class="text-3xl font-bold text-brand-900 mb-4">为什么选择我们</h2>
          <p class="text-lg text-brand-600 max-w-2xl mx-auto">专业服务，全球信赖</p>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8">
          <div v-for="feature in enterpriseFeatures" :key="feature.id" 
               class="text-center group">
            <div class="w-16 h-16 mx-auto mb-4 bg-gradient-to-br from-primary-100 to-primary-200 rounded-2xl flex items-center justify-center group-hover:from-primary-500 group-hover:to-primary-600 transition-all duration-300 shadow-enterprise">
              <svg class="w-8 h-8 text-primary-600 group-hover:text-white transition-colors duration-300" 
                   fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="feature.iconPath"></path>
              </svg>
            </div>
            <h3 class="text-lg font-semibold text-brand-900 mb-2">{{ feature.title }}</h3>
            <p class="text-brand-600 leading-relaxed">{{ feature.description }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Desktop Footer -->
    <footer class="hidden lg:block bg-brand-900 text-white">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div class="grid grid-cols-4 gap-8">
          <div>
            <div class="flex items-center space-x-3 mb-6">
              <div class="w-10 h-10 bg-gradient-to-br from-primary-500 to-primary-600 rounded-lg flex items-center justify-center">
                <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-4m-5 0H9m0 0H5m4 0v-2a2 2 0 011-1h2a2 2 0 011 1v2m-6 0v-2a2 2 0 012-2h2a2 2 0 012 2v2"></path>
                </svg>
              </div>
              <div>
                <h3 class="text-xl font-bold">GlobalFashion</h3>
                <p class="text-white/70 text-sm">全球服装精选</p>
              </div>
            </div>
            <p class="text-white/80 mb-4">为全球企业和个人客户提供优质服装解决方案</p>
            <div class="flex space-x-4">
              <a href="#" class="w-8 h-8 bg-white/10 rounded-lg flex items-center justify-center hover:bg-white/20 transition-colors">
                <span class="text-sm">📧</span>
              </a>
              <a href="#" class="w-8 h-8 bg-white/10 rounded-lg flex items-center justify-center hover:bg-white/20 transition-colors">
                <span class="text-sm">📱</span>
              </a>
              <a href="#" class="w-8 h-8 bg-white/10 rounded-lg flex items-center justify-center hover:bg-white/20 transition-colors">
                <span class="text-sm">🌐</span>
              </a>
            </div>
          </div>
          
          <div>
            <h4 class="font-semibold mb-4">产品分类</h4>
            <ul class="space-y-2 text-white/80">
              <li><RouterLink to="/products?category=business" class="hover:text-white transition-colors">商务正装</RouterLink></li>
              <li><RouterLink to="/products?category=casual" class="hover:text-white transition-colors">休闲服装</RouterLink></li>
              <li><RouterLink to="/products?category=sports" class="hover:text-white transition-colors">运动装备</RouterLink></li>
              <li><RouterLink to="/products?category=accessories" class="hover:text-white transition-colors">时尚配饰</RouterLink></li>
            </ul>
          </div>
          
          <div>
            <h4 class="font-semibold mb-4">客户服务</h4>
            <ul class="space-y-2 text-white/80">
              <li><RouterLink to="/help" class="hover:text-white transition-colors">帮助中心</RouterLink></li>
              <li><RouterLink to="/shipping" class="hover:text-white transition-colors">配送信息</RouterLink></li>
              <li><RouterLink to="/returns" class="hover:text-white transition-colors">退换货政策</RouterLink></li>
              <li><RouterLink to="/contact" class="hover:text-white transition-colors">联系客服</RouterLink></li>
            </ul>
          </div>
          
          <div>
            <h4 class="font-semibold mb-4">关于我们</h4>
            <ul class="space-y-2 text-white/80">
              <li><RouterLink to="/about" class="hover:text-white transition-colors">公司介绍</RouterLink></li>
              <li><RouterLink to="/careers" class="hover:text-white transition-colors">招贤纳士</RouterLink></li>
              <li><RouterLink to="/privacy" class="hover:text-white transition-colors">隐私政策</RouterLink></li>
              <li><RouterLink to="/terms" class="hover:text-white transition-colors">服务条款</RouterLink></li>
            </ul>
          </div>
        </div>
        
        <div class="border-t border-white/20 mt-12 pt-8 text-center text-white/60">
          <p>&copy; 2024 GlobalFashion. All rights reserved. | 全球服装精选平台</p>
        </div>
      </div>
    </footer>

    <!-- Mobile Bottom Navigation -->
    <nav class="lg:hidden fixed bottom-0 left-0 right-0 bg-white border-t border-gray-200 z-50">
      <div class="grid grid-cols-5 py-2">
        <RouterLink v-for="navItem in bottomNavItems" :key="navItem.id" 
                :to="navItem.href"
                class="flex flex-col items-center justify-center py-2 px-1 text-xs" 
                :class="navItem.active ? 'text-primary-600' : 'text-brand-600'">
          <svg class="w-5 h-5 mb-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="navItem.iconPath"></path>
          </svg>
          <span class="font-medium">{{ navItem.label }}</span>
        </RouterLink>
      </div>
    </nav>

    <!-- Mobile Spacer -->
    <div class="h-20 lg:hidden"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import LanguageSwitch from '@/components/common/LanguageSwitch.vue'

const { t } = useI18n()

// Navigation items
const navigationItems = computed(() => [
  { name: t('nav.home'), href: '/' },
  { name: t('nav.products'), href: '/products' },
  { name: '品牌专区', href: '/brands' },
  { name: '企业采购', href: '/wholesale' },
  { name: t('nav.about'), href: '/about' }
])

// Cart count
const cartCount = ref(3)

// Quick filters
const quickFilters = computed(() => [
  { id: 1, name: t('home.quickFilters.newArrivals') },
  { id: 2, name: t('home.quickFilters.hotSales') },
  { id: 3, name: t('home.quickFilters.limitedOffers') },
  { id: 4, name: t('home.quickFilters.brandSelection') }
])

// Enterprise categories
const enterpriseCategories = computed(() => [
  { id: 1, name: t('home.categories.business'), icon: 'M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z', count: 1250 },
  { id: 2, name: t('home.categories.casual'), icon: 'M12 14l9-5-9-5-9 5 9 5z M12 14l6.16-3.422a12.083 12.083 0 01.665 6.479A11.952 11.952 0 0012 20.055a11.952 11.952 0 00-6.824-2.998 12.078 12.078 0 01.665-6.479L12 14z', count: 2180 },
  { id: 3, name: t('home.categories.sports'), icon: 'M13 10V3L4 14h7v7l9-11h-7z', count: 890 },
  { id: 4, name: t('home.categories.accessories'), icon: 'M5 3a2 2 0 00-2 2v2a2 2 0 002 2h2a2 2 0 002-2V5a2 2 0 00-2-2H5zM5 11a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V5zM11 5a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V5zM11 13a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z', count: 650 },
  { id: 5, name: t('home.categories.children'), icon: 'M7 4V2a1 1 0 011-1h4a1 1 0 011 1v2h4a1 1 0 011 1v2a1 1 0 01-1 1h-1v10a2 2 0 01-2 2H6a2 2 0 01-2-2V8H3a1 1 0 01-1-1V5a1 1 0 011-1h4z', count: 420 },
  { id: 6, name: t('home.categories.custom'), icon: 'M12 6V4m0 2a2 2 0 100 4m0-4a2 2 0 110 4m-6 8a2 2 0 100-4m0 4a2 2 0 100 4m0-4v2m0-6V4m6 6v10m6-2a2 2 0 100-4m0 4a2 2 0 100 4m0-4v2m0-6V4', count: 180 }
])

// Featured products
const featuredProducts = ref([
  { 
    id: 1, 
    name: '经典商务套装', 
    category: '商务正装',
    price: 1299, 
    originalPrice: 1599,
    rating: 5, 
    reviews: 126,
    badge: '热销',
    iconPath: 'M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z'
  },
  { 
    id: 2, 
    name: '时尚休闲衬衫', 
    category: '休闲服装',
    price: 459, 
    rating: 4, 
    reviews: 89,
    badge: '新品',
    iconPath: 'M12 14l9-5-9-5-9 5 9 5z M12 14l6.16-3.422a12.083 12.083 0 01.665 6.479A11.952 11.952 0 0012 20.055a11.952 11.952 0 00-6.824-2.998 12.078 12.078 0 01.665-6.479L12 14z'
  },
  { 
    id: 3, 
    name: '专业运动套装', 
    category: '运动装备',
    price: 699, 
    rating: 5, 
    reviews: 203,
    iconPath: 'M13 10V3L4 14h7v7l9-11h-7z'
  },
  { 
    id: 4, 
    name: '高端商务外套', 
    category: '商务正装',
    price: 899, 
    originalPrice: 1199,
    rating: 4, 
    reviews: 157,
    badge: '限时',
    iconPath: 'M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z'
  }
])

// Enterprise features
const enterpriseFeatures = ref([
  { 
    id: 1, 
    title: '全球配送', 
    description: '支持全球180+国家地区，专业物流团队，确保商品安全快速送达',
    iconPath: 'M3.055 11H5a2 2 0 012 2v1a2 2 0 002 2 2 2 0 012 2v2.945M8 3.935V5.5A2.5 2.5 0 0010.5 8h.5a2 2 0 012 2 2 2 0 104 0 2 2 0 012-2h1.064M15 20.488V18a2 2 0 012-2h3.064M21 12a9 9 0 11-18 0 9 9 0 0118 0z'
  },
  { 
    id: 2, 
    title: '品质保障', 
    description: '100%正品保证，严格质检流程，7天无理由退换，让您购物无忧',
    iconPath: 'M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z'
  },
  { 
    id: 3, 
    title: 'AI智能推荐', 
    description: '基于大数据分析和AI算法，为您推荐最适合的商品和搭配方案',
    iconPath: 'M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z'
  },
  { 
    id: 4, 
    title: '专业定制', 
    description: '提供个人和企业定制服务，专业设计团队，满足您的个性化需求',
    iconPath: 'M12 6V4m0 2a2 2 0 100 4m0-4a2 2 0 110 4m-6 8a2 2 0 100-4m0 4a2 2 0 100 4m0-4v2m0-6V4m6 6v10m6-2a2 2 0 100-4m0 4a2 2 0 100 4m0-4v2m0-6V4'
  }
])

// Bottom navigation for mobile
const bottomNavItems = ref([
  { id: 1, label: '首页', href: '/', iconPath: 'M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6', active: true },
  { id: 2, label: '分类', href: '/products', iconPath: 'M19 11H5m14-4H5m14 8H5', active: false },
  { id: 3, label: '购物车', href: '/cart', iconPath: 'M3 3h2l.4 2M7 13h10l4-8H5.4m0 0L7 13m0 0l-2.5 5M7 13l2.5 5m6-5v6a2 2 0 11-4 0v-6m-6 0V9a2 2 0 012-2h4a2 2 0 012 2v4.01', active: false },
  { id: 4, label: '收藏', href: '/favorites', iconPath: 'M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z', active: false },
  { id: 5, label: '我的', href: '/profile', iconPath: 'M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z', active: false }
])

// Methods
const addToCart = () => {
  // TODO: 实现添加到购物车逻辑
  console.log('添加到购物车')
  // 这里可以调用购物车相关的API或状态管理
}
</script>
