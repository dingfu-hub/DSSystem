<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <el-aside :width="sidebarCollapsed ? '64px' : '240px'" class="admin-sidebar">
      <div class="sidebar-header">
        <div v-if="!sidebarCollapsed" class="logo">
          <div class="logo-icon">
            <el-icon><Shop /></el-icon>
          </div>
          <span class="logo-text">管理后台</span>
        </div>
        <el-button
          :icon="sidebarCollapsed ? Expand : Fold"
          type="text"
          class="collapse-btn"
          @click="toggleSidebar"
        />
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="sidebarCollapsed"
        :unique-opened="true"
        router
        class="admin-menu"
      >
        <el-menu-item index="/admin">
          <el-icon><Monitor /></el-icon>
          <template #title>控制台</template>
        </el-menu-item>

        <el-sub-menu index="product">
          <template #title>
            <el-icon><Goods /></el-icon>
            <span>产品管理</span>
          </template>
          <el-menu-item index="/admin/products">
            <el-icon><List /></el-icon>
            <template #title>产品列表</template>
          </el-menu-item>
          <el-menu-item index="/admin/categories">
            <el-icon><Folder /></el-icon>
            <template #title>分类管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/brands">
            <el-icon><Shop /></el-icon>
            <template #title>品牌管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/collection">
            <el-icon><Download /></el-icon>
            <template #title>产品采集</template>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/admin/orders">
          <el-icon><Document /></el-icon>
          <template #title>订单管理</template>
        </el-menu-item>

        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>

        <el-sub-menu index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/admin/settings">
            <el-icon><Tools /></el-icon>
            <template #title>系统设置</template>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <!-- 主内容区域 -->
    <el-container class="admin-main">
      <!-- 顶部导航栏 -->
      <el-header class="admin-header">
        <div class="header-left">
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item
              v-for="item in breadcrumbItems"
              :key="item.path"
              :to="item.path"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 通知 -->
          <el-badge :value="notificationCount" :max="99" class="notification-badge">
            <el-button icon="Bell" circle type="text" @click="showNotifications" />
          </el-badge>

          <!-- 用户菜单 -->
          <el-dropdown @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :src="userInfo.avatar" class="user-avatar">
                {{ userInfo.name?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userInfo.name }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  账户设置
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 页面内容 -->
      <el-main class="admin-content">
        <router-view v-slot="{ Component, route }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </router-view>
      </el-main>
    </el-container>

    <!-- 通知抽屉 -->
    <el-drawer
      v-model="showNotificationDrawer"
      title="通知消息"
      direction="rtl"
      size="400px"
    >
      <div class="notification-list">
        <div
          v-for="notification in notifications"
          :key="notification.id"
          class="notification-item"
          :class="{ unread: !notification.read }"
          @click="markAsRead(notification.id)"
        >
          <div class="notification-icon">
            <el-icon :color="getNotificationIconColor(notification.type)">
              <component :is="getNotificationIcon(notification.type)" />
            </el-icon>
          </div>
          <div class="notification-content">
            <div class="notification-title">{{ notification.title }}</div>
            <div class="notification-message">{{ notification.message }}</div>
            <div class="notification-time">{{ formatDate(notification.createdAt) }}</div>
          </div>
        </div>
        
        <div v-if="notifications.length === 0" class="empty-notifications">
          <el-empty description="暂无通知" />
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Monitor, Goods, List, Folder, Shop, Download, Document, User, Setting, Tools,
  Expand, Fold, Bell, ArrowDown, SwitchButton,
  InfoFilled, WarningFilled, SuccessFilled, CircleCloseFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDate } from '@/utils/date'

// 响应式数据
const route = useRoute()
const router = useRouter()
const sidebarCollapsed = ref(false)
const showNotificationDrawer = ref(false)

// 用户信息（这里应该从状态管理中获取）
const userInfo = ref({
  name: '管理员',
  avatar: '',
  role: 'admin'
})

// 通知数据
const notifications = ref([
  {
    id: 1,
    type: 'info',
    title: '系统更新',
    message: '系统将于今晚23:00进行维护更新',
    read: false,
    createdAt: new Date()
  },
  {
    id: 2,
    type: 'warning',
    title: '库存预警',
    message: '有5个产品库存不足，请及时补充',
    read: false,
    createdAt: new Date(Date.now() - 3600000)
  },
  {
    id: 3,
    type: 'success',
    title: '订单完成',
    message: '今日已完成订单128笔',
    read: true,
    createdAt: new Date(Date.now() - 7200000)
  }
])

