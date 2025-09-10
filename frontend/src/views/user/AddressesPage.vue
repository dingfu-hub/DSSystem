<template>
  <div class="addresses-page min-h-screen bg-gray-50">
    <!-- 页面标题 -->
    <div class="bg-white shadow-sm border-b">
      <div class="container mx-auto px-4 py-6">
        <div class="flex items-center justify-between">
          <div>
            <h1 class="text-2xl font-bold text-gray-900">收货地址</h1>
            <p class="mt-1 text-sm text-gray-600">管理您的收货地址</p>
          </div>
          <button
            @click="showAddModal = true"
            class="inline-flex items-center px-4 py-2 bg-orange-600 text-white text-sm font-medium rounded-md hover:bg-orange-700"
          >
            <i class="fas fa-plus mr-2"></i>
            新增地址
          </button>
        </div>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="container mx-auto px-4 py-8">
      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-16">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-orange-600"></div>
      </div>

      <!-- 空状态 -->
      <div v-else-if="addresses.length === 0" class="text-center py-16">
        <svg class="mx-auto h-24 w-24 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
        </svg>
        <h3 class="text-lg font-medium text-gray-900 mb-2">暂无收货地址</h3>
        <p class="text-gray-500 mb-6">添加您的收货地址，方便下单购买</p>
        <button
          @click="showAddModal = true"
          class="inline-flex items-center px-6 py-3 border border-transparent text-base font-medium rounded-md text-white bg-orange-600 hover:bg-orange-700"
        >
          <i class="fas fa-plus mr-2"></i>
          添加收货地址
        </button>
      </div>

      <!-- 地址列表 -->
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div
          v-for="address in addresses"
          :key="address.id"
          :class="[
            'bg-white rounded-lg shadow-sm border-2 p-6 transition-all duration-200 hover:shadow-md',
            address.isDefault ? 'border-orange-500' : 'border-gray-200 hover:border-gray-300'
          ]"
        >
          <!-- 默认标签 -->
          <div v-if="address.isDefault" class="flex items-center mb-3">
            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-orange-100 text-orange-800">
              <i class="fas fa-star mr-1"></i>
              默认地址
            </span>
          </div>

          <!-- 收货人信息 -->
          <div class="mb-4">
            <div class="flex items-center justify-between mb-2">
              <h3 class="text-lg font-medium text-gray-900">{{ address.receiverName }}</h3>
              <span class="text-sm text-gray-600">{{ address.receiverPhone }}</span>
            </div>
            
            <!-- 地址详情 -->
            <div class="text-sm text-gray-600 space-y-1">
              <div class="flex items-start">
                <i class="fas fa-map-marker-alt mt-0.5 mr-2 text-gray-400"></i>
                <span class="flex-1">
                  {{ formatFullAddress(address) }}
                </span>
              </div>
              
              <!-- 地址标签 -->
              <div v-if="address.label" class="flex items-center mt-2">
                <span :class="[
                  'inline-flex items-center px-2 py-1 rounded text-xs font-medium',
                  getLabelClass(address.label)
                ]">
                  <i :class="getLabelIcon(address.label)" class="mr-1"></i>
                  {{ address.label }}
                </span>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="flex items-center justify-between pt-4 border-t border-gray-100">
            <div class="flex space-x-3">
              <button
                @click="editAddress(address)"
                class="text-sm text-orange-600 hover:text-orange-700 font-medium"
              >
                <i class="fas fa-edit mr-1"></i>
                编辑
              </button>
              
              <button
                v-if="!address.isDefault"
                @click="setDefaultAddress(address.id)"
                class="text-sm text-blue-600 hover:text-blue-700 font-medium"
              >
                <i class="fas fa-star mr-1"></i>
                设为默认
              </button>
            </div>
            
            <button
              @click="confirmDelete(address)"
              :disabled="address.isDefault"
              class="text-sm text-red-600 hover:text-red-700 font-medium disabled:text-gray-400 disabled:cursor-not-allowed"
              :title="address.isDefault ? '默认地址不能删除' : '删除地址'"
            >
              <i class="fas fa-trash mr-1"></i>
              删除
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加/编辑地址模态框 -->
    <div
      v-if="showAddModal || showEditModal"
      class="fixed inset-0 z-50 overflow-y-auto"
      aria-labelledby="modal-title"
      role="dialog"
      aria-modal="true"
    >
      <div class="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
        <div class="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" @click="closeModal"></div>

        <span class="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
        
        <div class="relative inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
          <div class="absolute top-0 right-0 pt-4 pr-4">
            <button
              type="button"
              @click="closeModal"
              class="bg-white rounded-md text-gray-400 hover:text-gray-500 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-orange-500"
            >
              <span class="sr-only">关闭</span>
              <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <div class="sm:flex sm:items-start">
            <div class="mt-3 text-center sm:mt-0 sm:text-left w-full">
              <h3 class="text-lg leading-6 font-medium text-gray-900 mb-6" id="modal-title">
                {{ showAddModal ? '新增收货地址' : '编辑收货地址' }}
              </h3>

              <form @submit.prevent="saveAddress" class="space-y-4">
                <!-- 收货人姓名 -->
                <div>
                  <label for="receiverName" class="block text-sm font-medium text-gray-700 mb-1">
                    收货人姓名 <span class="text-red-500">*</span>
                  </label>
                  <input
                    id="receiverName"
                    v-model="addressForm.receiverName"
                    type="text"
                    required
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-orange-500 focus:border-orange-500"
                    placeholder="请输入收货人姓名"
                  />
                </div>

                <!-- 手机号 -->
                <div>
                  <label for="receiverPhone" class="block text-sm font-medium text-gray-700 mb-1">
                    手机号码 <span class="text-red-500">*</span>
                  </label>
                  <input
                    id="receiverPhone"
                    v-model="addressForm.receiverPhone"
                    type="tel"
                    required
                    pattern="^1[3-9]\d{9}$"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-orange-500 focus:border-orange-500"
                    placeholder="请输入11位手机号码"
                  />
                </div>

                <!-- 省市区选择 -->
                <div class="grid grid-cols-3 gap-3">
                  <div>
                    <label for="province" class="block text-sm font-medium text-gray-700 mb-1">
                      省份 <span class="text-red-500">*</span>
                    </label>
                    <select
                      id="province"
                      v-model="addressForm.province"
                      @change="onProvinceChange"
                      required
                      class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-orange-500 focus:border-orange-500"
                    >
                      <option value="">请选择</option>
                      <option v-for="province in provinces" :key="province.code" :value="province">
                        {{ province.name }}
                      </option>
                    </select>
                  </div>

                  <div>
                    <label for="city" class="block text-sm font-medium text-gray-700 mb-1">
                      城市 <span class="text-red-500">*</span>
                    </label>
                    <select
                      id="city"
                      v-model="addressForm.city"
                      @change="onCityChange"
                      required
                      :disabled="!cities.length"
                      class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-orange-500 focus:border-orange-500 disabled:bg-gray-50"
                    >
                      <option value="">请选择</option>
                      <option v-for="city in cities" :key="city.code" :value="city">
                        {{ city.name }}
                      </option>
                    </select>
                  </div>

                  <div>
                    <label for="district" class="block text-sm font-medium text-gray-700 mb-1">
                      区县 <span class="text-red-500">*</span>
                    </label>
                    <select
                      id="district"
                      v-model="addressForm.district"
                      required
                      :disabled="!districts.length"
                      class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-orange-500 focus:border-orange-500 disabled:bg-gray-50"
                    >
                      <option value="">请选择</option>
                      <option v-for="district in districts" :key="district.code" :value="district">
                        {{ district.name }}
                      </option>
                    </select>
                  </div>
                </div>

                <!-- 详细地址 -->
                <div>
                  <label for="detailAddress" class="block text-sm font-medium text-gray-700 mb-1">
                    详细地址 <span class="text-red-500">*</span>
                  </label>
                  <textarea
                    id="detailAddress"
                    v-model="addressForm.detailAddress"
                    rows="3"
                    required
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-orange-500 focus:border-orange-500"
                    placeholder="请输入详细地址，如街道、门牌号等"
                  ></textarea>
                </div>

                <!-- 邮政编码 -->
                <div>
                  <label for="postalCode" class="block text-sm font-medium text-gray-700 mb-1">
                    邮政编码
                  </label>
                  <input
                    id="postalCode"
                    v-model="addressForm.postalCode"
                    type="text"
                    pattern="^\d{6}$"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-orange-500 focus:border-orange-500"
                    placeholder="请输入6位邮政编码"
                  />
                </div>

                <!-- 地址标签 -->
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">地址标签</label>
                  <div class="flex space-x-3">
                    <button
                      v-for="label in addressLabels"
                      :key="label.value"
                      type="button"
                      @click="addressForm.label = label.value"
                      :class="[
                        'px-3 py-1 text-sm font-medium rounded-md transition-colors',
                        addressForm.label === label.value
                          ? 'bg-orange-600 text-white'
                          : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                      ]"
                    >
                      <i :class="label.icon" class="mr-1"></i>
                      {{ label.label }}
                    </button>
                  </div>
                </div>

                <!-- 设为默认地址 -->
                <div class="flex items-center">
                  <input
                    id="isDefault"
                    v-model="addressForm.isDefault"
                    type="checkbox"
                    class="mr-2 text-orange-600 focus:ring-orange-500"
                  />
                  <label for="isDefault" class="text-sm text-gray-700">
                    设为默认地址
                  </label>
                </div>
              </form>
            </div>
          </div>

          <div class="mt-6 sm:flex sm:flex-row-reverse">
            <button
              @click="saveAddress"
              type="button"
              class="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-orange-600 text-base font-medium text-white hover:bg-orange-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-orange-500 sm:ml-3 sm:w-auto sm:text-sm"
            >
              保存
            </button>
            <button
              @click="closeModal"
              type="button"
              class="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:mt-0 sm:w-auto sm:text-sm"
            >
              取消
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 删除确认模态框 -->
    <div
      v-if="showDeleteModal"
      class="fixed inset-0 z-50 overflow-y-auto"
      aria-labelledby="modal-title"
      role="dialog"
      aria-modal="true"
    >
      <div class="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
        <div class="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" @click="showDeleteModal = false"></div>

        <span class="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
        
        <div class="relative inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
          <div class="sm:flex sm:items-start">
            <div class="mx-auto flex-shrink-0 flex items-center justify-center h-12 w-12 rounded-full bg-red-100 sm:mx-0 sm:h-10 sm:w-10">
              <svg class="h-6 w-6 text-red-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L4.732 15.5c-.77.833.192 2.5 1.732 2.5z" />
              </svg>
            </div>
            <div class="mt-3 text-center sm:mt-0 sm:ml-4 sm:text-left">
              <h3 class="text-lg leading-6 font-medium text-gray-900" id="modal-title">
                删除收货地址
              </h3>
              <div class="mt-2">
                <p class="text-sm text-gray-500">
                  确定要删除地址"{{ addressToDelete?.receiverName }} {{ formatFullAddress(addressToDelete) }}"吗？此操作不可撤销。
                </p>
              </div>
            </div>
          </div>
          <div class="mt-5 sm:mt-4 sm:flex sm:flex-row-reverse">
            <button
              @click="deleteAddress"
              type="button"
              class="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-red-600 text-base font-medium text-white hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 sm:ml-3 sm:w-auto sm:text-sm"
            >
              删除
            </button>
            <button
              @click="showDeleteModal = false"
              type="button"
              class="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:mt-0 sm:w-auto sm:text-sm"
            >
              取消
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { addressApi, regionApi } from '@/api'
import { useNotification } from '@/composables/useNotification'

