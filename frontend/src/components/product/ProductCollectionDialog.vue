<template>
  <el-dialog
    v-model="dialogVisible"
    title="产品采集"
    width="90%"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="collection-container">
      <!-- 采集方式选择 -->
      <el-card class="collection-method-card">
        <template #header>
          <span>采集方式</span>
        </template>
        
        <el-radio-group v-model="collectionMethod" class="method-group">
          <el-radio label="url" size="large">
            <div class="method-option">
              <el-icon><Link /></el-icon>
              <div class="method-content">
                <div class="method-title">URL采集</div>
                <div class="method-desc">直接输入产品页面链接进行采集</div>
              </div>
            </div>
          </el-radio>
          
          <el-radio label="search" size="large">
            <div class="method-option">
              <el-icon><Search /></el-icon>
              <div class="method-content">
                <div class="method-title">关键词搜索</div>
                <div class="method-desc">在多个平台搜索产品关键词</div>
              </div>
            </div>
          </el-radio>
          
          <el-radio label="batch" size="large">
            <div class="method-option">
              <el-icon><List /></el-icon>
              <div class="method-content">
                <div class="method-title">批量采集</div>
                <div class="method-desc">批量导入多个产品链接</div>
              </div>
            </div>
          </el-radio>
        </el-radio-group>
      </el-card>

      <!-- URL采集 -->
      <el-card v-if="collectionMethod === 'url'" class="collection-form-card">
        <template #header>
          <span>URL采集</span>
        </template>
        
        <div class="url-collection">
          <el-form :model="urlForm" label-width="100px">
            <el-form-item label="产品链接">
              <el-input
                v-model="urlForm.url"
                placeholder="请输入产品页面URL，支持淘宝、天猫、1688、拼多多等平台"
                clearable
              >
                <template #append>
                  <el-button 
                    type="primary" 
                    :loading="collecting"
                    @click="collectFromUrl"
                  >
                    采集
                  </el-button>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item label="支持平台">
              <div class="supported-platforms">
                <el-tag
                  v-for="platform in supportedPlatforms"
                  :key="platform"
                  class="platform-tag"
                >
                  {{ platform }}
                </el-tag>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </el-card>

      <!-- 关键词搜索 -->
      <el-card v-if="collectionMethod === 'search'" class="collection-form-card">
        <template #header>
          <span>关键词搜索</span>
        </template>
        
        <div class="search-collection">
          <el-form :model="searchForm" label-width="100px">
            <el-form-item label="搜索关键词">
              <el-input
                v-model="searchForm.keyword"
                placeholder="请输入要搜索的产品关键词"
                clearable
              />
            </el-form-item>

            <el-form-item label="采集数量">
              <el-input-number
                v-model="searchForm.limit"
                :min="1"
                :max="100"
                placeholder="每个平台采集数量"
              />
            </el-form-item>

            <el-form-item label="选择平台">
              <el-checkbox-group v-model="searchForm.platforms">
                <el-checkbox
                  v-for="platform in supportedPlatforms"
                  :key="platform"
                  :label="platform"
                >
                  {{ platform }}
                </el-checkbox>
              </el-checkbox-group>
            </el-form-item>

            <el-form-item>
              <el-button 
                type="primary" 
                :loading="collecting"
                @click="searchProducts"
              >
                开始搜索
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-card>

      <!-- 批量采集 -->
      <el-card v-if="collectionMethod === 'batch'" class="collection-form-card">
        <template #header>
          <span>批量采集</span>
        </template>
        
        <div class="batch-collection">
          <el-form :model="batchForm" label-width="100px">
            <el-form-item label="批量链接">
              <el-input
                v-model="batchForm.urls"
                type="textarea"
                :rows="8"
                placeholder="请输入产品链接，每行一个URL"
              />
              <div class="batch-tips">
                <el-alert
                  title="批量采集说明"
                  type="info"
                  show-icon
                  :closable="false"
                >
                  <ul>
                    <li>每行输入一个产品链接</li>
                    <li>支持淘宝、天猫、1688、拼多多等平台</li>
                    <li>建议每次不超过50个链接</li>
                    <li>系统会自动过滤无效链接</li>
                  </ul>
                </el-alert>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button 
                type="primary" 
                :loading="collecting"
                @click="batchCollect"
              >
                开始批量采集
              </el-button>
              <el-button @click="clearBatchUrls">清空</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-card>

      <!-- 采集进度 -->
      <el-card v-if="collecting || collectionResults.length > 0" class="progress-card">
        <template #header>
          <span>采集进度</span>
        </template>
        
        <div class="collection-progress">
          <el-progress
            v-if="collecting"
            :percentage="progressPercentage"
            :status="progressStatus"
            :stroke-width="8"
          />
          
          <div v-if="collecting" class="progress-info">
            <p>正在采集中... {{ currentProgress }}/{{ totalProgress }}</p>
            <p v-if="currentCollectingUrl" class="current-url">
              当前采集: {{ currentCollectingUrl }}
            </p>
          </div>
        </div>
      </el-card>

      <!-- 采集结果 -->
      <el-card v-if="collectionResults.length > 0" class="results-card">
        <template #header>
          <div class="results-header">
            <span>采集结果 ({{ collectionResults.length }})</span>
            <div class="results-actions">
              <el-button 
                type="primary" 
                :disabled="selectedResults.length === 0"
                @click="importSelected"
              >
                导入选中 ({{ selectedResults.length }})
              </el-button>
              <el-button @click="clearResults">清空结果</el-button>
            </div>
          </div>
        </template>

        <div class="results-list">
          <el-table
            ref="resultsTable"
            :data="collectionResults"
            @selection-change="handleSelectionChange"
            max-height="400"
          >
            <el-table-column type="selection" width="55" />
            
            <el-table-column label="产品图片" width="80">
              <template #default="{ row }">
                <el-image
                  v-if="row.imageUrl"
                  :src="row.imageUrl"
                  class="result-image"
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

            <el-table-column prop="title" label="产品标题" min-width="200" />

            <el-table-column label="价格" width="120">
              <template #default="{ row }">
                <span class="price">¥{{ row.price }}</span>
              </template>
            </el-table-column>

            <el-table-column prop="platform" label="平台" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ row.platform }}</el-tag>
              </template>
            </el-table-column>

            <el-table-column label="销量" width="80">
              <template #default="{ row }">
                {{ row.salesCount || '-' }}
              </template>
            </el-table-column>

            <el-table-column label="评分" width="100">
              <template #default="{ row }">
                <el-rate
                  v-if="row.rating"
                  :model-value="row.rating"
                  disabled
                  size="small"
                />
                <span v-else>-</span>
              </template>
            </el-table-column>

            <el-table-column label="采集状态" width="100">
              <template #default="{ row }">
                <el-tag
                  :type="row.success ? 'success' : 'danger'"
                  size="small"
                >
                  {{ row.success ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button 
                  size="small" 
                  @click="previewProduct(row)"
                >
                  预览
                </el-button>
                <el-button 
                  size="small" 
                  type="primary"
                  :disabled="!row.success"
                  @click="importSingle(row)"
                >
                  导入
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>

      <!-- 统计信息 -->
      <el-card v-if="collectionStats" class="stats-card">
        <template #header>
          <span>采集统计</span>
        </template>
        
        <div class="collection-stats">
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="stat-item">
                <div class="stat-number">{{ collectionStats.total }}</div>
                <div class="stat-label">总计</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item success">
                <div class="stat-number">{{ collectionStats.success }}</div>
                <div class="stat-label">成功</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item failed">
                <div class="stat-number">{{ collectionStats.failed }}</div>
                <div class="stat-label">失败</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item imported">
                <div class="stat-number">{{ collectionStats.imported }}</div>
                <div class="stat-label">已导入</div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-card>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">关闭</el-button>
      </div>
    </template>

    <!-- 产品预览对话框 -->
    <el-dialog
      v-model="showPreview"
      title="产品预览"
      width="800px"
    >
      <div v-if="previewData" class="product-preview">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-image
              :src="previewData.imageUrl"
              class="preview-main-image"
              fit="contain"
            />
          </el-col>
          <el-col :span="12">
            <div class="preview-info">
              <h3 class="preview-title">{{ previewData.title }}</h3>
              <div class="preview-price">¥{{ previewData.price }}</div>
              <div class="preview-meta">
                <p><strong>平台:</strong> {{ previewData.platform }}</p>
                <p><strong>销量:</strong> {{ previewData.salesCount || '-' }}</p>
                <p><strong>评分:</strong> {{ previewData.rating || '-' }}</p>
                <p><strong>来源:</strong> <el-link :href="previewData.sourceUrl" target="_blank">查看原页面</el-link></p>
              </div>
              <div v-if="previewData.description" class="preview-description">
                <h4>产品描述</h4>
                <p>{{ previewData.description }}</p>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Link, Search, List, Picture
} from '@element-plus/icons-vue'
import { collectionApi } from '@/api/product'

// Props
interface Props {
  modelValue: boolean
}

const props = defineProps<Props>()

// Emits
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  success: []
}>()

