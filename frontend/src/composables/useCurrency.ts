import { ref, computed, readonly } from 'vue'

// 货币信息接口
export interface CurrencyInfo {
  code: string
  name: string
  symbol: string
  exchangeRate: number
  isBaseCurrency: boolean
  decimalPlaces: number
  formatTemplate: string
  supportedCountries: string[]
}

// 支持的货币列表（默认数据）
export const DEFAULT_CURRENCIES: CurrencyInfo[] = [
  {
    code: 'USD',
    name: 'US Dollar',
    symbol: '$',
    exchangeRate: 1.0,
    isBaseCurrency: true,
    decimalPlaces: 2,
    formatTemplate: '{symbol}{amount}',
    supportedCountries: ['US', 'CA']
  },
  {
    code: 'EUR',
    name: 'Euro',
    symbol: '€',
    exchangeRate: 0.85,
    isBaseCurrency: false,
    decimalPlaces: 2,
    formatTemplate: '{symbol}{amount}',
    supportedCountries: ['DE', 'FR', 'IT', 'ES', 'NL']
  },
  {
    code: 'GBP',
    name: 'British Pound',
    symbol: '£',
    exchangeRate: 0.73,
    isBaseCurrency: false,
    decimalPlaces: 2,
    formatTemplate: '{symbol}{amount}',
    supportedCountries: ['GB']
  },
  {
    code: 'CNY',
    name: 'Chinese Yuan',
    symbol: '¥',
    exchangeRate: 7.25,
    isBaseCurrency: false,
    decimalPlaces: 2,
    formatTemplate: '{symbol}{amount}',
    supportedCountries: ['CN']
  },
  {
    code: 'JPY',
    name: 'Japanese Yen',
    symbol: '¥',
    exchangeRate: 149.50,
    isBaseCurrency: false,
    decimalPlaces: 0,
    formatTemplate: '{symbol}{amount}',
    supportedCountries: ['JP']
  },
  {
    code: 'KRW',
    name: 'Korean Won',
    symbol: '₩',
    exchangeRate: 1320.00,
    isBaseCurrency: false,
    decimalPlaces: 0,
    formatTemplate: '{symbol}{amount}',
    supportedCountries: ['KR']
  }
]

/**
 * 货币管理组合式函数
 */