// 组合式API
const { success, error } = useNotification()

// 设置页面标题
document.title = '收货地址 - 全球时尚'

// 响应式数据
const loading = ref(false)
const addresses = ref([])
const showAddModal = ref(false)
const showEditModal = ref(false)
const showDeleteModal = ref(false)
const addressToDelete = ref(null)

// 地区数据
const provinces = ref([])
const cities = ref([])
const districts = ref([])

// 地址表单
const addressForm = reactive({
  id: null,
  receiverName: '',
  receiverPhone: '',
  province: null,
  city: null,
  district: null,
  detailAddress: '',
  postalCode: '',
  label: '',
  isDefault: false
})

// 地址标签选项
const addressLabels = [
  { value: 'HOME', label: '家', icon: 'fas fa-home' },
  { value: 'COMPANY', label: '公司', icon: 'fas fa-building' },
  { value: 'SCHOOL', label: '学校', icon: 'fas fa-graduation-cap' },
  { value: 'OTHER', label: '其他', icon: 'fas fa-map-marker-alt' }
]

// 加载地址列表
const loadAddresses = async () => {
  try {
    loading.value = true
    const response = await addressApi.getUserAddresses()
    addresses.value = response.data.data
  } catch (err) {
    console.error('加载地址列表失败:', err)
    error('加载失败', '无法获取地址列表')
  } finally {
    loading.value = false
  }
}

