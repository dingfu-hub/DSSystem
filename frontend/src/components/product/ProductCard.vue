<template>
  <el-card class="product-card" :body-style="{ padding: '0' }">
    <!-- 产品图片 -->
    <div class="product-image">
      <el-image
        v-if="product.images && product.images.length > 0"
        :src="product.images[0].url"
        :alt="product.name"
        class="image"
        fit="cover"
        @click="$emit('view', product.id)"
      >
        <template #error>
          <div class="image-slot">
            <el-icon><Picture /></el-icon>
          </div>
        </template>
      </el-image>
      <div v-else class="image-slot" @click="$emit('view', product.id)">
        <el-icon><Picture /></el-icon>
      </div>

      <!-- 状态标签 -->
      <div class="status-badges">
        <el-tag 
          v-if="product.isFeatured" 
          type="warning" 
          size="small"
          class="featured-badge"
        >
          <el-icon><Star /></el-icon>
          特色
        </el-tag>
        <el-tag 
          :type="getStatusType(product.status)" 
          size="small"
          class="status-badge"
        >
          {{ getStatusText(product.status) }}
        </el-tag>
      </div>

      <!-- 库存警告 -->
      <div v-if="product.stockQuantity === 0" class="stock-warning out-of-stock">
        缺货
      </div>
      <div 
        v-else-if="product.stockQuantity <= product.lowStockThreshold" 
        class="stock-warning low-stock"
      >
        低库存
      </div>
    </div>

    <!-- 产品信息 -->
    <div class="product-info">
      <div class="product-header">
        <h3 class="product-name" @click="$emit('view', product.id)">
          {{ product.name }}
        </h3>
        <div class="product-sku">SKU: {{ product.sku }}</div>
      </div>

      <div class="product-meta">
        <div v-if="product.category" class="meta-item">
          <el-icon><Folder /></el-icon>
          <span>{{ product.category.name }}</span>
        </div>
        <div v-if="product.brand" class="meta-item">
          <el-icon><Shop /></el-icon>
          <span>{{ product.brand.name }}</span>
        </div>
      </div>

      <div class="price-section">
        <div class="price-row">
          <span class="price-label">零售价:</span>
          <span class="retail-price">¥{{ formatPrice(product.retailPrice) }}</span>
        </div>
        <div class="price-row">
          <span class="price-label">批发价:</span>
          <span class="wholesale-price">¥{{ formatPrice(product.wholesalePrice) }}</span>
        </div>
      </div>

      <div class="stock-section">
        <div class="stock-info">
          <span class="stock-label">库存:</span>
          <span 
            class="stock-value"
            :class="{
              'low-stock': product.stockQuantity <= product.lowStockThreshold,
              'out-of-stock': product.stockQuantity === 0
            }"
          >
            {{ product.stockQuantity }}
          </span>
        </div>
        <div class="sales-info">
          <span class="sales-label">销量:</span>
          <span class="sales-value">{{ product.salesCount }}</span>
        </div>
      </div>

      <div class="rating-section" v-if="product.rating && product.reviewCount > 0">
        <el-rate
          v-model="product.rating"
          disabled
          show-score
          text-color="#ff9900"
          score-template="{value}"
          :max="5"
          size="small"
        />
        <span class="review-count">({{ product.reviewCount }})</span>
      </div>

      <div class="time-info">
        <span class="update-time">更新: {{ formatDate(product.updatedAt) }}</span>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="product-actions">
      <el-button size="small" @click="$emit('view', product.id)">
        查看
      </el-button>
      <el-button size="small" type="primary" @click="$emit('edit', product)">
        编辑
      </el-button>
      <el-dropdown @command="handleCommand" trigger="click">
        <el-button size="small">
          更多<el-icon class="el-icon--right"><arrow-down /></el-icon>
        </el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item 
              command="publish"
              :disabled="product.status === 'PUBLISHED'"
            >
              <el-icon><Upload /></el-icon>
              发布
            </el-dropdown-item>
            <el-dropdown-item 
              command="unpublish"
              :disabled="product.status !== 'PUBLISHED'"
            >
              <el-icon><Download /></el-icon>
              下架
            </el-dropdown-item>
            <el-dropdown-item :command="product.isFeatured ? 'unfeatured' : 'featured'">
              <el-icon><Star /></el-icon>
              {{ product.isFeatured ? '取消特色' : '设为特色' }}
            </el-dropdown-item>
            <el-dropdown-item command="duplicate">
              <el-icon><DocumentCopy /></el-icon>
              复制
            </el-dropdown-item>
            <el-dropdown-item command="stock" divided>
              <el-icon><Box /></el-icon>
              库存管理
            </el-dropdown-item>
            <el-dropdown-item command="price">
              <el-icon><Money /></el-icon>
              价格管理
            </el-dropdown-item>
            <el-dropdown-item command="delete" divided>
              <el-icon><Delete /></el-icon>
              删除
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { defineProps, defineEmits } from 'vue'
import {
  Picture, Star, Folder, Shop, ArrowDown, Upload, Download,
  DocumentCopy, Box, Money, Delete
} from '@element-plus/icons-vue'
import type { Product } from '@/api/product'
import { formatDate } from '@/utils/date'