// 响应式数据
const dialogVisible = ref(false)
const collectionMethod = ref('url')
const collecting = ref(false)
const collectionResults = ref<any[]>([])
const selectedResults = ref<any[]>([])
const showPreview = ref(false)
const previewData = ref<any>(null)

// 采集进度
const currentProgress = ref(0)
const totalProgress = ref(0)
const currentCollectingUrl = ref('')

// 支持的平台
const supportedPlatforms = ref(['淘宝', '天猫', '1688', '拼多多', 'Amazon', 'AliExpress'])

// 表单数据
const urlForm = reactive({
  url: ''
})

const searchForm = reactive({
  keyword: '',
  limit: 20,
  platforms: ['淘宝', '天猫', '1688']
})

const batchForm = reactive({
  urls: ''
})

// 计算属性
const progressPercentage = computed(() => {
  if (totalProgress.value === 0) return 0
  return Math.round((currentProgress.value / totalProgress.value) * 100)
})

const progressStatus = computed(() => {
  if (collecting.value) return undefined
  return progressPercentage.value === 100 ? 'success' : 'exception'
})

const collectionStats = computed(() => {
  if (collectionResults.value.length === 0) return null
  
  const total = collectionResults.value.length
  const success = collectionResults.value.filter(item => item.success).length
  const failed = total - success
  const imported = collectionResults.value.filter(item => item.imported).length
  
  return { total, success, failed, imported }
})

