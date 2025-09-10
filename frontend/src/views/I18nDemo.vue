<template>
  <div class="i18n-demo-page min-h-screen bg-gray-50">
    <!-- 国际化工具栏 -->
    <I18nToolbar 
      :show-status="true"
      :show-settings="true"
      @region-change="handleRegionChange"
      @language-change="handleLanguageChange"
      @currency-change="handleCurrencyChange"
      @settings-change="handleSettingsChange"
    />

    <!-- 主要内容区域 -->
    <div class="container mx-auto px-4 py-8">
      <h1 class="text-3xl font-bold text-gray-900 mb-8">国际化功能演示</h1>

      <!-- 功能展示卡片网格 -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        
        <!-- 货币显示演示 -->
        <div class="demo-card bg-white rounded-lg shadow-md p-6">
          <h3 class="text-lg font-semibold mb-4">货币显示组件</h3>
          <div class="space-y-3">
            <div class="flex justify-between items-center">
              <span class="text-gray-600">基础显示:</span>
              <CurrencyDisplay :amount="199.99" />
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-600">带选择器:</span>
              <CurrencyDisplay 
                :amount="199.99" 
                :show-selector="true"
                @currency-change="onCurrencyChange"
              />
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-600">显示转换:</span>
              <CurrencyDisplay 
                :amount="199.99" 
                currency="USD"
                :show-conversion="true" 
                conversion-currency="EUR"
              />
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-600">显示汇率:</span>
              <CurrencyDisplay 
                :amount="199.99" 
                :show-exchange-rate="true"
                size="small"
              />
            </div>
          </div>
        </div>

        <!-- 货币切换器演示 -->
        <div class="demo-card bg-white rounded-lg shadow-md p-6">
          <h3 class="text-lg font-semibold mb-4">货币切换器</h3>
          <div class="space-y-4">
            <div>
              <label class="block text-sm text-gray-600 mb-2">下拉模式:</label>
              <CurrencySwitcher 
                mode="dropdown" 
                size="small"
                @currency-change="onCurrencyChange"
              />
            </div>
            <div>
              <label class="block text-sm text-gray-600 mb-2">简单模式:</label>
              <CurrencySwitcher 
                mode="simple" 
                size="small"
                :show-search="false"
              />
            </div>
          </div>
        </div>

        <!-- 语言切换器演示 -->
        <div class="demo-card bg-white rounded-lg shadow-md p-6">
          <h3 class="text-lg font-semibold mb-4">语言切换器</h3>
          <div class="space-y-4">
            <div>
              <label class="block text-sm text-gray-600 mb-2">下拉模式:</label>
              <LanguageSwitcher 
                mode="dropdown"
                size="small"
                @language-change="onLanguageChange"
              />
            </div>
            <div>
              <label class="block text-sm text-gray-600 mb-2">简单模式:</label>
              <LanguageSwitcher 
                mode="simple" 
                size="small"
                :show-search="false"
              />
            </div>
          </div>
        </div>

        <!-- 地区选择器演示 -->
        <div class="demo-card bg-white rounded-lg shadow-md p-6">
          <h3 class="text-lg font-semibold mb-4">地区选择器</h3>
          <div class="space-y-4">
            <div>
              <label class="block text-sm text-gray-600 mb-2">下拉模式:</label>
              <RegionSelector 
                mode="dropdown"
                size="small"
                :group-by-continent="true"
                @region-change="onRegionChange"
                @currency-change="onCurrencyChange"
                @language-change="onLanguageChange"
              />
            </div>
          </div>
        </div>

        <!-- 多语言格式化演示 -->
        <div class="demo-card bg-white rounded-lg shadow-md p-6">
          <h3 class="text-lg font-semibold mb-4">格式化演示</h3>
          <div class="space-y-3">
            <div>
              <span class="block text-sm text-gray-600 mb-1">不同尺寸:</span>
              <div class="space-y-1">
                <CurrencyDisplay :amount="1234.56" size="small" />
                <CurrencyDisplay :amount="1234.56" size="medium" />
                <CurrencyDisplay :amount="1234.56" size="large" />
              </div>
            </div>
            <div>
              <span class="block text-sm text-gray-600 mb-1">正负数显示:</span>
              <div class="space-y-1">
                <CurrencyDisplay :amount="123.45" />
                <CurrencyDisplay :amount="-123.45" />
              </div>
            </div>
          </div>
        </div>

        <!-- 批量转换演示 -->
        <div class="demo-card bg-white rounded-lg shadow-md p-6">
          <h3 class="text-lg font-semibold mb-4">批量转换</h3>
          <div class="space-y-2">
            <div v-for="currency in ['USD', 'EUR', 'GBP', 'CNY', 'JPY']" :key="currency" class="flex justify-between">
              <span class="text-gray-600">{{ currency }}:</span>
              <CurrencyDisplay :amount="convertedAmounts[currency] || 0" :currency="currency" />
            </div>
          </div>
        </div>
      </div>

      <!-- 状态信息 -->
      <div class="mt-8 bg-white rounded-lg shadow-md p-6">
        <h3 class="text-lg font-semibold mb-4">当前状态</h3>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div class="status-item">
            <span class="block text-sm text-gray-600 mb-1">当前地区:</span>
            <span class="font-medium">{{ currentRegionInfo.name }} ({{ currentRegionInfo.code }})</span>
          </div>
          <div class="status-item">
            <span class="block text-sm text-gray-600 mb-1">当前语言:</span>
            <span class="font-medium">{{ currentLanguageInfo.nativeName }}</span>
          </div>
          <div class="status-item">
            <span class="block text-sm text-gray-600 mb-1">当前货币:</span>
            <span class="font-medium">{{ currentCurrencyInfo.name }} ({{ currentCurrencyInfo.code }})</span>
          </div>
        </div>
      </div>

      <!-- 网格布局演示 -->
      <div class="mt-8 bg-white rounded-lg shadow-md p-6">
        <h3 class="text-lg font-semibold mb-4">网格布局演示</h3>
        <div class="space-y-6">
          <div>
            <h4 class="text-md font-medium mb-3">货币网格选择器</h4>
            <CurrencySwitcher 
              mode="grid" 
              :columns="3"
              :show-exchange-rate="true"
              @currency-change="onCurrencyChange"
            />
          </div>
          
          <div>
            <h4 class="text-md font-medium mb-3">语言网格选择器</h4>
            <LanguageSwitcher 
              mode="grid"
              :columns="3"
              :show-rtl="true"
              :filter-languages="['en', 'zh', 'es', 'fr', 'de', 'ja']"
              @language-change="onLanguageChange"
            />
          </div>
          
          <div>
            <h4 class="text-md font-medium mb-3">地区网格选择器</h4>
            <RegionSelector 
              mode="grid"
              :columns="4"
              :show-currency="true"
              :filter-regions="['US', 'CN', 'GB', 'DE', 'FR', 'JP', 'KR', 'AU']"
              @region-change="onRegionChange"
            />
          </div>
        </div>
      </div>

      <!-- API 测试区域 -->
      <div class="mt-8 bg-white rounded-lg shadow-md p-6">
        <h3 class="text-lg font-semibold mb-4">API 测试</h3>
        <div class="space-y-4">
          <div class="flex space-x-4">
            <button 
              @click="testCurrencyAPI"
              class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 transition-colors"
            >
              测试货币 API
            </button>
            <button 
              @click="testTranslationAPI"
              class="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 transition-colors"
            >
              测试翻译 API
            </button>
            <button 
              @click="testRegionAPI"
              class="px-4 py-2 bg-purple-600 text-white rounded hover:bg-purple-700 transition-colors"
            >
              测试地区 API
            </button>
          </div>
          
          <!-- API 测试结果 -->
          <div v-if="apiTestResults.length > 0" class="mt-4">
            <h4 class="text-md font-medium mb-2">测试结果:</h4>
            <div class="bg-gray-100 rounded p-3 max-h-40 overflow-y-auto">
              <div v-for="(result, index) in apiTestResults" :key="index" class="text-sm mb-1">
                <span class="text-gray-600">{{ result.timestamp }}:</span>
                <span :class="result.success ? 'text-green-600' : 'text-red-600'">
                  {{ result.message }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue'
import { useLanguage } from '@/composables/useLanguage'
import { useCurrency } from '@/composables/useCurrency'
import { useRegion } from '@/composables/useRegion'
import { TranslationAPI } from '@/composables/useLanguage'
import { CurrencyAPI } from '@/composables/useCurrency'
import { RegionAPI } from '@/composables/useRegion'

import I18nToolbar from '@/components/I18nToolbar.vue'
import CurrencyDisplay from '@/components/CurrencyDisplay.vue'
import CurrencySwitcher from '@/components/CurrencySwitcher.vue'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'
import RegionSelector from '@/components/RegionSelector.vue'

// 组合式函数
const { currentLanguage, currentLanguageInfo } = useLanguage()
const { currentCurrency, currentCurrencyInfo, convertCurrency } = useCurrency()
const { currentRegion, currentRegionInfo } = useRegion()

// 反应式数据
const convertedAmounts = reactive<Record<string, number>>({})
const apiTestResults = ref<Array<{ timestamp: string; message: string; success: boolean }>>([])

// 事件处理
const handleRegionChange = (region: string) => {
  console.log('地区变更:', region)
  addTestResult(`地区已切换到: ${region}`, true)
}

const handleLanguageChange = (language: string) => {
  console.log('语言变更:', language)
  addTestResult(`语言已切换到: ${language}`, true)
}

const handleCurrencyChange = (currency: string) => {
  console.log('货币变更:', currency)
  addTestResult(`货币已切换到: ${currency}`, true)
  updateConvertedAmounts()
}

const handleSettingsChange = (settings: any) => {
  console.log('设置变更:', settings)
  addTestResult('国际化设置已更新', true)
}

const onCurrencyChange = (currency: string) => {
  console.log('组件货币变更:', currency)
}

const onLanguageChange = (language: string) => {
  console.log('组件语言变更:', language)
}

const onRegionChange = (region: string) => {
  console.log('组件地区变更:', region)
}

// 批量转换金额
const updateConvertedAmounts = () => {
  const baseAmount = 100
  const currencies = ['USD', 'EUR', 'GBP', 'CNY', 'JPY']
  
  currencies.forEach(currency => {
    try {
      convertedAmounts[currency] = convertCurrency(baseAmount, currentCurrency.value, currency)
    } catch (error) {
      console.warn(`转换到 ${currency} 失败:`, error)
      convertedAmounts[currency] = baseAmount
    }
  })
}

// API 测试函数
const testCurrencyAPI = async () => {
  try {
    const result = await CurrencyAPI.getCurrencies()
    addTestResult(`货币 API 测试成功: 获取到 ${result.data?.content?.length || 0} 种货币`, true)
  } catch (error) {
    addTestResult(`货币 API 测试失败: ${error.message}`, false)
  }
}

const testTranslationAPI = async () => {
  try {
    const result = await TranslationAPI.translateText('Hello World', 'en', 'zh')
    addTestResult(`翻译 API 测试成功: ${result.data || '翻译完成'}`, true)
  } catch (error) {
    addTestResult(`翻译 API 测试失败: ${error.message}`, false)
  }
}

const testRegionAPI = async () => {
  try {
    const result = await RegionAPI.getRegions()
    addTestResult(`地区 API 测试成功: 获取到地区数据`, true)
  } catch (error) {
    addTestResult(`地区 API 测试失败: ${error.message}`, false)
  }
}

const addTestResult = (message: string, success: boolean) => {
  const timestamp = new Date().toLocaleTimeString()
  apiTestResults.value.unshift({ timestamp, message, success })
  
  // 限制结果数量
  if (apiTestResults.value.length > 10) {
    apiTestResults.value = apiTestResults.value.slice(0, 10)
  }
}

// 生命周期
onMounted(() => {
  updateConvertedAmounts()
  addTestResult('国际化演示页面已加载', true)
})
</script>

<style scoped>
.demo-card {
  transition: transform 0.2s ease-in-out, box-shadow 0.2s ease-in-out;
}

.demo-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

.status-item {
  padding: 1rem;
  background-color: #f8fafc;
  border-radius: 0.5rem;
  border-left: 4px solid #3b82f6;
}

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
</style>