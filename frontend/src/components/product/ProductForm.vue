<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑产品' : '添加产品'"
    width="80%"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      size="default"
    >
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="产品名称" prop="name">
                <el-input
                  v-model="form.name"
                  placeholder="请输入产品名称"
                  maxlength="200"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="产品SKU" prop="sku">
                <el-input
                  v-model="form.sku"
                  placeholder="请输入产品SKU"
                  maxlength="50"
                  @blur="checkSku"
                >
                  <template #append>
                    <el-button @click="generateSku">自动生成</el-button>
                  </template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="产品分类" prop="categoryId">
                <el-tree-select
                  v-model="form.categoryId"
                  :data="categoryTree"
                  :props="{ label: 'name', value: 'id', children: 'children' }"
                  placeholder="请选择产品分类"
                  clearable
                  check-strictly
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="产品品牌" prop="brandId">
                <el-select
                  v-model="form.brandId"
                  placeholder="请选择产品品牌"
                  clearable
                  filterable
                >
                  <el-option
                    v-for="brand in brands"
                    :key="brand.id"
                    :label="brand.name"
                    :value="brand.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="简短描述" prop="shortDescription">
            <el-input
              v-model="form.shortDescription"
              type="textarea"
              :rows="3"
              placeholder="请输入产品简短描述"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="详细描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="6"
              placeholder="请输入产品详细描述"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>

          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="产品状态" prop="status">
                <el-select v-model="form.status" placeholder="请选择状态">
                  <el-option label="草稿" value="DRAFT" />
                  <el-option label="已发布" value="PUBLISHED" />
                  <el-option label="已停产" value="DISCONTINUED" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="可见性" prop="visibility">
                <el-select v-model="form.visibility" placeholder="请选择可见性">
                  <el-option label="公开" value="PUBLIC" />
                  <el-option label="私有" value="PRIVATE" />
                  <el-option label="仅B2B" value="B2B_ONLY" />
                  <el-option label="仅B2C" value="B2C_ONLY" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="特色产品">
                <el-switch
                  v-model="form.isFeatured"
                  active-text="是"
                  inactive-text="否"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="产品标签">
            <el-select
              v-model="form.tags"
              multiple
              filterable
              allow-create
              placeholder="请选择或输入产品标签"
              style="width: 100%"
            >
              <el-option
                v-for="tag in availableTags"
                :key="tag"
                :label="tag"
                :value="tag"
              />
            </el-select>
          </el-form-item>
        </el-tab-pane>

        <!-- 价格库存 -->
        <el-tab-pane label="价格库存" name="price">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="零售价格" prop="retailPrice">
                <el-input-number
                  v-model="form.retailPrice"
                  :min="0"
                  :precision="2"
                  placeholder="零售价格"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="批发价格" prop="wholesalePrice">
                <el-input-number
                  v-model="form.wholesalePrice"
                  :min="0"
                  :precision="2"
                  placeholder="批发价格"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="成本价格">
                <el-input-number
                  v-model="form.costPrice"
                  :min="0"
                  :precision="2"
                  placeholder="成本价格"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="货币单位">
                <el-select v-model="form.currency" placeholder="请选择货币">
                  <el-option label="人民币 (CNY)" value="CNY" />
                  <el-option label="美元 (USD)" value="USD" />
                  <el-option label="欧元 (EUR)" value="EUR" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="库存数量" prop="stockQuantity">
                <el-input-number
                  v-model="form.stockQuantity"
                  :min="0"
                  placeholder="库存数量"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="低库存阈值">
                <el-input-number
                  v-model="form.lowStockThreshold"
                  :min="0"
                  placeholder="低库存阈值"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="产品重量 (kg)">
                <el-input-number
                  v-model="form.weight"
                  :min="0"
                  :precision="3"
                  placeholder="产品重量"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="产品尺寸">
                <el-input
                  v-model="form.dimensions"
                  placeholder="长×宽×高 (cm)"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- 产品图片 -->
        <el-tab-pane label="产品图片" name="images">
          <div class="image-upload-section">
            <div class="upload-tip">
              <el-alert
                title="图片上传提示"
                type="info"
                show-icon
                :closable="false"
              >
                <template #default>
                  <ul>
                    <li>支持JPG、PNG格式图片</li>
                    <li>单张图片大小不超过2MB</li>
                    <li>建议图片尺寸：800×800像素</li>
                    <li>第一张图片将作为主图显示</li>
                  </ul>
                </template>
              </el-alert>
            </div>

            <div class="image-list">
              <draggable
                v-model="form.images"
                item-key="id"
                class="image-grid"
                @end="updateImageOrder"
              >
                <template #item="{ element, index }">
                  <div class="image-item">
                    <el-image
                      :src="element.url"
                      :alt="element.altText"
                      class="product-image"
                      fit="cover"
                    />
                    <div class="image-overlay">
                      <div class="image-actions">
                        <el-button 
                          size="small" 
                          type="primary" 
                          icon="Edit"
                          @click="editImage(index)"
                        />
                        <el-button 
                          size="small" 
                          type="danger" 
                          icon="Delete"
                          @click="removeImage(index)"
                        />
                      </div>
                      <div class="image-order">{{ index + 1 }}</div>
                      <div v-if="index === 0" class="primary-badge">主图</div>
                    </div>
                  </div>
                </template>
              </draggable>

              <!-- 上传区域 -->
              <el-upload
                ref="uploadRef"
                class="image-uploader"
                action="#"
                :auto-upload="false"
                :on-change="handleImageChange"
                :before-upload="beforeImageUpload"
                accept="image/jpeg,image/png"
                multiple
              >
                <div class="upload-area">
                  <el-icon class="upload-icon"><Plus /></el-icon>
                  <div class="upload-text">点击上传图片</div>
                </div>
              </el-upload>
            </div>
          </div>
        </el-tab-pane>

        <!-- SEO设置 -->
        <el-tab-pane label="SEO设置" name="seo">
          <el-form-item label="SEO标题">
            <el-input
              v-model="form.seoTitle"
              placeholder="SEO标题，建议50-60个字符"
              maxlength="60"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="SEO描述">
            <el-input
              v-model="form.seoDescription"
              type="textarea"
              :rows="4"
              placeholder="SEO描述，建议150-160个字符"
              maxlength="160"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="SEO关键词">
            <el-input
              v-model="form.seoKeywords"
              placeholder="SEO关键词，用逗号分隔"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-tab-pane>
      </el-tabs>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button @click="saveDraft">保存草稿</el-button>
        <el-button type="primary" @click="saveProduct">
          {{ isEdit ? '更新产品' : '创建产品' }}
        </el-button>
      </div>
    </template>

    <!-- 图片编辑对话框 -->
    <el-dialog
      v-model="showImageEditor"
      title="编辑图片信息"
      width="600px"
    >
      <el-form :model="editingImage" label-width="100px">
        <el-form-item label="图片预览">
          <el-image
            v-if="editingImage"
            :src="editingImage.url"
            class="preview-image"
            fit="contain"
          />
        </el-form-item>
        <el-form-item label="替代文本">
          <el-input
            v-model="editingImage.altText"
            placeholder="图片替代文本，用于SEO和无障碍访问"
          />
        </el-form-item>
        <el-form-item label="是否主图">
          <el-switch
            v-model="editingImage.isPrimary"
            active-text="是"
            inactive-text="否"
            @change="handlePrimaryChange"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showImageEditor = false">取消</el-button>
        <el-button type="primary" @click="saveImageEdit">确定</el-button>
      </template>
    </el-dialog>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import { productApi, categoryApi, brandApi, type Product, type Category, type Brand } from '@/api/product'