// 监听对话框显示状态
watch(() => props.modelValue, (value) => {
  dialogVisible.value = value
})

watch(dialogVisible, (value) => {
  emit('update:modelValue', value)
  if (!value) {
    // 关闭时重置数据
    resetData()
  }
})

// 方法
const resetData = () => {
  collectionMethod.value = 'url'
  collecting.value = false
  collectionResults.value = []
  selectedResults.value = []
  currentProgress.value = 0
  totalProgress.value = 0
  currentCollectingUrl.value = ''
  
  Object.assign(urlForm, { url: '' })
  Object.assign(searchForm, { keyword: '', limit: 20, platforms: ['淘宝', '天猫', '1688'] })
  Object.assign(batchForm, { urls: '' })
}

const collectFromUrl = async () => {
  if (!urlForm.url.trim()) {
    ElMessage.warning('请输入产品链接')
    return
  }

  collecting.value = true
  currentProgress.value = 0
  totalProgress.value = 1
  currentCollectingUrl.value = urlForm.url

  try {
    const { data } = await collectionApi.collectProduct(urlForm.url)
    
    if (data.success && data.data) {
      collectionResults.value = [{
        ...data.data,
        success: true,
        sourceUrl: urlForm.url,
        imported: false
      }]
      ElMessage.success('采集成功')
    } else {
      collectionResults.value = [{
        success: false,
        sourceUrl: urlForm.url,
        error: data.message || '采集失败'
      }]
      ElMessage.error('采集失败: ' + (data.message || '未知错误'))
    }
  } catch (error) {
    ElMessage.error('采集失败')
    console.error('采集错误:', error)
    collectionResults.value = [{
      success: false,
      sourceUrl: urlForm.url,
      error: '网络错误或服务器异常'
    }]
  } finally {
    collecting.value = false
    currentProgress.value = 1
    currentCollectingUrl.value = ''
  }
}