// 加载省份列表
const loadProvinces = async () => {
  try {
    const response = await regionApi.getProvinces()
    provinces.value = response.data.data
  } catch (err) {
    console.error('加载省份列表失败:', err)
  }
}

// 省份变化处理
const onProvinceChange = async () => {
  if (!addressForm.province) {
    cities.value = []
    districts.value = []
    return
  }
  
  try {
    const response = await regionApi.getCities(addressForm.province.code)
    cities.value = response.data.data
    districts.value = []
    addressForm.city = null
    addressForm.district = null
  } catch (err) {
    console.error('加载城市列表失败:', err)
  }
}

// 城市变化处理
const onCityChange = async () => {
  if (!addressForm.city) {
    districts.value = []
    return
  }
  
  try {
    const response = await regionApi.getDistricts(addressForm.city.code)
    districts.value = response.data.data
    addressForm.district = null
  } catch (err) {
    console.error('加载区县列表失败:', err)
  }
}

// 编辑地址
const editAddress = (address) => {
  addressForm.id = address.id
  addressForm.receiverName = address.receiverName
  addressForm.receiverPhone = address.receiverPhone
  addressForm.province = { code: address.provinceCode, name: address.provinceName }
  addressForm.city = { code: address.cityCode, name: address.cityName }
  addressForm.district = { code: address.districtCode, name: address.districtName }
  addressForm.detailAddress = address.detailAddress
  addressForm.postalCode = address.postalCode || ''
  addressForm.label = address.label || ''
  addressForm.isDefault = address.isDefault
  
  // 联动加载城市和区县
  onProvinceChange().then(() => {
    if (addressForm.city) {
      onCityChange()
    }
  })
  
  showEditModal.value = true
}