// Props
interface Props {
  modelValue: boolean
  product?: Product | null
}

const props = withDefaults(defineProps<Props>(), {
  product: null
})

// Emits
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  success: []
}>()

// Refs
const formRef = ref()
const uploadRef = ref()

// 响应式数据
const dialogVisible = ref(false)
const activeTab = ref('basic')
const loading = ref(false)
const categories = ref<Category[]>([])
const brands = ref<Brand[]>([])
const showImageEditor = ref(false)
const editingImageIndex = ref(-1)

// 表单数据
const form = reactive({
  id: null as number | null,
  name: '',
  sku: '',
  description: '',
  shortDescription: '',
  categoryId: null as number | null,
  brandId: null as number | null,
  retailPrice: 0,
  wholesalePrice: 0,
  costPrice: 0,
  currency: 'CNY',
  stockQuantity: 0,
  lowStockThreshold: 10,
  weight: 0,
  dimensions: '',
  status: 'DRAFT',
  visibility: 'PUBLIC',
  isFeatured: false,
  tags: [] as string[],
  seoTitle: '',
  seoDescription: '',
  seoKeywords: '',
  images: [] as any[]
})

// 编辑中的图片
const editingImage = ref<any>(null)

// 可用标签
const availableTags = ref([
  '新品', '热销', '促销', '限量', '预售', '包邮',
  '潮流', '经典', '时尚', '舒适', '耐用', '环保'
])

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入产品名称', trigger: 'blur' },
    { min: 2, max: 200, message: '产品名称长度在2到200个字符', trigger: 'blur' }
  ],
  sku: [
    { required: true, message: '请输入产品SKU', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9-_]+$/, message: 'SKU只能包含字母、数字、短横线和下划线', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择产品分类', trigger: 'change' }
  ],
  retailPrice: [
    { required: true, message: '请输入零售价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '价格不能小于0', trigger: 'blur' }
  ],
  wholesalePrice: [
    { required: true, message: '请输入批发价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '价格不能小于0', trigger: 'blur' }
  ],
  stockQuantity: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { type: 'number', min: 0, message: '库存数量不能小于0', trigger: 'blur' }
  ]
}

