<template>
  <div id="app" class="min-h-screen bg-gray-50">
    <!-- 头部导航 - 仅非首页显示 -->
    <HeaderNav v-if="!isHomePage" />
    
    <!-- 主要内容区域 -->
    <main :class="isHomePage ? '' : 'container mx-auto px-4 py-8'">
      <RouterView />
    </main>
    
    <!-- 底部 - 仅非首页显示 -->
    <FooterNav v-if="!isHomePage" />
    
    <!-- 通知容器 -->
    <NotificationContainer />
  </div>
</template>

<script setup lang="ts">
import { onMounted, computed } from 'vue'
// import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import HeaderNav from './components/layout/HeaderNav.vue'
import FooterNav from './components/layout/FooterNav.vue'
import NotificationContainer from './components/common/NotificationContainer.vue'

// const { t, locale } = useI18n()
const route = useRoute()

// 计算是否为首页
const isHomePage = computed(() => route.name === 'Home')

onMounted(() => {
  // 设置页面标题
  document.title = 'Global Fashion Store'
  
  // 设置语言属性
  document.documentElement.lang = 'zh-CN'
})
</script>

<style scoped>
#app {
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
</style>