<template>
  <div class="language-switcher">
    <!-- 简单模式 - 下拉选择 -->
    <div v-if="mode === 'simple'" class="simple-switcher">
      <select
        v-model="selectedLanguage"
        @change="handleLanguageChange"
        :class="[
          'language-select',
          'w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm',
          'focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500',
          { 'text-sm': size === 'small', 'text-lg': size === 'large' }
        ]"
      >
        <option v-for="language in languages" :key="language.code" :value="language.code">
          {{ language.flag }} {{ language.nativeName }} ({{ language.code }})
        </option>
      </select>
    </div>

    <!-- 卡片模式 - 网格布局 -->
    <div v-else-if="mode === 'grid'" class="grid-switcher">
      <div :class="gridClass">
        <div
          v-for="language in languages"
          :key="language.code"
          @click="selectLanguage(language.code)"
          :class="[
            'language-card p-4 border rounded-lg cursor-pointer transition-all duration-200',
            'hover:shadow-md hover:border-blue-400',
            {
              'border-blue-500 bg-blue-50': selectedLanguage === language.code,
              'border-gray-200': selectedLanguage !== language.code
            }
          ]"
        >
          <div class="flex items-center justify-between">
            <div class="flex items-center space-x-3">
              <span class="text-2xl">{{ language.flag }}</span>
              <div>
                <div class="font-semibold">{{ language.nativeName }}</div>
                <div class="text-sm text-gray-500">{{ language.name }}</div>
              </div>
            </div>
            <div v-if="selectedLanguage === language.code" class="text-blue-500">
              <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"></path>
              </svg>
            </div>
          </div>
          
          <!-- 额外信息 -->
          <div v-if="showRTL && language.rtl" class="mt-2 text-xs text-gray-400">
            RTL 语言
          </div>
        </div>
      </div>
    </div>

    <!-- 下拉菜单模式 -->
    <div v-else-if="mode === 'dropdown'" class="dropdown-switcher relative" ref="dropdownRef">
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
          <span class="text-xl">{{ currentLanguageInfo.flag }}</span>
          <div class="text-left">
            <div class="font-medium">{{ currentLanguageInfo.nativeName }}</div>
            <div v-if="showEnglishName" class="text-sm text-gray-500">
              {{ currentLanguageInfo.name }}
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
            placeholder="搜索语言..."
            class="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:ring-1 focus:ring-blue-500"
          >
        </div>

        <!-- 语言列表 -->
        <div class="language-list">
          <div
            v-for="language in filteredLanguages"
            :key="language.code"
            @click="selectLanguage(language.code)"
            :class="[
              'language-option flex items-center justify-between px-4 py-3 cursor-pointer',
              'hover:bg-gray-50 transition-colors',
              {
                'bg-blue-50 text-blue-700': selectedLanguage === language.code
              }
            ]"
          >
            <div class="flex items-center space-x-3">
              <span class="text-lg">{{ language.flag }}</span>
              <div>
                <div class="font-medium">{{ language.nativeName }}</div>
                <div v-if="showEnglishName" class="text-sm text-gray-500">
                  {{ language.name }}
                </div>
              </div>
            </div>
            
            <div class="flex items-center space-x-2">
              <!-- RTL标识 -->
              <div v-if="showRTL && language.rtl" class="text-xs text-gray-400">
                RTL
              </div>
              
              <!-- 选中标记 -->
              <div v-if="selectedLanguage === language.code" class="text-blue-500">
                <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                  <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"></path>
                </svg>
              </div>
            </div>
          </div>
        </div>

        <!-- 管理语言按钮 -->
        <div v-if="showManagement" class="border-t p-2">
          <button
            @click="openLanguageManagement"
            class="w-full px-3 py-2 text-sm text-blue-600 hover:bg-blue-50 rounded transition-colors"
          >
            管理语言设置
          </button>
        </div>
      </div>
    </div>

    <!-- 状态信息 -->
    <div v-if="showStatus" class="status-info mt-2 text-xs text-gray-500">
      <div v-if="loading">正在加载语言数据...</div>
      <div v-else-if="lastUpdated">
        语言更新时间: {{ formatDate(lastUpdated) }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useLanguage } from '@/composables/useLanguage'

interface Props {
  // 显示模式
  mode?: 'simple' | 'dropdown' | 'grid'
  // 尺寸
  size?: 'small' | 'medium' | 'large'
  // 网格列数
  columns?: number
  // 是否显示搜索
  showSearch?: boolean
  // 是否显示英文名称
  showEnglishName?: boolean
  // 是否显示RTL标识
  showRTL?: boolean
  // 是否显示管理按钮
  showManagement?: boolean
  // 是否显示状态信息
  showStatus?: boolean
  // 过滤语言（只显示指定的语言）
  filterLanguages?: string[]
}

const props = withDefaults(defineProps<Props>(), {
  mode: 'dropdown',
  size: 'medium',
  columns: 3,
  showSearch: true,
  showEnglishName: true,
  showRTL: false,
  showManagement: false,
  showStatus: false,
  filterLanguages: undefined
})

const emit = defineEmits<{
  languageChange: [language: string]
  managementClick: []
}>()

const {
  currentLanguage,
  currentLanguageInfo,
  supportedLanguages,
  switchLanguage
} = useLanguage()

// 组件状态
const selectedLanguage = ref(currentLanguage.value)
const isDropdownOpen = ref(false)
const searchQuery = ref('')
const loading = ref(false)
const lastUpdated = ref<Date | null>(null)
const dropdownRef = ref<HTMLElement>()

// 计算属性
const languages = computed(() => {
  let list = supportedLanguages
  
  // 过滤语言
  if (props.filterLanguages) {
    list = list.filter(l => props.filterLanguages!.includes(l.code))
  }
  
  return list
})

const filteredLanguages = computed(() => {
  if (!searchQuery.value) return languages.value
  
  const query = searchQuery.value.toLowerCase()
  return languages.value.filter(language => 
    language.code.toLowerCase().includes(query) ||
    language.name.toLowerCase().includes(query) ||
    language.nativeName.toLowerCase().includes(query)
  )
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
const selectLanguage = async (languageCode: string) => {
  selectedLanguage.value = languageCode
  await handleLanguageChange()
  closeDropdown()
}

const handleLanguageChange = async () => {
  loading.value = true
  try {
    const success = await switchLanguage(selectedLanguage.value)
    if (success) {
      emit('languageChange', selectedLanguage.value)
    }
  } finally {
    loading.value = false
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

const openLanguageManagement = () => {
  emit('managementClick')
  closeDropdown()
}

const formatDate = (date: Date) => {
  return date.toLocaleString()
}

// 点击外部关闭下拉菜单
const handleClickOutside = (event: Event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target as Node)) {
    closeDropdown()
  }
}

// 监听当前语言变化
watch(currentLanguage, (newLanguage) => {
  selectedLanguage.value = newLanguage
})

// 生命周期
onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  lastUpdated.value = new Date()
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.dropdown-menu {
  min-width: 300px;
}

.language-card {
  min-height: 80px;
}

.language-option:last-child {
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