const searchProducts = async () => {
  if (!searchForm.keyword.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  if (searchForm.platforms.length === 0) {
    ElMessage.warning('请选择至少一个平台')
    return
  }

  collecting.value = true
  collectionResults.value = []
  currentProgress.value = 0
  totalProgress.value = searchForm.platforms.length

  try {
    for (const platform of searchForm.platforms) {
      currentCollectingUrl.value = `正在搜索 ${platform} 平台...`
      
      const { data } = await collectionApi.collectProducts({
        platform: platform,
        keyword: searchForm.keyword,
        limit: searchForm.limit
      })

      if (data.success && data.data) {
        const platformResults = data.data.map((item: any) => ({
          ...item,
          platform: platform,
          success: true,
          imported: false
        }))
        collectionResults.value.push(...platformResults)
      }
      
      currentProgress.value++
      
      // 添加延迟避免请求过于频繁
      if (currentProgress.value < totalProgress.value) {
        await new Promise(resolve => setTimeout(resolve, 2000))
      }
    }
    
    ElMessage.success(`搜索完成，共找到 ${collectionResults.value.length} 个产品`)
  } catch (error) {
    ElMessage.error('搜索失败')
    console.error('搜索错误:', error)
  } finally {
    collecting.value = false
    currentCollectingUrl.value = ''
  }
}

const batchCollect = async () => {
  const urls = batchForm.urls.trim().split('\n').filter(url => url.trim())
  
  if (urls.length === 0) {
    ElMessage.warning('请输入产品链接')
    return
  }

  if (urls.length > 50) {
    ElMessage.warning('一次最多采集50个链接')
    return
  }

  collecting.value = true
  collectionResults.value = []
  currentProgress.value = 0
  totalProgress.value = urls.length

  try {
    for (const url of urls) {
      currentCollectingUrl.value = url
      
      try {
        const { data } = await collectionApi.collectProduct(url.trim())
        
        if (data.success && data.data) {
          collectionResults.value.push({
            ...data.data,
            success: true,
            sourceUrl: url,
            imported: false
          })
        } else {
          collectionResults.value.push({
            success: false,
            sourceUrl: url,
            error: data.message || '采集失败'
          })
        }
      } catch (error) {
        collectionResults.value.push({
          success: false,
          sourceUrl: url,
          error: '采集异常'
        })
      }
      
      currentProgress.value++
      
      // 添加延迟避免请求过于频繁
      if (currentProgress.value < totalProgress.value) {
        await new Promise(resolve => setTimeout(resolve, 1000))
      }
    }
    
    const successCount = collectionResults.value.filter(item => item.success).length
    ElMessage.success(`批量采集完成，成功 ${successCount}/${urls.length} 个产品`)
  } catch (error) {
    ElMessage.error('批量采集失败')
    console.error('批量采集错误:', error)
  } finally {
    collecting.value = false
    currentCollectingUrl.value = ''
  }
}

const clearBatchUrls = () => {
  batchForm.urls = ''
}

const handleSelectionChange = (selection: any[]) => {
  selectedResults.value = selection.filter(item => item.success)
}

const previewProduct = (product: any) => {
  previewData.value = product
  showPreview.value = true
}

const importSelected = async () => {
  if (selectedResults.value.length === 0) {
    ElMessage.warning('请选择要导入的产品')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要导入选中的 ${selectedResults.value.length} 个产品吗？`,
      '确认导入',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    // 这里应该调用导入API
    // await productApi.batchImportCollectedProducts(selectedResults.value)
    
    // 标记为已导入
    selectedResults.value.forEach(item => {
      item.imported = true
    })
    
    ElMessage.success(`成功导入 ${selectedResults.value.length} 个产品`)
    emit('success')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('导入失败')
    }
  }
}

const importSingle = async (product: any) => {
  try {
    // 这里应该调用单个导入API
    // await productApi.createProductFromCollectedData(product)
    
    product.imported = true
    ElMessage.success('产品导入成功')
    emit('success')
  } catch (error) {
    ElMessage.error('导入失败')
  }
}

const clearResults = () => {
  collectionResults.value = []
  selectedResults.value = []
}

const handleClose = () => {
  dialogVisible.value = false
}
</script>

<style scoped>
.collection-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.collection-method-card .method-group {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.method-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.3s;
}

.method-option:hover {
  border-color: #409eff;
  background-color: #f0f9ff;
}

.method-content .method-title {
  font-weight: 600;
  margin-bottom: 4px;
}

.method-content .method-desc {
  font-size: 14px;
  color: #909399;
}

.supported-platforms {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.platform-tag {
  margin: 0;
}

.batch-tips {
  margin-top: 12px;
}

.batch-tips ul {
  margin: 0;
  padding-left: 20px;
}

.batch-tips li {
  margin-bottom: 4px;
}

.progress-card .collection-progress {
  .progress-info {
    margin-top: 16px;
    text-align: center;
  }

  .current-url {
    font-size: 12px;
    color: #909399;
    word-break: break-all;
  }
}

.results-card .results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.results-actions {
  display: flex;
  gap: 8px;
}

.result-image {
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

.price {
  color: #e6a23c;
  font-weight: 600;
}

.stats-card .collection-stats {
  .stat-item {
    text-align: center;
    padding: 16px;
    border-radius: 8px;
    background-color: #f8f9fa;
  }

  .stat-item.success {
    background-color: #f0f9ff;
    color: #67c23a;
  }

  .stat-item.failed {
    background-color: #fef0f0;
    color: #f56c6c;
  }

  .stat-item.imported {
    background-color: #f0f9ff;
    color: #409eff;
  }

  .stat-number {
    font-size: 24px;
    font-weight: bold;
    margin-bottom: 4px;
  }

  .stat-label {
    font-size: 14px;
    opacity: 0.8;
  }
}

.product-preview {
  .preview-main-image {
    width: 100%;
    max-height: 400px;
  }

  .preview-info {
    padding-left: 20px;
  }

  .preview-title {
    margin: 0 0 16px 0;
    font-size: 18px;
    line-height: 1.4;
  }

  .preview-price {
    font-size: 24px;
    font-weight: bold;
    color: #e6a23c;
    margin-bottom: 16px;
  }

  .preview-meta {
    margin-bottom: 20px;
    
    p {
      margin: 8px 0;
      font-size: 14px;
    }
  }

  .preview-description {
    h4 {
      margin: 0 0 8px 0;
      font-size: 16px;
    }

    p {
      margin: 0;
      line-height: 1.6;
      color: #606266;
    }
  }
}

.dialog-footer {
  text-align: right;
}
</style>