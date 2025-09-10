<template>
  <div class="dashboard">
    <!-- 欢迎信息 -->
    <div class="welcome-section">
      <el-card class="welcome-card">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2>欢迎回来，{{ userInfo.name }}！</h2>
            <p>今天是 {{ currentDate }}，祝您工作愉快</p>
          </div>
          <div class="welcome-image">
            <div class="welcome-icon">
              <el-icon class="welcome-svg"><Monitor /></el-icon>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon orders">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.todayOrders }}</div>
                <div class="stat-label">今日订单</div>
                <div class="stat-change positive">
                  <el-icon><TrendCharts /></el-icon>
                  +{{ stats.orderGrowth }}%
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon revenue">
                <el-icon><Money /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">¥{{ formatNumber(stats.todayRevenue) }}</div>
                <div class="stat-label">今日营收</div>
                <div class="stat-change positive">
                  <el-icon><TrendCharts /></el-icon>
                  +{{ stats.revenueGrowth }}%
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon products">
                <el-icon><Goods /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.totalProducts }}</div>
                <div class="stat-label">产品总数</div>
                <div class="stat-change neutral">
                  <el-icon><Minus /></el-icon>
                  {{ stats.productChange }}
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon users">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.totalUsers }}</div>
                <div class="stat-label">用户总数</div>
                <div class="stat-change positive">
                  <el-icon><TrendCharts /></el-icon>
                  +{{ stats.userGrowth }}%
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 图表区域 -->
    <div class="charts-section">
      <el-row :gutter="20">
        <el-col :span="16">
          <el-card class="chart-card">
            <template #header>
              <div class="chart-header">
                <span>销售趋势</span>
                <el-radio-group v-model="salesPeriod" @change="loadSalesChart">
                  <el-radio-button label="7d">7天</el-radio-button>
                  <el-radio-button label="30d">30天</el-radio-button>
                  <el-radio-button label="90d">90天</el-radio-button>
                </el-radio-group>
              </div>
            </template>
            <div ref="salesChartRef" class="chart-container"></div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card class="chart-card">
            <template #header>
              <span>产品分布</span>
            </template>
            <div ref="categoryChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 快速操作和数据表格 -->
    <div class="content-section">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="quick-actions-card">
            <template #header>
              <span>快速操作</span>
            </template>
            <div class="quick-actions">
              <el-button
                type="primary"
                size="large"
                icon="Plus"
                @click="quickAction('add-product')"
                block
              >
                添加产品
              </el-button>
              <el-button
                type="success"
                size="large"
                icon="Upload"
                @click="quickAction('import-products')"
                block
              >
                批量导入
              </el-button>
              <el-button
                type="warning"
                size="large"
                icon="Download"
                @click="quickAction('collection')"
                block
              >
                产品采集
              </el-button>
              <el-button
                type="info"
                size="large"
                icon="View"
                @click="quickAction('view-orders')"
                block
              >
                查看订单
              </el-button>
            </div>
          </el-card>

          <!-- 系统状态 -->
          <el-card class="system-status-card">
            <template #header>
              <span>系统状态</span>
            </template>
            <div class="system-status">
              <div class="status-item">
                <span class="status-label">服务器状态</span>
                <el-tag type="success" size="small">正常</el-tag>
              </div>
              <div class="status-item">
                <span class="status-label">数据库连接</span>
                <el-tag type="success" size="small">正常</el-tag>
              </div>
              <div class="status-item">
                <span class="status-label">缓存服务</span>
                <el-tag type="success" size="small">正常</el-tag>
              </div>
              <div class="status-item">
                <span class="status-label">存储空间</span>
                <el-tag type="warning" size="small">78%</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="16">
          <!-- 最近订单 -->
          <el-card class="recent-orders-card">
            <template #header>
              <div class="card-header">
                <span>最近订单</span>
                <el-button type="text" @click="viewAllOrders">查看全部</el-button>
              </div>
            </template>
            <el-table :data="recentOrders" style="width: 100%" max-height="300">
              <el-table-column prop="orderNumber" label="订单号" width="150" />
              <el-table-column prop="customerName" label="客户" width="120" />
              <el-table-column label="金额" width="100">
                <template #default="{ row }">
                  ¥{{ row.amount.toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getOrderStatusType(row.status)" size="small">
                    {{ getOrderStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="下单时间">
                <template #default="{ row }">
                  {{ formatDate(row.createdAt, 'MM-DD HH:mm') }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>

          <!-- 热销产品 -->
          <el-card class="top-products-card">
            <template #header>
              <div class="card-header">
                <span>热销产品</span>
                <el-button type="text" @click="viewAllProducts">查看全部</el-button>
              </div>
            </template>
            <div class="top-products">
              <div
                v-for="(product, index) in topProducts"
                :key="product.id"
                class="product-item"
              >
                <div class="product-rank">{{ index + 1 }}</div>
                <el-image
                  :src="product.image"
                  :alt="product.name"
                  class="product-image"
                  fit="cover"
                >
                  <template #error>
                    <div class="image-slot">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
                <div class="product-info">
                  <div class="product-name">{{ product.name }}</div>
                  <div class="product-sales">销量: {{ product.sales }}</div>
                </div>
                <div class="product-price">¥{{ product.price.toFixed(2) }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import {
  Document, Money, Goods, User, TrendCharts, Minus,
  Plus, Upload, Download, View, Picture
} from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import { formatNumber } from '@/utils'

// 路由
const router = useRouter()

// 响应式数据
const salesPeriod = ref('7d')
const salesChartRef = ref<HTMLElement>()
const categoryChartRef = ref<HTMLElement>()

// 用户信息
const userInfo = ref({
  name: '管理员'
})

// 当前日期
const currentDate = ref(formatDate(new Date(), 'YYYY年MM月DD日'))

// 统计数据
const stats = reactive({
  todayOrders: 156,
  orderGrowth: 12.5,
  todayRevenue: 85690,
  revenueGrowth: 8.3,
  totalProducts: 1284,
  productChange: 5,
  totalUsers: 3567,
  userGrowth: 15.2
})

// 最近订单
const recentOrders = ref([
  {
    id: 1,
    orderNumber: 'ORD-20240305-001',
    customerName: '张三',
    amount: 1299.00,
    status: 'pending',
    createdAt: new Date()
  },
  {
    id: 2,
    orderNumber: 'ORD-20240305-002',
    customerName: '李四',
    amount: 899.00,
    status: 'completed',
    createdAt: new Date(Date.now() - 3600000)
  },
  {
    id: 3,
    orderNumber: 'ORD-20240305-003',
    customerName: '王五',
    amount: 2150.00,
    status: 'shipping',
    createdAt: new Date(Date.now() - 7200000)
  },
  {
    id: 4,
    orderNumber: 'ORD-20240305-004',
    customerName: '赵六',
    amount: 765.00,
    status: 'completed',
    createdAt: new Date(Date.now() - 10800000)
  }
])

// 热销产品
const topProducts = ref([
  {
    id: 1,
    name: '时尚运动鞋',
    image: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=150&h=150&fit=crop&crop=center',
    price: 299.00,
    sales: 245
  },
  {
    id: 2,
    name: '商务休闲裤',
    image: 'https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=150&h=150&fit=crop&crop=center',
    price: 189.00,
    sales: 198
  },
  {
    id: 3,
    name: '经典白衬衫',
    image: 'https://images.unsplash.com/photo-1586363104862-3a5e2ab60d99?w=150&h=150&fit=crop&crop=center',
    price: 128.00,
    sales: 167
  },
  {
    id: 4,
    name: '潮流牛仔裤',
    image: 'https://images.unsplash.com/photo-1542272604-787c3835535d?w=150&h=150&fit=crop&crop=center',
    price: 159.00,
    sales: 142
  }
])

// 方法
const quickAction = (action: string) => {
  switch (action) {
    case 'add-product':
      router.push('/admin/products')
      break
    case 'import-products':
      // 导入产品逻辑
      break
    case 'collection':
      router.push('/admin/collection')
      break
    case 'view-orders':
      router.push('/admin/orders')
      break
  }
}

const viewAllOrders = () => {
  router.push('/admin/orders')
}

const viewAllProducts = () => {
  router.push('/admin/products')
}

const getOrderStatusType = (status: string) => {
  const types: Record<string, string> = {
    pending: 'warning',
    completed: 'success',
    shipping: 'primary',
    cancelled: 'danger'
  }
  return types[status] || ''
}

const getOrderStatusText = (status: string) => {
  const texts: Record<string, string> = {
    pending: '待处理',
    completed: '已完成',
    shipping: '配送中',
    cancelled: '已取消'
  }
  return texts[status] || status
}

const loadSalesChart = () => {
  // 这里应该加载销售图表数据
  // 使用 ECharts 或其他图表库
  console.log('加载销售图表:', salesPeriod.value)
}

const loadCategoryChart = () => {
  // 这里应该加载分类分布图表数据
  console.log('加载分类图表')
}

// 生命周期
onMounted(async () => {
  await nextTick()
  loadSalesChart()
  loadCategoryChart()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.welcome-section {
  margin-bottom: 20px;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.welcome-card :deep(.el-card__body) {
  padding: 24px;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.welcome-text p {
  margin: 0;
  opacity: 0.9;
}

.welcome-image img {
  height: 80px;
  opacity: 0.8;
}

.stats-section {
  margin-bottom: 20px;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
  color: white;
}

.stat-icon.orders {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.stat-icon.revenue {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.stat-icon.products {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
}

.stat-icon.users {
  background: linear-gradient(135deg, #43e97b, #38f9d7);
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-change {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.stat-change.positive {
  color: #67c23a;
}

.stat-change.negative {
  color: #f56c6c;
}

.stat-change.neutral {
  color: #909399;
}

.charts-section {
  margin-bottom: 20px;
}

.chart-card {
  height: 400px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: 320px;
  width: 100%;
}

.content-section {
  margin-bottom: 20px;
}

.quick-actions-card {
  margin-bottom: 20px;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.system-status-card .system-status {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-label {
  font-size: 14px;
  color: #606266;
}

.recent-orders-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.top-products {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  border-radius: 8px;
  transition: background-color 0.3s;
}

.product-item:hover {
  background-color: #f5f7fa;
}

.product-rank {
  width: 24px;
  height: 24px;
  background-color: #e4e7ed;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  color: #606266;
}

.product-item:first-child .product-rank {
  background-color: #f56c6c;
  color: white;
}

.product-item:nth-child(2) .product-rank {
  background-color: #e6a23c;
  color: white;
}

.product-item:nth-child(3) .product-rank {
  background-color: #409eff;
  color: white;
}

.product-image {
  width: 40px;
  height: 40px;
  border-radius: 4px;
}

.image-slot {
  width: 40px;
  height: 40px;
  background-color: #f5f7fa;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.product-sales {
  font-size: 12px;
  color: #909399;
}

.product-price {
  font-size: 16px;
  font-weight: bold;
  color: #e6a23c;
}
</style>