// 保存地址
const saveAddress = async () => {
  // 验证必填字段
  if (!addressForm.receiverName || !addressForm.receiverPhone || 
      !addressForm.province || !addressForm.city || !addressForm.district || 
      !addressForm.detailAddress) {
    error('保存失败', '请填写完整的地址信息')
    return
  }
  
  // 验证手机号格式
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(addressForm.receiverPhone)) {
    error('保存失败', '请输入正确的手机号码')
    return
  }
  
  try {
    const addressData = {
      receiverName: addressForm.receiverName,
      receiverPhone: addressForm.receiverPhone,
      provinceCode: addressForm.province.code,
      provinceName: addressForm.province.name,
      cityCode: addressForm.city.code,
      cityName: addressForm.city.name,
      districtCode: addressForm.district.code,
      districtName: addressForm.district.name,
      detailAddress: addressForm.detailAddress,
      postalCode: addressForm.postalCode || null,
      label: addressForm.label || null,
      isDefault: addressForm.isDefault
    }
    
    if (addressForm.id) {
      // 编辑
      await addressApi.updateAddress(addressForm.id, addressData)
      success('保存成功', '地址已更新')
    } else {
      // 新增
      await addressApi.createAddress(addressData)
      success('保存成功', '地址已添加')
    }
    
    closeModal()
    await loadAddresses()
  } catch (err) {
    console.error('保存地址失败:', err)
    error('保存失败', '请稍后重试')
  }
}

// 设为默认地址
const setDefaultAddress = async (addressId: number) => {
  try {
    await addressApi.setDefaultAddress(addressId)
    success('设置成功', '默认地址已更新')
    await loadAddresses()
  } catch (err) {
    console.error('设置默认地址失败:', err)
    error('设置失败', '请稍后重试')
  }
}

// 确认删除
const confirmDelete = (address) => {
  addressToDelete.value = address
  showDeleteModal.value = true
}

// 删除地址
const deleteAddress = async () => {
  if (!addressToDelete.value) return
  
  try {
    await addressApi.deleteAddress(addressToDelete.value.id)
    success('删除成功', '地址已删除')
    showDeleteModal.value = false
    addressToDelete.value = null
    await loadAddresses()
  } catch (err) {
    console.error('删除地址失败:', err)
    error('删除失败', '请稍后重试')
  }
}

// 关闭模态框
const closeModal = () => {
  showAddModal.value = false
  showEditModal.value = false
  
  // 重置表单
  Object.assign(addressForm, {
    id: null,
    receiverName: '',
    receiverPhone: '',
    province: null,
    city: null,
    district: null,
    detailAddress: '',
    postalCode: '',
    label: '',
    isDefault: false
  })
  
  cities.value = []
  districts.value = []
}

// 格式化完整地址
const formatFullAddress = (address) => {
  if (!address) return ''
  return `${address.provinceName || ''}${address.cityName || ''}${address.districtName || ''}${address.detailAddress || ''}`
}

// 获取标签样式
const getLabelClass = (label: string) => {
  const classMap = {
    'HOME': 'bg-blue-100 text-blue-800',
    'COMPANY': 'bg-green-100 text-green-800',
    'SCHOOL': 'bg-purple-100 text-purple-800',
    'OTHER': 'bg-gray-100 text-gray-800'
  }
  return classMap[label] || 'bg-gray-100 text-gray-800'
}

// 获取标签图标
const getLabelIcon = (label: string) => {
  const iconMap = {
    'HOME': 'fas fa-home',
    'COMPANY': 'fas fa-building',
    'SCHOOL': 'fas fa-graduation-cap',
    'OTHER': 'fas fa-map-marker-alt'
  }
  return iconMap[label] || 'fas fa-map-marker-alt'
}

// 生命周期
onMounted(async () => {
  await Promise.all([
    loadAddresses(),
    loadProvinces()
  ])
})
</script>

<style scoped>
/* 自定义样式 */
</style>