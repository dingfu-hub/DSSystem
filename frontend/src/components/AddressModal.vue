<template>
  <div v-if="visible" class="fixed inset-0 z-50 overflow-y-auto" aria-labelledby="modal-title" role="dialog" aria-modal="true">
    <!-- 背景遮罩 -->
    <div class="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
      <div class="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" @click="handleClose"></div>

      <!-- 居中显示模态框 -->
      <span class="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
      
      <div class="relative inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-2xl sm:w-full sm:p-6">
        <!-- 标题和操作 -->
        <div class="flex items-center justify-between mb-6">
          <h3 class="text-lg leading-6 font-medium text-gray-900" id="modal-title">
            选择收货地址
          </h3>
          <button
            @click="showAddForm = !showAddForm"
            class="inline-flex items-center px-3 py-1.5 border border-transparent text-sm font-medium rounded-md text-indigo-600 bg-indigo-100 hover:bg-indigo-200"
          >
            <svg class="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
            </svg>
            {{ showAddForm ? '取消' : '新增地址' }}
          </button>
        </div>

        <!-- 地址列表 -->
        <div v-if="!showAddForm" class="space-y-3 max-h-96 overflow-y-auto">
          <div
            v-for="address in addresses"
            :key="address.id"
            @click="handleSelectAddress(address)"
            class="relative p-4 border border-gray-200 rounded-lg cursor-pointer hover:bg-gray-50 transition-colors"
            :class="{
              'border-indigo-500 bg-indigo-50': selectedAddressId === address.id,
              'ring-2 ring-indigo-500': selectedAddressId === address.id
            }"
          >
            <!-- 默认地址标签 -->
            <div v-if="address.isDefault" class="absolute top-2 right-2">
              <span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-green-100 text-green-800">
                默认
              </span>
            </div>

            <!-- 地址信息 -->
            <div class="pr-16">
              <div class="flex items-center space-x-3 mb-2">
                <h4 class="font-medium text-gray-900">{{ address.name }}</h4>
                <span class="text-gray-600">{{ address.phone }}</span>
              </div>
              <p class="text-gray-600 text-sm">
                {{ address.province }} {{ address.city }} {{ address.district }}
              </p>
              <p class="text-gray-800 text-sm font-medium">
                {{ address.address }}
              </p>
              <p v-if="address.postalCode" class="text-gray-500 text-xs mt-1">
                邮编：{{ address.postalCode }}
              </p>
            </div>

            <!-- 选择指示器 -->
            <div class="absolute top-4 right-4">
              <div class="w-4 h-4 rounded-full border-2 transition-colors"
                   :class="selectedAddressId === address.id 
                     ? 'bg-indigo-600 border-indigo-600' 
                     : 'border-gray-300'"
              >
                <svg v-if="selectedAddressId === address.id" class="w-full h-full text-white" fill="currentColor" viewBox="0 0 12 12">
                  <path d="M3.707 5.293a1 1 0 00-1.414 1.414l1.414-1.414zM5 8l-.707.707a1 1 0 001.414 0L5 8zm4.707-3.293a1 1 0 00-1.414-1.414l1.414 1.414zm-7.414 2l2 2 1.414-1.414-2-2-1.414 1.414zm3.414 2l4-4-1.414-1.414-4 4 1.414 1.414z" />
                </svg>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="mt-3 flex space-x-2">
              <button
                @click.stop="editAddress(address)"
                class="text-xs text-indigo-600 hover:text-indigo-500"
              >
                编辑
              </button>
              <button
                v-if="!address.isDefault"
                @click.stop="setDefaultAddress(address.id)"
                class="text-xs text-gray-600 hover:text-gray-500"
              >
                设为默认
              </button>
              <button
                @click.stop="deleteAddress(address.id)"
                class="text-xs text-red-600 hover:text-red-500"
              >
                删除
              </button>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="addresses.length === 0" class="text-center py-12">
            <svg class="mx-auto h-12 w-12 text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
            <p class="text-gray-500 mb-4">暂无收货地址</p>
            <button
              @click="showAddForm = true"
              class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700"
            >
              添加收货地址
            </button>
          </div>
        </div>

        <!-- 新增/编辑地址表单 -->
        <div v-if="showAddForm" class="max-h-96 overflow-y-auto">
          <form @submit.prevent="handleSaveAddress" class="space-y-4">
            <!-- 收货人信息 -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">
                  收货人姓名 <span class="text-red-500">*</span>
                </label>
                <input
                  v-model="addressForm.name"
                  type="text"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                  placeholder="请输入收货人姓名"
                  required
                />
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">
                  手机号码 <span class="text-red-500">*</span>
                </label>
                <input
                  v-model="addressForm.phone"
                  type="tel"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                  placeholder="请输入手机号码"
                  required
                />
              </div>
            </div>

            <!-- 地区选择 -->
            <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">
                  省份 <span class="text-red-500">*</span>
                </label>
                <select
                  v-model="addressForm.province"
                  @change="onProvinceChange"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                  required
                >
                  <option value="">请选择省份</option>
                  <option v-for="province in provinces" :key="province" :value="province">
                    {{ province }}
                  </option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">
                  城市 <span class="text-red-500">*</span>
                </label>
                <select
                  v-model="addressForm.city"
                  @change="onCityChange"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                  :disabled="!addressForm.province"
                  required
                >
                  <option value="">请选择城市</option>
                  <option v-for="city in cities" :key="city" :value="city">
                    {{ city }}
                  </option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">
                  区县 <span class="text-red-500">*</span>
                </label>
                <select
                  v-model="addressForm.district"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                  :disabled="!addressForm.city"
                  required
                >
                  <option value="">请选择区县</option>
                  <option v-for="district in districts" :key="district" :value="district">
                    {{ district }}
                  </option>
                </select>
              </div>
            </div>

            <!-- 详细地址 -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                详细地址 <span class="text-red-500">*</span>
              </label>
              <textarea
                v-model="addressForm.address"
                rows="2"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                placeholder="请输入详细地址，如街道、门牌号等"
                required
              ></textarea>
            </div>

            <!-- 邮编 -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                邮政编码
              </label>
              <input
                v-model="addressForm.postalCode"
                type="text"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                placeholder="请输入邮政编码"
              />
            </div>

            <!-- 设为默认 -->
            <div>
              <label class="flex items-center">
                <input
                  v-model="addressForm.isDefault"
                  type="checkbox"
                  class="mr-2 text-indigo-600 focus:ring-indigo-500"
                />
                <span class="text-sm text-gray-700">设为默认地址</span>
              </label>
            </div>

            <!-- 表单操作按钮 -->
            <div class="flex justify-end space-x-3 pt-4 border-t">
              <button
                type="button"
                @click="cancelEdit"
                class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-50"
              >
                取消
              </button>
              <button
                type="submit"
                :disabled="!canSaveAddress || saving"
                class="px-4 py-2 bg-indigo-600 text-white text-sm font-medium rounded-md hover:bg-indigo-700 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {{ saving ? '保存中...' : (isEditing ? '更新地址' : '保存地址') }}
              </button>
            </div>
          </form>
        </div>

        <!-- 底部操作按钮 -->
        <div v-if="!showAddForm" class="mt-6 flex justify-end space-x-3">
          <button
            @click="handleClose"
            class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-50"
          >
            取消
          </button>
          <button
            @click="handleConfirm"
            :disabled="!selectedAddress"
            class="px-4 py-2 bg-indigo-600 text-white text-sm font-medium rounded-md hover:bg-indigo-700 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            确认选择
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, reactive, onMounted } from 'vue'