// 计算属性
const isEdit = computed(() => !!props.product)

const categoryTree = computed(() => {
  // 将扁平的分类数组转换为树形结构
  const buildTree = (categories: Category[], parentId: number | null = null): Category[] => {
    return categories
      .filter(cat => cat.parentId === parentId)
      .map(cat => ({
        ...cat,
        children: buildTree(categories, cat.id)
      }))
  }
  return buildTree(categories.value)
})

// 监听对话框显示状态
watch(() => props.modelValue, (value) => {
  dialogVisible.value = value
  if (value) {
    loadData()
    if (props.product) {
      // 编辑模式，填充表单数据
      Object.assign(form, {
        ...props.product,
        categoryId: props.product.category?.id || null,
        brandId: props.product.brand?.id || null,
        images: props.product.images || []
      })
    } else {
      // 新建模式，重置表单
      resetForm()
    }
  }
})

watch(dialogVisible, (value) => {
  emit('update:modelValue', value)
})

// 方法
const loadData = async () => {
  try {
    const [categoriesRes, brandsRes] = await Promise.all([
      categoryApi.getCategories({ size: 1000 }),
      brandApi.getBrands({ size: 1000 })
    ])
    categories.value = categoriesRes.data.data.content
    brands.value = brandsRes.data.data.content
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    sku: '',
    description: '',
    shortDescription: '',
    categoryId: null,
    brandId: null,
    retailPrice: 0,
    wholesalePrice: 0,
    costPrice: 0,
    currency: 'CNY',
    stockQuantity: 0,
    lowStockThreshold: 10,
    weight: 0,
    dimensions: '',
    status: 'DRAFT',
    visibility: 'PUBLIC',
    isFeatured: false,
    tags: [],
    seoTitle: '',
    seoDescription: '',
    seoKeywords: '',
    images: []
  })
  activeTab.value = 'basic'
}

const generateSku = () => {
  const timestamp = Date.now().toString().slice(-6)
  const random = Math.random().toString(36).substr(2, 4).toUpperCase()
  form.sku = `PRD-${timestamp}-${random}`
}

