<template>
  <div class="min-h-screen bg-gray-50 flex flex-col items-center justify-center px-4">
    <div class="text-center">
      <h1 class="text-9xl font-bold text-gray-300">404</h1>
      <h2 class="text-2xl font-bold text-gray-900 mt-4">{{ t('pages.notFound.title') }}</h2>
      <p class="text-gray-600 mt-2 max-w-md">
        {{ t('pages.notFound.message') }}
      </p>
      
      <div class="mt-8">
        <RouterLink 
          to="/" 
          class="inline-flex items-center px-6 py-3 bg-primary-600 text-white font-medium rounded-lg hover:bg-primary-700 transition-colors"
        >
          {{ t('pages.notFound.backHome') }}
        </RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

// 设置页面标题
document.title = `${t('pages.notFound.title')} - ${t('common.siteName')}`
</script>