// 地址信息类型
interface Address {
  id: number
  name: string
  phone: string
  province: string
  city: string
  district: string
  address: string
  postalCode?: string
  isDefault: boolean
}

// Props
interface Props {
  selectedId?: number
}

const props = withDefaults(defineProps<Props>(), {
  selectedId: 0
})

// Emits
interface Emits {
  (e: 'close'): void
  (e: 'select', address: Address): void
}

const emit = defineEmits<Emits>()

// 响应式数据
const visible = ref(true)
const loading = ref(false)
const saving = ref(false)
const showAddForm = ref(false)
const selectedAddressId = ref<number>(props.selectedId)
const isEditing = ref(false)

// 地址列表和表单
const addresses = ref<Address[]>([])
const addressForm = reactive<Omit<Address, 'id'>>({
  name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  address: '',
  postalCode: '',
  isDefault: false
})

// 地区数据（简化版，实际应该从API获取）
const provinces = ref<string[]>([
  '北京市', '上海市', '天津市', '重庆市', '河北省', '山西省', '内蒙古自治区',
  '辽宁省', '吉林省', '黑龙江省', '江苏省', '浙江省', '安徽省', '福建省',
  '江西省', '山东省', '河南省', '湖北省', '湖南省', '广东省', '广西壮族自治区',
  '海南省', '四川省', '贵州省', '云南省', '西藏自治区', '陕西省', '甘肃省',
  '青海省', '宁夏回族自治区', '新疆维吾尔自治区', '香港特别行政区', '澳门特别行政区', '台湾省'
])

const cities = ref<string[]>([])
const districts = ref<string[]>([])

// 计算属性
const selectedAddress = computed(() => {
  return addresses.value.find(addr => addr.id === selectedAddressId.value)
})

const canSaveAddress = computed(() => {
  return addressForm.name.trim() &&
         addressForm.phone.trim() &&
         addressForm.province &&
         addressForm.city &&
         addressForm.district &&
         addressForm.address.trim()
})

// 方法
const handleClose = () => {
  visible.value = false
  emit('close')
}

const handleSelectAddress = (address: Address) => {
  selectedAddressId.value = address.id
}

const handleConfirm = () => {
  if (selectedAddress.value) {
    emit('select', selectedAddress.value)
  }
}

const editAddress = (address: Address) => {
  isEditing.value = true
  showAddForm.value = true
  Object.assign(addressForm, { ...address })
}

const cancelEdit = () => {
  showAddForm.value = false
  isEditing.value = false
  resetForm()
}

const resetForm = () => {
  Object.assign(addressForm, {
    name: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    address: '',
    postalCode: '',
    isDefault: false
  })
  cities.value = []
  districts.value = []
}

