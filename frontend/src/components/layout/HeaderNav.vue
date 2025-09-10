<template>
  <header class="bg-white shadow-sm border-b border-gray-200">
    <div class="container mx-auto px-4">
      <div class="flex items-center justify-between h-16">
        <!-- Logo -->
        <div class="flex items-center">
          <RouterLink to="/" class="flex items-center space-x-2">
            <div class="h-8 w-8 bg-primary-600 rounded-lg flex items-center justify-center">
              <el-icon class="text-white text-lg"><Shop /></el-icon>
            </div>
            <span class="text-xl font-bold text-gray-900">{{ t('common.siteName') }}</span>
          </RouterLink>
        </div>

        <!-- 导航菜单 -->
        <nav class="hidden md:flex items-center space-x-8">
          <RouterLink 
            to="/" 
            class="text-gray-700 hover:text-primary-600 transition-colors"
            active-class="text-primary-600 font-medium"
          >
            {{ t('nav.home') }}
          </RouterLink>
          <RouterLink 
            to="/products" 
            class="text-gray-700 hover:text-primary-600 transition-colors"
            active-class="text-primary-600 font-medium"
          >
            {{ t('nav.products') }}
          </RouterLink>
          <RouterLink 
            to="/about" 
            class="text-gray-700 hover:text-primary-600 transition-colors"
            active-class="text-primary-600 font-medium"
          >
            {{ t('nav.about') }}
          </RouterLink>
          <RouterLink 
            to="/contact" 
            class="text-gray-700 hover:text-primary-600 transition-colors"
            active-class="text-primary-600 font-medium"
          >
            {{ t('nav.contact') }}
          </RouterLink>
        </nav>

        <!-- 右侧操作区 -->
        <div class="flex items-center space-x-4">
          <!-- 语言切换 -->
          <LanguageSwitch />
          
          <!-- 用户菜单 -->
          <div class="flex items-center space-x-2">
            <button 
              class="px-4 py-2 text-sm font-medium text-gray-700 hover:text-primary-600 transition-colors"
            >
              {{ t('auth.login') }}
            </button>
            <button 
              class="px-4 py-2 text-sm font-medium text-white bg-primary-600 hover:bg-primary-700 rounded-lg transition-colors"
            >
              {{ t('auth.register') }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { Shop } from '@element-plus/icons-vue'
import LanguageSwitch from '@/components/common/LanguageSwitch.vue'

const { t } = useI18n()
</script>