export function useCurrency() {
  // 当前货币
  const currentCurrency = ref('USD')
  
  // 可用货币列表
  const availableCurrencies = ref<CurrencyInfo[]>(DEFAULT_CURRENCIES)
  
  // 汇率缓存
  const exchangeRateCache = ref<Map<string, { rate: number; timestamp: number }>>(new Map())
  
  // 当前货币信息
  const currentCurrencyInfo = computed(() => {
    return availableCurrencies.value.find(c => c.code === currentCurrency.value) || DEFAULT_CURRENCIES[0]
  })
  
  // 基础货币
  const baseCurrency = computed(() => {
    return availableCurrencies.value.find(c => c.isBaseCurrency) || DEFAULT_CURRENCIES[0]
  })
  
  // 货币转换
  const convertCurrency = (amount: number, fromCurrency: string, toCurrency: string): number => {
    if (fromCurrency === toCurrency) return amount
    
    const fromCurr = availableCurrencies.value.find(c => c.code === fromCurrency)
    const toCurr = availableCurrencies.value.find(c => c.code === toCurrency)
    
    if (!fromCurr || !toCurr) {
      console.warn('货币转换失败：找不到货币信息', { fromCurrency, toCurrency })
      return amount
    }
    
    // 转换逻辑：金额 -> 基础货币 -> 目标货币
    const baseAmount = fromCurr.isBaseCurrency ? amount : amount / fromCurr.exchangeRate
    const convertedAmount = toCurr.isBaseCurrency ? baseAmount : baseAmount * toCurr.exchangeRate
    
    return Math.round(convertedAmount * Math.pow(10, toCurr.decimalPlaces)) / Math.pow(10, toCurr.decimalPlaces)
  }
  
  // 格式化金额
  const formatAmount = (amount: number, currencyCode?: string): string => {
    const currency = currencyCode 
      ? availableCurrencies.value.find(c => c.code === currencyCode)
      : currentCurrencyInfo.value
    
    if (!currency) return amount.toString()
    
    const formattedAmount = amount.toLocaleString(undefined, {
      minimumFractionDigits: currency.decimalPlaces,
      maximumFractionDigits: currency.decimalPlaces
    })
    
    return currency.formatTemplate
      .replace('{symbol}', currency.symbol)
      .replace('{amount}', formattedAmount)
      .replace('{code}', currency.code)
  }
  
  // 切换货币
  const switchCurrency = async (currencyCode: string) => {
    try {
      const currency = availableCurrencies.value.find(c => c.code === currencyCode)
      if (!currency) {
        throw new Error(`不支持的货币: ${currencyCode}`)
      }
      
      currentCurrency.value = currencyCode
      
      // 保存到本地存储
      localStorage.setItem('preferred-currency', currencyCode)
      
      // 更新用户货币偏好
      await updateUserCurrencyPreference(currencyCode)
      
      return true
    } catch (error) {
      console.error('切换货币失败:', error)
      return false
    }
  }
  
  // 根据国家获取推荐货币
  const getCurrencyByCountry = (countryCode: string): CurrencyInfo | null => {
    return availableCurrencies.value.find(c => 
      c.supportedCountries.includes(countryCode.toUpperCase())
    ) || null
  }
  
  // 初始化货币
  const initCurrency = () => {
    const storedCurrency = localStorage.getItem('preferred-currency')
    if (storedCurrency && availableCurrencies.value.find(c => c.code === storedCurrency)) {
      currentCurrency.value = storedCurrency
    }
  }
  
  // 加载货币数据
  const loadCurrencies = async () => {
    try {
      const response = await fetch('/api/currencies?enabled=true')
      if (response.ok) {
        const result = await response.json()
        if (result.data && Array.isArray(result.data.content)) {
          availableCurrencies.value = result.data.content.map((c: any) => ({
            code: c.code,
            name: c.name,
            symbol: c.symbol,
            exchangeRate: parseFloat(c.exchangeRate),
            isBaseCurrency: c.isBaseCurrency,
            decimalPlaces: c.decimalPlaces || 2,
            formatTemplate: c.formatTemplate || '{symbol}{amount}',
            supportedCountries: c.supportedCountries ? c.supportedCountries.split(',') : []
          }))
        }
      }
    } catch (error) {
      console.warn('加载货币数据失败，使用默认数据:', error)
    }
  }
  
  // 更新汇率
  const updateExchangeRates = async () => {
    try {
      const response = await fetch('/api/currencies/exchange-rates/update', {
        method: 'POST'
      })
      
      if (response.ok) {
        await loadCurrencies()
        return true
      }
      return false
    } catch (error) {
      console.error('更新汇率失败:', error)
      return false
    }
  }
  
  return {
    currentCurrency: readonly(currentCurrency),
    currentCurrencyInfo,
    availableCurrencies: readonly(availableCurrencies),
    baseCurrency,
    convertCurrency,
    formatAmount,
    switchCurrency,
    getCurrencyByCountry,
    initCurrency,
    loadCurrencies,
    updateExchangeRates
  }
}

/**
 * 更新用户货币偏好
 */
async function updateUserCurrencyPreference(currencyCode: string) {
  try {
    const response = await fetch('/api/users/currency-preference', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('access_token')}`
      },
      body: JSON.stringify({ preferredCurrency: currencyCode })
    })
    
    if (!response.ok) {
      throw new Error('更新货币偏好失败')
    }
  } catch (error) {
    console.warn('更新用户货币偏好失败:', error)
  }
}

/**
 * 货币API类
 */
export class CurrencyAPI {
  private static readonly BASE_URL = '/api/currencies'
  
  static async getCurrencies() {
    const response = await fetch(`${this.BASE_URL}?enabled=true`)
    if (!response.ok) {
      throw new Error('获取货币列表失败')
    }
    return response.json()
  }
  
  static async convertAmount(amount: number, fromCurrency: string, toCurrency: string) {
    const response = await fetch(`${this.BASE_URL}/convert`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        amount,
        fromCurrency,
        toCurrency
      })
    })
    
    if (!response.ok) {
      throw new Error('货币转换失败')
    }
    
    const result = await response.json()
    return result.data
  }
  
  static async formatAmount(amount: number, currencyCode: string) {
    const response = await fetch(`${this.BASE_URL}/format`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        amount,
        currencyCode
      })
    })
    
    if (!response.ok) {
      throw new Error('格式化金额失败')
    }
    
    const result = await response.json()
    return result.data
  }
}