const handleSaveAddress = async () => {
  if (!canSaveAddress.value || saving.value) return

  try {
    saving.value = true
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    if (isEditing.value) {
      // 更新地址
      const index = addresses.value.findIndex(addr => addr.id === selectedAddressId.value)
      if (index > -1) {
        addresses.value[index] = { ...addressForm, id: selectedAddressId.value }
      }
    } else {
      // 新增地址
      const newAddress: Address = {
        ...addressForm,
        id: Date.now() // 临时ID，实际应该由后端返回
      }
      
      // 如果设为默认，清除其他默认地址
      if (newAddress.isDefault) {
        addresses.value.forEach(addr => addr.isDefault = false)
      }
      
      addresses.value.push(newAddress)
      selectedAddressId.value = newAddress.id
    }
    
    showAddForm.value = false
    isEditing.value = false
    resetForm()
    
  } catch (error) {
    console.error('保存地址失败:', error)
  } finally {
    saving.value = false
  }
}

const setDefaultAddress = async (addressId: number) => {
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    
    addresses.value.forEach(addr => {
      addr.isDefault = addr.id === addressId
    })
  } catch (error) {
    console.error('设置默认地址失败:', error)
  }
}

const deleteAddress = async (addressId: number) => {
  if (!confirm('确定要删除这个地址吗？')) return
  
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const index = addresses.value.findIndex(addr => addr.id === addressId)
    if (index > -1) {
      addresses.value.splice(index, 1)
      
      // 如果删除的是当前选中的地址，清除选择
      if (selectedAddressId.value === addressId) {
        selectedAddressId.value = 0
      }
    }
  } catch (error) {
    console.error('删除地址失败:', error)
  }
}

const onProvinceChange = () => {
  addressForm.city = ''
  addressForm.district = ''
  
  // 模拟根据省份获取城市列表
  const citiesMap: Record<string, string[]> = {
    '北京市': ['东城区', '西城区', '朝阳区', '丰台区', '石景山区', '海淀区', '门头沟区', '房山区'],
    '上海市': ['黄浦区', '徐汇区', '长宁区', '静安区', '普陀区', '虹口区', '杨浦区', '浦东新区'],
    '广东省': ['广州市', '深圳市', '珠海市', '汕头市', '佛山市', '韶关市', '湛江市', '肇庆市'],
    // 添加更多省市映射...
  }
  
  cities.value = citiesMap[addressForm.province] || []
  districts.value = []
}

const onCityChange = () => {
  addressForm.district = ''
  
  // 模拟根据城市获取区县列表
  const districtsMap: Record<string, string[]> = {
    '广州市': ['荔湾区', '越秀区', '海珠区', '天河区', '白云区', '黄埔区', '番禺区', '花都区'],
    '深圳市': ['罗湖区', '福田区', '南山区', '宝安区', '龙岗区', '盐田区', '龙华区', '坪山区'],
    // 添加更多城市区县映射...
  }
  
  districts.value = districtsMap[addressForm.city] || ['市辖区']
}

// 加载地址列表
const loadAddresses = async () => {
  try {
    loading.value = true
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 模拟地址数据
    addresses.value = [
      {
        id: 1,
        name: '张三',
        phone: '13800138000',
        province: '广东省',
        city: '广州市',
        district: '天河区',
        address: '天河路123号',
        postalCode: '510000',
        isDefault: true
      },
      {
        id: 2,
        name: '李四',
        phone: '13800138001',
        province: '广东省',
        city: '深圳市',
        district: '南山区',
        address: '科技园南区456号',
        postalCode: '518000',
        isDefault: false
      }
    ]
    
    // 如果没有选中地址，自动选择默认地址
    if (!selectedAddressId.value) {
      const defaultAddress = addresses.value.find(addr => addr.isDefault)
      if (defaultAddress) {
        selectedAddressId.value = defaultAddress.id
      }
    }
    
  } catch (error) {
    console.error('加载地址失败:', error)
  } finally {
    loading.value = false
  }
}

// 组件挂载时加载地址
onMounted(() => {
  loadAddresses()
})

// 键盘事件监听
const handleKeydown = (event: KeyboardEvent) => {
  if (event.key === 'Escape') {
    if (showAddForm.value) {
      cancelEdit()
    } else {
      handleClose()
    }
  }
}

// 组件挂载时添加键盘监听
import { onUnmounted } from 'vue'

onMounted(() => {
  document.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
})
</script>

<style scoped>
/* 滚动条样式 */
.overflow-y-auto::-webkit-scrollbar {
  width: 6px;
}

.overflow-y-auto::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.overflow-y-auto::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.overflow-y-auto::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 进入和离开动画 */
.modal-enter-active, .modal-leave-active {
  transition: opacity 0.3s ease;
}

.modal-enter-from, .modal-leave-to {
  opacity: 0;
}

.modal-enter-active .modal-content,
.modal-leave-active .modal-content {
  transition: transform 0.3s ease;
}

.modal-enter-from .modal-content,
.modal-leave-to .modal-content {
  transform: translateY(-50px) scale(0.95);
}
</style>