// Props
defineProps<{
  product: Product
}>()

// Emits
const emit = defineEmits<{
  view: [id: number]
  edit: [product: Product]
  delete: [id: number]
  publish: [id: number]
  unpublish: [id: number]
  featured: [id: number, featured: boolean]
  duplicate: [id: number]
  stockManage: [id: number]
  priceManage: [id: number]
}>()

// 方法
const formatPrice = (price: number) => {
  return price.toFixed(2)
}

const getStatusType = (status: string) => {
  const types: Record<string, string> = {
    DRAFT: 'info',
    PUBLISHED: 'success',
    DISCONTINUED: 'danger'
  }
  return types[status] || ''
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    DISCONTINUED: '已停产'
  }
  return texts[status] || status
}

const handleCommand = (command: string) => {
  switch (command) {
    case 'publish':
      emit('publish', product.id)
      break
    case 'unpublish':
      emit('unpublish', product.id)
      break
    case 'featured':
      emit('featured', product.id, true)
      break
    case 'unfeatured':
      emit('featured', product.id, false)
      break
    case 'duplicate':
      emit('duplicate', product.id)
      break
    case 'stock':
      emit('stockManage', product.id)
      break
    case 'price':
      emit('priceManage', product.id)
      break
    case 'delete':
      emit('delete', product.id)
      break
  }
}
</script>

<style scoped>
.product-card {
  height: 100%;
  transition: all 0.3s;
  border-radius: 8px;
  overflow: hidden;
}

.product-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.product-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.image {
  width: 100%;
  height: 100%;
  cursor: pointer;
  transition: transform 0.3s;
}

.image:hover {
  transform: scale(1.05);
}

.image-slot {
  width: 100%;
  height: 100%;
  background-color: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 48px;
  cursor: pointer;
}

.status-badges {
  position: absolute;
  top: 8px;
  left: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.featured-badge,
.status-badge {
  backdrop-filter: blur(4px);
  background-color: rgba(255, 255, 255, 0.9) !important;
}

.stock-warning {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  color: white;
}

.stock-warning.low-stock {
  background-color: #e6a23c;
}

.stock-warning.out-of-stock {
  background-color: #f56c6c;
}

.product-info {
  padding: 16px;
}

.product-header {
  margin-bottom: 12px;
}

.product-name {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  cursor: pointer;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.product-name:hover {
  color: #409eff;
}

.product-sku {
  font-size: 12px;
  color: #909399;
}

.product-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #606266;
}

.meta-item .el-icon {
  font-size: 14px;
}

.price-section {
  margin-bottom: 12px;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.price-label {
  font-size: 12px;
  color: #909399;
}

.retail-price {
  font-size: 16px;
  font-weight: 600;
  color: #e6a23c;
}

.wholesale-price {
  font-size: 14px;
  color: #606266;
}

.stock-section {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 12px;
}

.stock-info,
.sales-info {
  display: flex;
  align-items: center;
  gap: 4px;
}

.stock-label,
.sales-label {
  color: #909399;
}

.stock-value {
  font-weight: 500;
  color: #67c23a;
}

.stock-value.low-stock {
  color: #e6a23c;
}

.stock-value.out-of-stock {
  color: #f56c6c;
}

.sales-value {
  font-weight: 500;
  color: #409eff;
}

.rating-section {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.review-count {
  font-size: 12px;
  color: #909399;
}

.time-info {
  margin-bottom: 12px;
}

.update-time {
  font-size: 11px;
  color: #c0c4cc;
}

.product-actions {
  padding: 12px 16px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 8px;
}

.product-actions .el-button {
  flex: 1;
}
</style>