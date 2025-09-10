<template>
  <div class="test-entry">
    <div class="test-container">
      <h1>管理后台测试入口</h1>
      <p>这是一个临时的测试入口页面，用于访问管理后台系统</p>
      
      <div class="test-buttons">
        <el-button type="primary" size="large" @click="goToDashboard">
          进入管理后台
        </el-button>
        <el-button type="success" size="large" @click="goToProducts">
          产品管理
        </el-button>
        <el-button type="info" size="large" @click="goToUsers">
          用户管理
        </el-button>
        <el-button type="warning" size="large" @click="goToOrders">
          订单管理
        </el-button>
      </div>

      <div class="system-info">
        <h3>后台管理系统功能列表：</h3>
        <ul>
          <li>✅ 控制台 - 数据概览和统计</li>
          <li>✅ 产品管理 - 产品列表、添加、编辑、删除</li>
          <li>✅ 分类管理 - 产品分类管理</li>
          <li>✅ 品牌管理 - 品牌信息管理</li>
          <li>✅ 订单管理 - 订单查看和处理</li>
          <li>✅ 用户管理 - 用户信息和权限管理</li>
          <li>✅ 产品采集 - 自动化产品数据采集</li>
          <li>✅ 系统设置 - 系统配置和参数</li>
        </ul>
      </div>

      <div class="tech-info">
        <h3>技术说明：</h3>
        <ul>
          <li>前端：Vue 3 + Element Plus + TypeScript</li>
          <li>UI组件：Element Plus（已安装配置）</li>
          <li>路由：Vue Router 4</li>
          <li>状态管理：Pinia</li>
          <li>样式：TailwindCSS + Element Plus主题</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goToDashboard = () => {
  router.push('/admin')
}

const goToProducts = () => {
  router.push('/admin/products')
}

const goToUsers = () => {
  router.push('/admin/users')
}

const goToOrders = () => {
  router.push('/admin/orders')
}
</script>

<style scoped>
.test-entry {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.test-container {
  max-width: 800px;
  background: white;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 40px rgba(0,0,0,0.1);
}

.test-container h1 {
  text-align: center;
  color: #333;
  margin-bottom: 16px;
  font-size: 28px;
  font-weight: 600;
}

.test-container p {
  text-align: center;
  color: #666;
  margin-bottom: 32px;
  font-size: 16px;
}

.test-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.system-info, .tech-info {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #eee;
}

.system-info h3, .tech-info h3 {
  color: #333;
  margin-bottom: 16px;
  font-size: 18px;
  font-weight: 600;
}

.system-info ul, .tech-info ul {
  list-style: none;
  padding: 0;
}

.system-info li, .tech-info li {
  padding: 8px 0;
  color: #555;
  border-bottom: 1px solid #f5f5f5;
}

.system-info li:last-child, .tech-info li:last-child {
  border-bottom: none;
}
</style>