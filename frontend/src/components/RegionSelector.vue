<template>
  <div class="region-selector">
    <!-- 简单模式 - 下拉选择 -->
    <div v-if="mode === 'simple'" class="simple-selector">
      <select
        v-model="selectedRegion"
        @change="handleRegionChange"
        :class="[
          'region-select',
          'w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm',
          'focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500',
          { 'text-sm': size === 'small', 'text-lg': size === 'large' }
        ]"
      >
        <option v-for="region in regions" :key="region.code" :value="region.code">
          {{ region.flag }} {{ region.name }}
        </option>
      </select>
    </div>

    <!-- 下拉菜单模式 -->
    <div v-else-if="mode === 'dropdown'" class="dropdown-selector relative" ref="dropdownRef">
      <button
        @click="toggleDropdown"
        :class="[
          'dropdown-trigger w-full flex items-center justify-between',
          'px-4 py-2 bg-white border border-gray-300 rounded-md shadow-sm',
          'hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-blue-500',
          { 'text-sm': size === 'small', 'text-lg': size === 'large' }
        ]"
      >
        <div class="flex items-center space-x-3">
          <span class="text-xl">{{ currentRegionInfo.flag }}</span>
          <div class="text-left">
            <div class="font-medium">{{ currentRegionInfo.name }}</div>
            <div v-if="showNativeName" class="text-sm text-gray-500">
              {{ currentRegionInfo.nativeName }}
            </div>
          </div>
        </div>
        <svg 
          :class="['w-4 h-4 transition-transform', { 'rotate-180': isDropdownOpen }]" 
          fill="none" 
          stroke="currentColor" 
          viewBox="0 0 24 24"
        >
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
        </svg>
      </button>

      <!-- 下拉菜单内容 -->
      <div
        v-if="isDropdownOpen"
        class="dropdown-menu absolute z-50 w-full mt-1 bg-white border border-gray-200 rounded-md shadow-lg max-h-80 overflow-auto"
      >
        <!-- 搜索框 -->
        <div v-if="showSearch" class="p-3 border-b">
          <input
            v-model="searchQuery"
            type="text"
            placeholder="搜索国家/地区..."
            class="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:ring-1 focus:ring-blue-500"
          >
        </div>

        <!-- 按大洲分组显示 -->
        <div v-if="groupByContinent" class="region-groups">
          <div v-for="continent in continentsWithRegions" :key="continent.code" class="continent-group">
            <div class="continent-header px-4 py-2 bg-gray-50 text-sm font-medium text-gray-700 border-b">
              {{ continent.nativeName }}
            </div>
            <div class="region-list">
              <div
                v-for="region in continent.regions"
                :key="region.code"
                @click="selectRegion(region.code)"
                :class="[
                  'region-option flex items-center justify-between px-4 py-3 cursor-pointer',
                  'hover:bg-gray-50 transition-colors',
                  {
                    'bg-blue-50 text-blue-700': selectedRegion === region.code
                  }
                ]"
              >
                <div class="flex items-center space-x-3">
                  <span class="text-lg">{{ region.flag }}</span>
                  <div>
                    <div class="font-medium">{{ region.name }}</div>
                    <div v-if="showNativeName" class="text-sm text-gray-500">
                      {{ region.nativeName }}
                    </div>
                  </div>
                </div>
                
                <div class="flex items-center space-x-2">
                  <!-- 货币信息 -->
                  <div v-if="showCurrency" class="text-xs text-gray-400">
                    {{ region.currency }}
                  </div>
                  
                  <!-- 选中标记 -->
                  <div v-if="selectedRegion === region.code" class="text-blue-500">
                    <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                      <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"></path>
                    </svg>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 不分组显示 -->
        <div v-else class="region-list">
          <div
            v-for="region in filteredRegions"
            :key="region.code"
            @click="selectRegion(region.code)"
            :class="[
              'region-option flex items-center justify-between px-4 py-3 cursor-pointer',
              'hover:bg-gray-50 transition-colors',
              {
                'bg-blue-50 text-blue-700': selectedRegion === region.code
              }
            ]"
          >
            <div class="flex items-center space-x-3">
              <span class="text-lg">{{ region.flag }}</span>
              <div>
                <div class="font-medium">{{ region.name }}</div>
                <div v-if="showNativeName" class="text-sm text-gray-500">
                  {{ region.nativeName }}
                </div>
              </div>
            </div>
            
            <div class="flex items-center space-x-2">
              <!-- 货币信息 -->
              <div v-if="showCurrency" class="text-xs text-gray-400">
                {{ region.currency }}
              </div>
              
              <!-- 选中标记 -->
              <div v-if="selectedRegion === region.code" class="text-blue-500">
                <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                  <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"></path>
                </svg>
              </div>
            </div>
          </div>
        </div>

        <!-- 自动检测按钮 -->
        <div v-if="showAutoDetect" class="border-t p-2">
          <button
            @click="autoDetectRegion"
            :disabled="detecting"
            class="w-full px-3 py-2 text-sm text-blue-600 hover:bg-blue-50 rounded transition-colors disabled:opacity-50"
          >
            {{ detecting ? '检测中...' : '自动检测我的地区' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 网格模式 -->
    <div v-else-if="mode === 'grid'" class="grid-selector">
      <div :class="gridClass">
        <div
          v-for="region in regions"
          :key="region.code"
          @click="selectRegion(region.code)"
          :class="[
            'region-card p-4 border rounded-lg cursor-pointer transition-all duration-200',
            'hover:shadow-md hover:border-blue-400',
            {
              'border-blue-500 bg-blue-50': selectedRegion === region.code,
              'border-gray-200': selectedRegion !== region.code
            }
          ]"
        >
          <div class="flex items-center justify-between">
            <div class="flex items-center space-x-3">
              <span class="text-3xl">{{ region.flag }}</span>
              <div>
                <div class="font-semibold">{{ region.name }}</div>
                <div v-if="showNativeName" class="text-sm text-gray-500">
                  {{ region.nativeName }}
                </div>
                <div v-if="showCurrency" class="text-xs text-gray-400 mt-1">
                  {{ region.currency }}
                </div>
              </div>
            </div>
            <div v-if="selectedRegion === region.code" class="text-blue-500">
              <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"></path>
              </svg>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 地区信息显示 -->
    <div v-if="showRegionInfo" class="region-info mt-3 p-3 bg-gray-50 rounded-md">
      <div class="flex items-center space-x-3 mb-2">
        <span class="text-2xl">{{ currentRegionInfo.flag }}</span>
        <div>
          <div class="font-semibold">{{ currentRegionInfo.name }}</div>
          <div class="text-sm text-gray-600">{{ currentRegionInfo.nativeName }}</div>
        </div>
      </div>
      
      <div class="grid grid-cols-2 gap-4 text-sm">
        <div>
          <span class="text-gray-500">货币:</span>
          <span class="ml-1 font-medium">{{ currentRegionInfo.currency }}</span>
        </div>
        <div>
          <span class="text-gray-500">语言:</span>
          <span class="ml-1 font-medium">{{ currentRegionInfo.languages.join(', ') }}</span>
        </div>
        <div>
          <span class="text-gray-500">电话区号:</span>
          <span class="ml-1 font-medium">{{ currentRegionInfo.callingCode }}</span>
        </div>
        <div>
          <span class="text-gray-500">时区:</span>
          <span class="ml-1 font-medium">{{ currentRegionInfo.timezones[0] }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useRegion, CONTINENTS } from '@/composables/useRegion'

interface Props {
  // 显示模式
  mode?: 'simple' | 'dropdown' | 'grid'
  // 尺寸
  size?: 'small' | 'medium' | 'large'
  // 网格列数
  columns?: number
  // 是否显示搜索
  showSearch?: boolean
  // 是否显示本地名称
  showNativeName?: boolean
  // 是否显示货币
  showCurrency?: boolean
  // 是否按大洲分组
  groupByContinent?: boolean
  // 是否显示自动检测
  showAutoDetect?: boolean
  // 是否显示地区信息
  showRegionInfo?: boolean
  // 过滤地区（只显示指定的地区）
  filterRegions?: string[]
}

const props = withDefaults(defineProps<Props>(), {
  mode: 'dropdown',
  size: 'medium',
  columns: 3,
  showSearch: true,
  showNativeName: true,
  showCurrency: true,
  groupByContinent: true,
  showAutoDetect: true,
  showRegionInfo: false,
  filterRegions: undefined
})

const emit = defineEmits<{
  regionChange: [region: string]
  currencyChange: [currency: string]
  languageChange: [language: string]
}>()

const {
  currentRegion,
  currentRegionInfo,
  availableRegions,
  regionsByContinent,
  switchRegion,
  getRegionCurrency,
  getRegionLanguages,
  detectUserRegion,
  searchRegions
} = useRegion()

// 组件状态
const selectedRegion = ref(currentRegion.value)
const isDropdownOpen = ref(false)
const searchQuery = ref('')
const detecting = ref(false)
const dropdownRef = ref<HTMLElement>()

// 计算属性
const regions = computed(() => {
  let list = availableRegions.value
  
  // 过滤地区
  if (props.filterRegions) {
    list = list.filter(r => props.filterRegions!.includes(r.code))
  }
  
  return list
})

const filteredRegions = computed(() => {
  if (!searchQuery.value) return regions.value
  return searchRegions(searchQuery.value).filter(r => 
    !props.filterRegions || props.filterRegions.includes(r.code)
  )
})

const continentsWithRegions = computed(() => {
  return CONTINENTS.map(continent => ({
    ...continent,
    regions: (regionsByContinent.value[continent.code] || []).filter(r =>
      !searchQuery.value || 
      r.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      r.nativeName.toLowerCase().includes(searchQuery.value.toLowerCase())
    ).filter(r =>
      !props.filterRegions || props.filterRegions.includes(r.code)
    )
  })).filter(continent => continent.regions.length > 0)
})

const gridClass = computed(() => {
  const cols = props.columns
  return {
    'grid-cols-1': cols === 1,
    'grid-cols-2': cols === 2,
    'grid-cols-3': cols === 3,
    'grid-cols-4': cols === 4,
    'grid gap-4': true
  }
})

// 方法
const selectRegion = async (regionCode: string) => {
  selectedRegion.value = regionCode
  await handleRegionChange()
  closeDropdown()
}

const handleRegionChange = async () => {
  const success = await switchRegion(selectedRegion.value)
  if (success) {
    emit('regionChange', selectedRegion.value)
    
    // 同时触发货币和语言变化事件
    const currency = getRegionCurrency(selectedRegion.value)
    const languages = getRegionLanguages(selectedRegion.value)
    
    emit('currencyChange', currency)
    if (languages.length > 0) {
      emit('languageChange', languages[0])
    }
  }
}

const toggleDropdown = () => {
  isDropdownOpen.value = !isDropdownOpen.value
  if (isDropdownOpen.value) {
    searchQuery.value = ''
  }
}

const closeDropdown = () => {
  isDropdownOpen.value = false
}

const autoDetectRegion = async () => {
  detecting.value = true
  try {
    const detectedRegion = await detectUserRegion()
    await selectRegion(detectedRegion)
  } catch (error) {
    console.error('自动检测地区失败:', error)
  } finally {
    detecting.value = false
  }
}

// 点击外部关闭下拉菜单
const handleClickOutside = (event: Event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target as Node)) {
    closeDropdown()
  }
}

// 监听当前地区变化
watch(currentRegion, (newRegion) => {
  selectedRegion.value = newRegion
})

// 生命周期
onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.dropdown-menu {
  min-width: 350px;
}

.region-card {
  min-height: 100px;
}

.continent-header {
  position: sticky;
  top: 0;
  z-index: 10;
}

.region-option:last-child {
  border-bottom: none;
}

/* 滚动条样式 */
.dropdown-menu::-webkit-scrollbar {
  width: 6px;
}

.dropdown-menu::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.dropdown-menu::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.dropdown-menu::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>