// 计算属性
const activeMenu = computed(() => {
  return route.path
})

const notificationCount = computed(() => {
  return notifications.value.filter(n => !n.read).length
})

const breadcrumbItems = computed(() => {
  const items = [
    { title: '首页', path: '/admin' }
  ]
  
  const pathSegments = route.path.split('/').filter(Boolean)
  
  if (pathSegments.length > 1) {
    const routeMap: Record<string, string> = {
      'products': '产品管理',
      'categories': '分类管理',
      'brands': '品牌管理',
      'orders': '订单管理',
      'users': '用户管理',
      'collection': '产品采集',
      'settings': '系统设置'
    }
    
    pathSegments.slice(1).forEach((segment, index) => {
      const title = routeMap[segment] || segment
      const path = '/' + pathSegments.slice(0, index + 2).join('/')
      items.push({ title, path })
    })
  }
  
  return items
})

// 方法
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

const showNotifications = () => {
  showNotificationDrawer.value = true
}

const handleUserCommand = async (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      ElMessage.info('账户设置功能开发中')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        // 这里应该调用登出API
        router.push('/login')
        ElMessage.success('已退出登录')
      } catch (error) {
        // 用户取消
      }
      break
  }
}

const getNotificationIcon = (type: string) => {
  const iconMap: Record<string, any> = {
    info: InfoFilled,
    warning: WarningFilled,
    success: SuccessFilled,
    error: CircleCloseFilled
  }
  return iconMap[type] || InfoFilled
}

const getNotificationIconColor = (type: string) => {
  const colorMap: Record<string, string> = {
    info: '#409eff',
    warning: '#e6a23c',
    success: '#67c23a',
    error: '#f56c6c'
  }
  return colorMap[type] || '#409eff'
}

const markAsRead = (id: number) => {
  const notification = notifications.value.find(n => n.id === id)
  if (notification) {
    notification.read = true
  }
}

// 监听路由变化，自动折叠移动端侧边栏
watch(() => route.path, () => {
  if (window.innerWidth <= 768) {
    sidebarCollapsed.value = true
  }
})
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  display: flex;
}

.admin-sidebar {
  background-color: #001529;
  transition: width 0.3s;
  overflow: hidden;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  border-bottom: 1px solid #1890ff;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  color: white;
}

.logo-image {
  width: 32px;
  height: 32px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
}

.collapse-btn {
  color: white !important;
}

.admin-menu {
  border-right: none;
  background-color: #001529;
}

.admin-menu :deep(.el-menu-item),
.admin-menu :deep(.el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.85);
}

.admin-menu :deep(.el-menu-item:hover),
.admin-menu :deep(.el-sub-menu__title:hover) {
  background-color: #1890ff !important;
  color: white;
}

.admin-menu :deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
  color: white;
}

.admin-main {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.admin-header {
  background-color: white;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px;
}

.header-left {
  .breadcrumb {
    font-size: 14px;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.notification-badge {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 6px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f5f5;
}

.user-avatar {
  width: 32px;
  height: 32px;
}

.user-name {
  font-size: 14px;
  color: #333;
}

.dropdown-icon {
  font-size: 12px;
  color: #999;
}

.admin-content {
  background-color: #f0f2f5;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.notification-list {
  .notification-item {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 16px;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: background-color 0.3s;
  }

  .notification-item:hover {
    background-color: #f5f5f5;
  }

  .notification-item.unread {
    background-color: #f0f9ff;
  }

  .notification-icon {
    margin-top: 4px;
  }

  .notification-content {
    flex: 1;
  }

  .notification-title {
    font-weight: 600;
    margin-bottom: 4px;
  }

  .notification-message {
    font-size: 14px;
    color: #666;
    line-height: 1.4;
    margin-bottom: 8px;
  }

  .notification-time {
    font-size: 12px;
    color: #999;
  }
}

.empty-notifications {
  padding: 40px 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-sidebar {
    position: fixed;
    z-index: 1000;
    height: 100vh;
  }

  .admin-main {
    margin-left: 64px;
  }

  .user-name {
    display: none;
  }
}
</style>