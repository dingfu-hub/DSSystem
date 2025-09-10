<template>
  <div class="product-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">产品管理</h1>
      <div class="header-actions">
        <el-button 
          type="primary" 
          icon="Plus" 
          @click="showCreateProduct = true"
        >
          添加产品
        </el-button>
        <el-button 
          icon="Upload" 
          @click="showCollectionDialog = true"
        >
          产品采集
        </el-button>
        <el-button 
          icon="Download" 
          @click="exportProducts"
        >
          导出产品
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-number">{{ statistics.totalProducts }}</div>
              <div class="stats-label">总产品数</div>
            </div>
            <el-icon class="stats-icon" color="#409EFF">
              <Goods />
            </el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-number">{{ statistics.publishedProducts }}</div>
              <div class="stats-label">已发布</div>
            </div>
            <el-icon class="stats-icon" color="#67C23A">
              <Check />
            </el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-number">{{ statistics.lowStockProducts }}</div>
              <div class="stats-label">低库存</div>
            </div>
            <el-icon class="stats-icon" color="#E6A23C">
              <Warning />
            </el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-number">{{ statistics.outOfStockProducts }}</div>
              <div class="stats-label">缺货</div>
            </div>
            <el-icon class="stats-icon" color="#F56C6C">
              <Close />
            </el-icon>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <div class="search-form">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchForm.keyword"
              placeholder="搜索产品名称、SKU"
              prefix-icon="Search"
              clearable
              @input="debounceSearch"
            />
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.status"
              placeholder="产品状态"
              clearable
            >
              <el-option label="全部" value="" />
              <el-option label="草稿" value="DRAFT" />
              <el-option label="已发布" value="PUBLISHED" />
              <el-option label="已停产" value="DISCONTINUED" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.categoryId"
              placeholder="产品分类"
              clearable
            >
              <el-option label="全部分类" :value="null" />
              <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.brandId"
              placeholder="品牌"
              clearable
            >
              <el-option label="全部品牌" :value="null" />
              <el-option
                v-for="brand in brands"
                :key="brand.id"
                :label="brand.name"
                :value="brand.id"
              />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="searchProducts">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
            <el-button 
              type="info" 
              @click="showAdvancedSearch = !showAdvancedSearch"
            >
              高级搜索
            </el-button>
          </el-col>
        </el-row>

        <!-- 高级搜索 -->
        <div v-show="showAdvancedSearch" class="advanced-search">
          <el-divider content-position="left">高级搜索</el-divider>
          <el-row :gutter="20">
            <el-col :span="6">
              <label class="search-label">价格范围</label>
              <el-input-number
                v-model="searchForm.minPrice"
                placeholder="最低价格"
                :min="0"
                :precision="2"
                controls-position="right"
              />
              <span class="price-separator">-</span>
              <el-input-number
                v-model="searchForm.maxPrice"
                placeholder="最高价格"
                :min="0"
                :precision="2"
                controls-position="right"
              />
            </el-col>
            <el-col :span="4">
              <label class="search-label">可见性</label>
              <el-select v-model="searchForm.visibility" clearable>
                <el-option label="全部" value="" />
                <el-option label="公开" value="PUBLIC" />
                <el-option label="私有" value="PRIVATE" />
                <el-option label="仅B2B" value="B2B_ONLY" />
                <el-option label="仅B2C" value="B2C_ONLY" />
              </el-select>
            </el-col>
            <el-col :span="4">
              <label class="search-label">特色产品</label>
              <el-select v-model="searchForm.isFeatured" clearable>
                <el-option label="全部" :value="null" />
                <el-option label="特色产品" :value="true" />
                <el-option label="普通产品" :value="false" />
              </el-select>
            </el-col>
            <el-col :span="6">
              <label class="search-label">产品标签</label>
              <el-select
                v-model="searchForm.tags"
                multiple
                placeholder="选择标签"
                clearable
              >
                <el-option
                  v-for="tag in availableTags"
                  :key="tag"
                  :label="tag"
                  :value="tag"
                />
              </el-select>
            </el-col>
          </el-row>
        </div>
      </div>
    </el-card>

    <!-- 产品列表 -->
    <el-card class="product-list-card">
      <template #header>
        <div class="card-header">
          <span>产品列表</span>
          <div class="header-right">
            <el-button-group>
              <el-button
                :type="viewMode === 'table' ? 'primary' : ''"
                icon="List"
                @click="viewMode = 'table'"
              />
              <el-button
                :type="viewMode === 'grid' ? 'primary' : ''"
                icon="Grid"
                @click="viewMode = 'grid'"
              />
            </el-button-group>
          </div>
        </div>
      </template>

      <!-- 批量操作 -->
      <div v-if="selectedProducts.length > 0" class="batch-actions">
        <span>已选择 {{ selectedProducts.length }} 个产品</span>
        <el-button type="primary" size="small" @click="batchPublish">
          批量发布
        </el-button>
        <el-button size="small" @click="batchUnpublish">
          批量下架
        </el-button>
        <el-button type="danger" size="small" @click="batchDelete">
          批量删除
        </el-button>
      </div>

      <!-- 表格视图 -->
      <el-table
        v-if="viewMode === 'table'"
        ref="productTable"
        v-loading="loading"
        :data="products"
        @selection-change="handleSelectionChange"
        @sort-change="handleSortChange"
      >
        <el-table-column type="selection" width="55" />
        
        <el-table-column label="产品图片" width="80">
          <template #default="{ row }">
            <el-image
              v-if="row.images && row.images.length > 0"
              :src="row.images[0].url"
              :alt="row.name"
              class="product-thumb"
              fit="cover"
            >
              <template #error>
                <div class="image-slot">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div v-else class="image-slot">
              <el-icon><Picture /></el-icon>
            </div>
          </template>
        </el-table-column>

        <el-table-column 
          prop="name" 
          label="产品名称" 
          sortable="custom"
          min-width="200"
        >
          <template #default="{ row }">
            <div class="product-name">
              <el-link type="primary" @click="viewProduct(row.id)">
                {{ row.name }}
              </el-link>
              <div class="product-sku">SKU: {{ row.sku }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="category.name" label="分类" width="120" />
        <el-table-column prop="brand.name" label="品牌" width="120" />

        <el-table-column label="价格" width="150" sortable="custom">
          <template #default="{ row }">
            <div class="price-info">
              <div class="retail-price">零售: ¥{{ row.retailPrice }}</div>
              <div class="wholesale-price">批发: ¥{{ row.wholesalePrice }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column 
          prop="stockQuantity" 
          label="库存" 
          width="100" 
          sortable="custom"
        >
          <template #default="{ row }">
            <span 
              :class="{
                'low-stock': row.stockQuantity <= row.lowStockThreshold,
                'out-of-stock': row.stockQuantity === 0
              }"
            >
              {{ row.stockQuantity }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="getStatusType(row.status)" 
              size="small"
            >
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="特色" width="80">
          <template #default="{ row }">
            <el-icon v-if="row.isFeatured" color="#f59e0b">
              <Star />
            </el-icon>
          </template>
        </el-table-column>

        <el-table-column prop="updatedAt" label="更新时间" width="150" sortable="custom">
          <template #default="{ row }">
            {{ formatDate(row.updatedAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewProduct(row.id)">
              查看
            </el-button>
            <el-button size="small" type="primary" @click="editProduct(row)">
              编辑
            </el-button>
            <el-dropdown @command="handleAction">
              <el-button size="small">
                更多<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item 
                    :command="{ action: 'publish', id: row.id }"
                    :disabled="row.status === 'PUBLISHED'"
                  >
                    发布
                  </el-dropdown-item>
                  <el-dropdown-item 
                    :command="{ action: 'unpublish', id: row.id }"
                    :disabled="row.status !== 'PUBLISHED'"
                  >
                    下架
                  </el-dropdown-item>
                  <el-dropdown-item 
                    :command="{ action: 'featured', id: row.id, value: !row.isFeatured }"
                  >
                    {{ row.isFeatured ? '取消特色' : '设为特色' }}
                  </el-dropdown-item>
                  <el-dropdown-item 
                    :command="{ action: 'duplicate', id: row.id }"
                  >
                    复制
                  </el-dropdown-item>
                  <el-dropdown-item 
                    :command="{ action: 'delete', id: row.id }" 
                    divided
                  >
                    删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <!-- 网格视图 -->
      <div v-else class="product-grid">
        <div 
          v-for="product in products" 
          :key="product.id" 
          class="product-card"
        >
          <ProductCard 
            :product="product"
            @edit="editProduct"
            @delete="deleteProduct"
            @view="viewProduct"
          />
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 产品创建/编辑对话框 -->
    <ProductForm
      v-model="showCreateProduct"
      :product="editingProduct"
      @success="handleProductSaved"
    />

    <!-- 产品采集对话框 -->
    <ProductCollectionDialog
      v-model="showCollectionDialog"
      @success="handleCollectionSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Upload, Download, Goods, Check, Warning, Close,
  Search, List, Grid, Picture, Star, ArrowDown
} from '@element-plus/icons-vue'
import { productApi, categoryApi, brandApi, type Product, type Category, type Brand } from '@/api/product'
import ProductCard from '@/components/product/ProductCard.vue'
import ProductForm from '@/components/product/ProductForm.vue'
import ProductCollectionDialog from '@/components/product/ProductCollectionDialog.vue'
import { debounce } from '@/utils'
import { formatDate } from '@/utils/date'

// 响应式数据
const loading = ref(false)
const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const brands = ref<Brand[]>([])
const selectedProducts = ref<Product[]>([])
const showCreateProduct = ref(false)
const showCollectionDialog = ref(false)
const showAdvancedSearch = ref(false)
const editingProduct = ref<Product | null>(null)
const viewMode = ref<'table' | 'grid'>('table')

// 搜索表单
const searchForm = reactive({
  keyword: '',
  status: '',
  categoryId: null as number | null,
  brandId: null as number | null,
  minPrice: null as number | null,
  maxPrice: null as number | null,
  visibility: '',
  isFeatured: null as boolean | null,
  tags: [] as string[]
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 排序信息
const sortInfo = reactive({
  prop: '',
  order: ''
})

// 统计信息
const statistics = reactive({
  totalProducts: 0,
  publishedProducts: 0,
  draftProducts: 0,
  outOfStockProducts: 0,
  lowStockProducts: 0
})

// 可用标签
const availableTags = ref<string[]>([
  '新品', '热销', '促销', '限量', '预售', '包邮'
])

// 计算属性
const searchParams = computed(() => ({
  page: pagination.page - 1, // 后端从0开始
  size: pagination.size,
  sort: sortInfo.prop ? `${sortInfo.prop},${sortInfo.order === 'ascending' ? 'asc' : 'desc'}` : undefined,
  ...searchForm
}))

// 防抖搜索
const debounceSearch = debounce(() => {
  searchProducts()
}, 500)

// 方法
const loadProducts = async () => {
  loading.value = true
  try {
    const { data } = await productApi.getProducts(searchParams.value)
    products.value = data.data.content
    pagination.total = data.data.totalElements
  } catch (error) {
    ElMessage.error('加载产品列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const { data } = await categoryApi.getCategories({ size: 1000 })
    categories.value = data.data.content
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadBrands = async () => {
  try {
    const { data } = await brandApi.getBrands({ size: 1000 })
    brands.value = data.data.content
  } catch (error) {
    console.error('加载品牌失败:', error)
  }
}

const loadStatistics = async () => {
  try {
    const { data } = await productApi.getStatistics()
    Object.assign(statistics, data.data)
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

const searchProducts = () => {
  pagination.page = 1
  loadProducts()
}

const resetSearch = () => {
  Object.assign(searchForm, {
    keyword: '',
    status: '',
    categoryId: null,
    brandId: null,
    minPrice: null,
    maxPrice: null,
    visibility: '',
    isFeatured: null,
    tags: []
  })
  searchProducts()
}

const handleSelectionChange = (selection: Product[]) => {
  selectedProducts.value = selection
}

const handleSortChange = ({ prop, order }: { prop: string; order: string }) => {
  sortInfo.prop = prop
  sortInfo.order = order
  loadProducts()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  loadProducts()
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.page = 1
  loadProducts()
}

const viewProduct = (id: number) => {
  // 跳转到产品详情页
  console.log('查看产品:', id)
}

const editProduct = (product: Product) => {
  editingProduct.value = product
  showCreateProduct.value = true
}

const deleteProduct = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个产品吗？', '警告', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await productApi.deleteProduct(id)
    ElMessage.success('删除成功')
    loadProducts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleAction = async ({ action, id, value }: any) => {
  try {
    switch (action) {
      case 'publish':
        await productApi.publishProduct(id)
        ElMessage.success('发布成功')
        break
      case 'unpublish':
        await productApi.unpublishProduct(id)
        ElMessage.success('下架成功')
        break
      case 'featured':
        await productApi.setFeatured(id, value)
        ElMessage.success(value ? '已设为特色产品' : '已取消特色')
        break
      case 'duplicate':
        // 复制产品逻辑
        ElMessage.info('复制功能开发中')
        break
      case 'delete':
        await deleteProduct(id)
        return
    }
    loadProducts()
    loadStatistics()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const batchPublish = async () => {
  try {
    const ids = selectedProducts.value.map(p => p.id)
    await productApi.publishProducts(ids)
    ElMessage.success('批量发布成功')
    loadProducts()
    loadStatistics()
  } catch (error) {
    ElMessage.error('批量发布失败')
  }
}

const batchUnpublish = async () => {
  try {
    const ids = selectedProducts.value.map(p => p.id)
    await productApi.unpublishProducts(ids)
    ElMessage.success('批量下架成功')
    loadProducts()
    loadStatistics()
  } catch (error) {
    ElMessage.error('批量下架失败')
  }
}

const batchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedProducts.value.length} 个产品吗？`,
      '警告',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const ids = selectedProducts.value.map(p => p.id)
    await productApi.deleteProducts(ids)
    ElMessage.success('批量删除成功')
    loadProducts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
    }
  }
}

const exportProducts = () => {
  ElMessage.info('导出功能开发中')
}

const handleProductSaved = () => {
  showCreateProduct.value = false
  editingProduct.value = null
  loadProducts()
  loadStatistics()
}

const handleCollectionSuccess = () => {
  showCollectionDialog.value = false
  loadProducts()
  loadStatistics()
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

// 生命周期
onMounted(() => {
  loadProducts()
  loadCategories()
  loadBrands()
  loadStatistics()
})
</script>

<style scoped>
.product-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.stats-cards {
  margin-bottom: 20px;
}

.stats-card {
  position: relative;
  overflow: hidden;
}

.stats-content {
  position: relative;
  z-index: 2;
}

.stats-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.stats-icon {
  position: absolute;
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 32px;
  opacity: 0.3;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  .el-row {
    margin-bottom: 0;
  }
}

.advanced-search {
  margin-top: 20px;
}

.search-label {
  display: block;
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.price-separator {
  margin: 0 8px;
  color: #909399;
}

.product-list-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.product-thumb {
  width: 50px;
  height: 50px;
  border-radius: 4px;
}

.image-slot {
  width: 50px;
  height: 50px;
  background-color: #f5f7fa;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

.product-name {
  .product-sku {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
}

.price-info {
  .retail-price {
    color: #e6a23c;
    font-weight: 500;
  }
  
  .wholesale-price {
    color: #909399;
    font-size: 12px;
    margin-top: 2px;
  }
}

.low-stock {
  color: #e6a23c !important;
}

.out-of-stock {
  color: #f56c6c !important;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>