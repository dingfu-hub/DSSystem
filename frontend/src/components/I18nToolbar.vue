<template>
  <div class="i18n-toolbar bg-white border-b border-gray-200 px-4 py-2">
    <div class="flex items-center justify-between max-w-7xl mx-auto">
      <!-- 左侧：地区和语言选择 -->
      <div class="flex items-center space-x-4">
        <!-- 地区选择器 -->
        <div class="region-section">
          <RegionSelector
            mode="dropdown"
            size="small"
            :show-search="true"
            :show-native-name="false"
            :show-currency="false"
            :group-by-continent="true"
            :show-auto-detect="true"
            @region-change="handleRegionChange"
            @currency-change="handleCurrencyChange"
            @language-change="handleLanguageChange"
          />
        </div>

        <!-- 分隔线 -->
        <div class="h-6 w-px bg-gray-300"></div>

        <!-- 语言选择器 -->
        <div class="language-section">
          <LanguageSwitcher
            mode="dropdown"
            size="small"
            :show-search="false"
            :show-management="false"
            @language-change="handleLanguageChange"
          />
        </div>
      </div>

      <!-- 右侧：货币选择和工具 -->
      <div class="flex items-center space-x-4">
        <!-- 货币选择器 -->
        <div class="currency-section">
          <CurrencySwitcher
            mode="dropdown"
            size="small"
            :show-search="false"
            :show-exchange-rate="false"
            :show-management="false"
            @currency-change="handleCurrencyChange"
          />
        </div>

        <!-- 分隔线 -->
        <div class="h-6 w-px bg-gray-300"></div>

        <!-- 工具按钮 -->
        <div class="tools-section flex items-center space-x-2">
          <!-- 刷新汇率按钮 -->
          <button
            @click="refreshExchangeRates"
            :disabled="refreshing"
            class="refresh-btn p-1.5 text-gray-500 hover:text-gray-700 hover:bg-gray-100 rounded transition-colors"
            title="刷新汇率"
          >
            <svg 
              :class="['w-4 h-4', { 'animate-spin': refreshing }]" 
              fill="none" 
              stroke="currentColor" 
              viewBox="0 0 24 24"
            >
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
            </svg>
          </button>

          <!-- 设置按钮 -->
          <button
            @click="openSettings"
            class="settings-btn p-1.5 text-gray-500 hover:text-gray-700 hover:bg-gray-100 rounded transition-colors"
            title="国际化设置"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"></path>
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- 状态指示器 -->
    <div v-if="showStatus" class="status-bar mt-2 px-4 py-1 bg-blue-50 border border-blue-200 rounded text-xs text-blue-700">
      <div class="flex items-center justify-between">
        <div class="flex items-center space-x-4">
          <span>地区: {{ currentRegionInfo.name }}</span>
          <span>语言: {{ currentLanguageInfo.nativeName }}</span>
          <span>货币: {{ currentCurrencyInfo.code }}</span>
        </div>
        <div v-if="lastUpdated" class="text-blue-500">
          更新时间: {{ formatTime(lastUpdated) }}
        </div>
      </div>
    </div>

    <!-- 设置面板 -->
    <div v-if="showSettings" class="settings-panel fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
      <div class="settings-content bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[80vh] overflow-y-auto">
        <div class="settings-header flex items-center justify-between p-6 border-b">
          <h3 class="text-lg font-semibold">国际化设置</h3>
          <button
            @click="closeSettings"
            class="text-gray-400 hover:text-gray-600 transition-colors"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>

        <div class="settings-body p-6 space-y-6">
          <!-- 自动检测设置 -->
          <div class="setting-group">
            <h4 class="text-md font-medium mb-3">自动检测</h4>
            <div class="space-y-3">
              <label class="flex items-center space-x-2">
                <input
                  v-model="settings.autoDetectRegion"
                  type="checkbox"
                  class="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                >
                <span class="text-sm">自动检测地区</span>
              </label>
              <label class="flex items-center space-x-2">
                <input
                  v-model="settings.autoDetectLanguage"
                  type="checkbox"
                  class="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                >
                <span class="text-sm">自动检测语言</span>
              </label>
              <label class="flex items-center space-x-2">
                <input
                  v-model="settings.autoDetectCurrency"
                  type="checkbox"
                  class="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                >
                <span class="text-sm">根据地区自动设置货币</span>
              </label>
            </div>
          </div>

          <!-- 显示设置 -->
          <div class="setting-group">
            <h4 class="text-md font-medium mb-3">显示设置</h4>
            <div class="space-y-3">
              <label class="flex items-center space-x-2">
                <input
                  v-model="settings.showNativeNames"
                  type="checkbox"
                  class="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                >
                <span class="text-sm">显示本地语言名称</span>
              </label>
              <label class="flex items-center space-x-2">
                <input
                  v-model="settings.showExchangeRates"
                  type="checkbox"
                  class="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                >
                <span class="text-sm">显示汇率信息</span>
              </label>
              <label class="flex items-center space-x-2">
                <input
                  v-model="settings.showToolbar"
                  type="checkbox"
                  class="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                >
                <span class="text-sm">显示工具栏</span>
              </label>
            </div>
          </div>

          <!-- 缓存设置 -->
          <div class="setting-group">
            <h4 class="text-md font-medium mb-3">缓存设置</h4>
            <div class="space-y-3">
              <div class="flex items-center justify-between">
                <span class="text-sm">翻译缓存</span>
                <button
                  @click="clearTranslationCache"
                  class="px-3 py-1 text-xs bg-red-100 text-red-600 rounded hover:bg-red-200 transition-colors"
                >
                  清除
                </button>
              </div>
              <div class="flex items-center justify-between">
                <span class="text-sm">货币汇率缓存</span>
                <button
                  @click="clearCurrencyCache"
                  class="px-3 py-1 text-xs bg-red-100 text-red-600 rounded hover:bg-red-200 transition-colors"
                >
                  清除
                </button>
              </div>
              <div class="flex items-center justify-between">
                <span class="text-sm">地区数据缓存</span>
                <button
                  @click="clearRegionCache"
                  class="px-3 py-1 text-xs bg-red-100 text-red-600 rounded hover:bg-red-200 transition-colors"
                >
                  清除
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="settings-footer flex items-center justify-end space-x-3 p-6 border-t bg-gray-50">
          <button
            @click="resetSettings"
            class="px-4 py-2 text-sm text-gray-600 hover:text-gray-800 transition-colors"
          >
            重置设置
          </button>
          <button
            @click="saveSettings"
            class="px-4 py-2 text-sm bg-blue-600 text-white rounded hover:bg-blue-700 transition-colors"
          >
            保存设置
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useLanguage } from '@/composables/useLanguage'
import { useCurrency } from '@/composables/useCurrency'
import { useRegion } from '@/composables/useRegion'
import LanguageSwitcher from './LanguageSwitcher.vue'
import CurrencySwitcher from './CurrencySwitcher.vue'
import RegionSelector from './RegionSelector.vue'