const checkSku = async () => {
  if (!form.sku) return
  
  try {
    // 这里应该调用API检查SKU是否已存在
    // const { data } = await productApi.checkSku(form.sku)
    // if (data.exists) {
    //   ElMessage.warning('SKU已存在，请更换')
    // }
  } catch (error) {
    console.error('检查SKU失败:', error)
  }
}

const handleImageChange = (file: any) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    const image = {
      id: Date.now(),
      url: e.target?.result as string,
      altText: form.name,
      sortOrder: form.images.length,
      isPrimary: form.images.length === 0,
      file: file.raw
    }
    form.images.push(image)
  }
  reader.readAsDataURL(file.raw)
}

const beforeImageUpload = (file: File) => {
  const isValidType = ['image/jpeg', 'image/png'].includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isValidType) {
    ElMessage.error('只能上传 JPG/PNG 格式的图片!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

const editImage = (index: number) => {
  editingImageIndex.value = index
  editingImage.value = { ...form.images[index] }
  showImageEditor.value = true
}

const removeImage = async (index: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这张图片吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    form.images.splice(index, 1)
    // 重新设置主图
    if (form.images.length > 0 && !form.images.some(img => img.isPrimary)) {
      form.images[0].isPrimary = true
    }
    updateImageOrder()
  } catch (error) {
    // 用户取消删除
  }
}

const updateImageOrder = () => {
  form.images.forEach((image, index) => {
    image.sortOrder = index
  })
}

const handlePrimaryChange = (value: boolean) => {
  if (value) {
    // 取消其他图片的主图状态
    form.images.forEach(img => {
      img.isPrimary = false
    })
    editingImage.value.isPrimary = true
  }
}

const saveImageEdit = () => {
  if (editingImageIndex.value >= 0) {
    form.images[editingImageIndex.value] = { ...editingImage.value }
  }
  showImageEditor.value = false
  editingImageIndex.value = -1
  editingImage.value = null
}

const saveDraft = async () => {
  form.status = 'DRAFT'
  await saveProduct(false)
}

const saveProduct = async (validate = true) => {
  if (validate && formRef.value) {
    try {
      await formRef.value.validate()
    } catch (error) {
      ElMessage.error('请检查表单填写是否正确')
      return
    }
  }

  loading.value = true
  try {
    const productData = { ...form }
    
    if (isEdit.value) {
      await productApi.updateProduct(productData.id!, productData)
      ElMessage.success('产品更新成功')
    } else {
      await productApi.createProduct(productData)
      ElMessage.success('产品创建成功')
    }
    
    emit('success')
  } catch (error) {
    ElMessage.error(isEdit.value ? '产品更新失败' : '产品创建失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  dialogVisible.value = false
}
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}

.image-upload-section {
  .upload-tip {
    margin-bottom: 20px;
  }

  .upload-tip ul {
    margin: 0;
    padding-left: 20px;
  }

  .upload-tip li {
    margin-bottom: 4px;
  }
}

.image-list {
  .image-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 16px;
    margin-bottom: 20px;
  }
}

.image-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid #e4e7ed;
  cursor: move;
}

.product-image {
  width: 100%;
  height: 100%;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.image-item:hover .image-overlay {
  opacity: 1;
}

.image-actions {
  display: flex;
  gap: 8px;
}

.image-order {
  position: absolute;
  top: 8px;
  left: 8px;
  background: #409eff;
  color: white;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}

.primary-badge {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: #f56c6c;
  color: white;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 10px;
}

.image-uploader {
  aspect-ratio: 1;
}

.upload-area {
  width: 100%;
  height: 100%;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-area:hover {
  border-color: #409eff;
}

.upload-icon {
  font-size: 32px;
  color: #8c939d;
  margin-bottom: 8px;
}

.upload-text {
  color: #8c939d;
  font-size: 14px;
}

.preview-image {
  max-width: 200px;
  max-height: 200px;
}
</style>