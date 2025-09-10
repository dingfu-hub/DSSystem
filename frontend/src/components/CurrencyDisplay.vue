<template>
  <div class="currency-display inline-flex items-center">
    <!-- 货币金额显示 -->
    <span 
      v-if="!showSelector" 
      :class="[
        'currency-amount',
        sizeClass,
        {
          'text-green-600': isPositive,
          'text-red-600': isNegative,
          'font-bold': bold
        }
      ]"
    >
      {{ formattedAmount }}
    </span>
    
    <!-- 货币选择器 -->
    <div v-if="showSelector" class="currency-selector flex items-center space-x-2">
      <span :class="['currency-amount', sizeClass, { 'font-bold': bold }]">
        {{ formattedAmount }}
      </span>
      
      <select
        v-model="selectedCurrency"
        @change="handleCurrencyChange"
        class="currency-select text-sm border border-gray-300 rounded px-2 py-1 focus:outline-none focus:ring-2 focus:ring-blue-500"
      >
        <option 
          v-for="currency in availableCurrencies" 
          :key="currency.code" 
          :value="currency.code"
        >
          {{ currency.symbol }} {{ currency.code }}
        </option>
      </select>
    </div>
    
    <!-- 转换显示 -->
    <div v-if="showConversion && convertedAmount !== null" class="conversion-display ml-2">
      <span class="text-sm text-gray-500">
        (≈ {{ formatAmount(convertedAmount, conversionCurrency) }})
      </span>
    </div>
    
    <!-- 汇率信息 -->
    <div v-if="showExchangeRate && exchangeRateInfo" class="exchange-rate-info ml-2">
      <span class="text-xs text-gray-400">
        1 {{ originalCurrency }} = {{ exchangeRateInfo.toFixed(4) }} {{ currentCurrency }}
      </span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch, onMounted } from 'vue'
import { useCurrency } from '@/composables/useCurrency'

interface Props {
  // 金额
  amount: number
  // 原始货币代码
  currency?: string
  // 是否显示货币选择器
  showSelector?: boolean
  // 是否显示转换金额
  showConversion?: boolean
  // 转换目标货币
  conversionCurrency?: string
  // 是否显示汇率信息
  showExchangeRate?: boolean
  // 尺寸大小
  size?: 'small' | 'medium' | 'large'
  // 是否加粗
  bold?: boolean
  // 精度（小数位数）
  precision?: number
}

const props = withDefaults(defineProps<Props>(), {
  currency: '',
  showSelector: false,
  showConversion: false,
  conversionCurrency: 'USD',
  showExchangeRate: false,
  size: 'medium',
  bold: false,
  precision: undefined
})

const emit = defineEmits<{
  currencyChange: [currency: string]
}>()

const { 
  currentCurrency, 
  currentCurrencyInfo, 
  availableCurrencies, 
  convertCurrency, 
  formatAmount,
  switchCurrency 
} = useCurrency()

// 选中的货币
const selectedCurrency = ref(props.currency || currentCurrency.value)

// 原始货币
const originalCurrency = computed(() => props.currency || currentCurrency.value)

// 显示货币
const displayCurrency = computed(() => 
  props.showSelector ? selectedCurrency.value : originalCurrency.value
)

// 尺寸样式类
const sizeClass = computed(() => {
  switch (props.size) {
    case 'small': return 'text-sm'
    case 'large': return 'text-lg'
    default: return 'text-base'
  }
})

// 判断正负数
const isPositive = computed(() => props.amount > 0)
const isNegative = computed(() => props.amount < 0)

// 格式化后的金额
const formattedAmount = computed(() => {
  let amount = props.amount
  
  // 如果显示选择器，需要转换到选中的货币
  if (props.showSelector && selectedCurrency.value !== originalCurrency.value) {
    amount = convertCurrency(props.amount, originalCurrency.value, selectedCurrency.value)
  }
  
  // 应用自定义精度
  if (props.precision !== undefined) {
    amount = Math.round(amount * Math.pow(10, props.precision)) / Math.pow(10, props.precision)
  }
  
  return formatAmount(amount, displayCurrency.value)
})

// 转换金额
const convertedAmount = computed(() => {
  if (!props.showConversion) return null
  
  return convertCurrency(
    props.amount, 
    originalCurrency.value, 
    props.conversionCurrency
  )
})

// 汇率信息
const exchangeRateInfo = computed(() => {
  if (!props.showExchangeRate) return null
  
  const fromCurr = availableCurrencies.value.find(c => c.code === originalCurrency.value)
  const toCurr = availableCurrencies.value.find(c => c.code === displayCurrency.value)
  
  if (!fromCurr || !toCurr || fromCurr.code === toCurr.code) return null
  
  return convertCurrency(1, fromCurr.code, toCurr.code)
})

// 处理货币变更
const handleCurrencyChange = () => {
  emit('currencyChange', selectedCurrency.value)
}

// 监听当前货币变化
watch(currentCurrency, (newCurrency) => {
  if (!props.currency && !props.showSelector) {
    selectedCurrency.value = newCurrency
  }
})

// 监听货币属性变化
watch(() => props.currency, (newCurrency) => {
  if (newCurrency && !props.showSelector) {
    selectedCurrency.value = newCurrency
  }
})

onMounted(() => {
  // 初始化选中货币
  if (props.currency) {
    selectedCurrency.value = props.currency
  } else if (!props.showSelector) {
    selectedCurrency.value = currentCurrency.value
  }
})
</script>

<style scoped>
.currency-display {
  font-variant-numeric: tabular-nums;
}

.currency-amount {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
}

.currency-select {
  min-width: 80px;
}

.conversion-display {
  font-size: 0.875rem;
}

.exchange-rate-info {
  font-size: 0.75rem;
}
</style>