interface Props {
  // 是否显示状态栏
  showStatus?: boolean
  // 是否显示设置按钮
  showSettings?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showStatus: false,
  showSettings: true
})

const emit = defineEmits<{
  regionChange: [region: string]
  languageChange: [language: string]
  currencyChange: [currency: string]
  settingsChange: [settings: any]
}>()

// 组合式函数
const { currentLanguage, currentLanguageInfo, switchLanguage } = useLanguage()
const { currentCurrency, currentCurrencyInfo, switchCurrency, updateExchangeRates } = useCurrency()
const { currentRegion, currentRegionInfo, switchRegion } = useRegion()

// 组件状态
const refreshing = ref(false)
const showSettings = ref(false)
const lastUpdated = ref<Date | null>(null)

// 设置数据
const settings = ref({
  autoDetectRegion: true,
  autoDetectLanguage: true,
  autoDetectCurrency: true,
  showNativeNames: true,
  showExchangeRates: true,
  showToolbar: true
})

// 事件处理
const handleRegionChange = async (region: string) => {
  emit('regionChange', region)
  
  // 如果启用了自动设置，同时更新货币和语言
  if (settings.value.autoDetectCurrency) {
    // 这里可以根据地区自动设置货币
  }
  
  if (settings.value.autoDetectLanguage) {
    // 这里可以根据地区自动设置语言
  }
}

const handleLanguageChange = async (language: string) => {
  emit('languageChange', language)
}

const handleCurrencyChange = async (currency: string) => {
  emit('currencyChange', currency)
}

const refreshExchangeRates = async () => {
  refreshing.value = true
  try {
    await updateExchangeRates()
    lastUpdated.value = new Date()
  } catch (error) {
    console.error('刷新汇率失败:', error)
  } finally {
    refreshing.value = false
  }
}

const openSettings = () => {
  showSettings.value = true
}

const closeSettings = () => {
  showSettings.value = false
}

const saveSettings = () => {
  try {
    localStorage.setItem('i18n-settings', JSON.stringify(settings.value))
    emit('settingsChange', settings.value)
    closeSettings()
  } catch (error) {
    console.error('保存设置失败:', error)
  }
}

const resetSettings = () => {
  settings.value = {
    autoDetectRegion: true,
    autoDetectLanguage: true,
    autoDetectCurrency: true,
    showNativeNames: true,
    showExchangeRates: true,
    showToolbar: true
  }
}

const clearTranslationCache = () => {
  try {
    // 清除翻译缓存的逻辑
    localStorage.removeItem('translation-cache')
    console.log('翻译缓存已清除')
  } catch (error) {
    console.error('清除翻译缓存失败:', error)
  }
}

const clearCurrencyCache = () => {
  try {
    // 清除货币缓存的逻辑
    localStorage.removeItem('currency-cache')
    console.log('货币缓存已清除')
  } catch (error) {
    console.error('清除货币缓存失败:', error)
  }
}

const clearRegionCache = () => {
  try {
    // 清除地区缓存的逻辑
    localStorage.removeItem('region-cache')
    console.log('地区缓存已清除')
  } catch (error) {
    console.error('清除地区缓存失败:', error)
  }
}

const formatTime = (date: Date) => {
  return date.toLocaleTimeString()
}

// 加载设置
const loadSettings = () => {
  try {
    const savedSettings = localStorage.getItem('i18n-settings')
    if (savedSettings) {
      settings.value = { ...settings.value, ...JSON.parse(savedSettings) }
    }
  } catch (error) {
    console.error('加载设置失败:', error)
  }
}

// 生命周期
onMounted(() => {
  loadSettings()
  lastUpdated.value = new Date()
})

// 监听设置变化并自动保存
watch(settings, (newSettings) => {
  try {
    localStorage.setItem('i18n-settings', JSON.stringify(newSettings))
  } catch (error) {
    console.error('自动保存设置失败:', error)
  }
}, { deep: true })
</script>

<style scoped>
.i18n-toolbar {
  position: sticky;
  top: 0;
  z-index: 40;
  backdrop-filter: blur(8px);
  background-color: rgba(255, 255, 255, 0.95);
}

.settings-panel {
  backdrop-filter: blur(4px);
}

.settings-content {
  animation: slideIn 0.2s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.refresh-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>