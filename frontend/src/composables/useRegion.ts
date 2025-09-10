import { ref, computed, readonly } from 'vue'

// 国家/地区信息接口
export interface CountryInfo {
  code: string
  name: string
  nativeName: string
  continent: string
  currency: string
  languages: string[]
  flag: string
  callingCode: string
  timezones: string[]
}

// 支持的国家/地区列表
export const SUPPORTED_COUNTRIES: CountryInfo[] = [
  {
    code: 'US',
    name: 'United States',
    nativeName: 'United States',
    continent: 'North America',
    currency: 'USD',
    languages: ['en'],
    flag: '🇺🇸',
    callingCode: '+1',
    timezones: ['UTC-5', 'UTC-6', 'UTC-7', 'UTC-8']
  },
  {
    code: 'CN',
    name: 'China',
    nativeName: '中国',
    continent: 'Asia',
    currency: 'CNY',
    languages: ['zh'],
    flag: '🇨🇳',
    callingCode: '+86',
    timezones: ['UTC+8']
  },
  {
    code: 'GB',
    name: 'United Kingdom',
    nativeName: 'United Kingdom',
    continent: 'Europe',
    currency: 'GBP',
    languages: ['en'],
    flag: '🇬🇧',
    callingCode: '+44',
    timezones: ['UTC+0']
  },
  {
    code: 'DE',
    name: 'Germany',
    nativeName: 'Deutschland',
    continent: 'Europe',
    currency: 'EUR',
    languages: ['de'],
    flag: '🇩🇪',
    callingCode: '+49',
    timezones: ['UTC+1']
  },
  {
    code: 'FR',
    name: 'France',
    nativeName: 'France',
    continent: 'Europe',
    currency: 'EUR',
    languages: ['fr'],
    flag: '🇫🇷',
    callingCode: '+33',
    timezones: ['UTC+1']
  },
  {
    code: 'JP',
    name: 'Japan',
    nativeName: '日本',
    continent: 'Asia',
    currency: 'JPY',
    languages: ['ja'],
    flag: '🇯🇵',
    callingCode: '+81',
    timezones: ['UTC+9']
  },
  {
    code: 'KR',
    name: 'South Korea',
    nativeName: '대한민국',
    continent: 'Asia',
    currency: 'KRW',
    languages: ['ko'],
    flag: '🇰🇷',
    callingCode: '+82',
    timezones: ['UTC+9']
  },
  {
    code: 'CA',
    name: 'Canada',
    nativeName: 'Canada',
    continent: 'North America',
    currency: 'CAD',
    languages: ['en', 'fr'],
    flag: '🇨🇦',
    callingCode: '+1',
    timezones: ['UTC-3.5', 'UTC-4', 'UTC-5', 'UTC-6', 'UTC-7', 'UTC-8']
  },
  {
    code: 'AU',
    name: 'Australia',
    nativeName: 'Australia',
    continent: 'Oceania',
    currency: 'AUD',
    languages: ['en'],
    flag: '🇦🇺',
    callingCode: '+61',
    timezones: ['UTC+8', 'UTC+9.5', 'UTC+10', 'UTC+11']
  },
  {
    code: 'IT',
    name: 'Italy',
    nativeName: 'Italia',
    continent: 'Europe',
    currency: 'EUR',
    languages: ['it'],
    flag: '🇮🇹',
    callingCode: '+39',
    timezones: ['UTC+1']
  },
  {
    code: 'ES',
    name: 'Spain',
    nativeName: 'España',
    continent: 'Europe',
    currency: 'EUR',
    languages: ['es'],
    flag: '🇪🇸',
    callingCode: '+34',
    timezones: ['UTC+1']
  },
  {
    code: 'NL',
    name: 'Netherlands',
    nativeName: 'Nederland',
    continent: 'Europe',
    currency: 'EUR',
    languages: ['nl'],
    flag: '🇳🇱',
    callingCode: '+31',
    timezones: ['UTC+1']
  },
  {
    code: 'BR',
    name: 'Brazil',
    nativeName: 'Brasil',
    continent: 'South America',
    currency: 'BRL',
    languages: ['pt'],
    flag: '🇧🇷',
    callingCode: '+55',
    timezones: ['UTC-2', 'UTC-3', 'UTC-4', 'UTC-5']
  },
  {
    code: 'IN',
    name: 'India',
    nativeName: 'भारत',
    continent: 'Asia',
    currency: 'INR',
    languages: ['hi', 'en'],
    flag: '🇮🇳',
    callingCode: '+91',
    timezones: ['UTC+5.5']
  },
  {
    code: 'RU',
    name: 'Russia',
    nativeName: 'Россия',
    continent: 'Europe',
    currency: 'RUB',
    languages: ['ru'],
    flag: '🇷🇺',
    callingCode: '+7',
    timezones: ['UTC+2', 'UTC+3', 'UTC+4', 'UTC+5', 'UTC+6', 'UTC+7', 'UTC+8', 'UTC+9', 'UTC+10', 'UTC+11', 'UTC+12']
  },
  {
    code: 'MX',
    name: 'Mexico',
    nativeName: 'México',
    continent: 'North America',
    currency: 'MXN',
    languages: ['es'],
    flag: '🇲🇽',
    callingCode: '+52',
    timezones: ['UTC-6', 'UTC-7', 'UTC-8']
  }
]

// 大洲分组
export const CONTINENTS = [
  { code: 'Asia', name: 'Asia', nativeName: '亚洲' },
  { code: 'Europe', name: 'Europe', nativeName: '欧洲' },
  { code: 'North America', name: 'North America', nativeName: '北美洲' },
  { code: 'South America', name: 'South America', nativeName: '南美洲' },
  { code: 'Africa', name: 'Africa', nativeName: '非洲' },
  { code: 'Oceania', name: 'Oceania', nativeName: '大洋洲' }
]

/**
 * 地区管理组合式函数
 */
export function useRegion() {
  // 当前地区
  const currentRegion = ref('US')
  
  // 可用地区列表
  const availableRegions = ref<CountryInfo[]>(SUPPORTED_COUNTRIES)
  
  // 当前地区信息
  const currentRegionInfo = computed(() => {
    return availableRegions.value.find(r => r.code === currentRegion.value) || SUPPORTED_COUNTRIES[0]
  })
  
  // 按大洲分组的地区
  const regionsByContinent = computed(() => {
    const grouped: Record<string, CountryInfo[]> = {}
    
    CONTINENTS.forEach(continent => {
      grouped[continent.code] = availableRegions.value.filter(
        region => region.continent === continent.code
      )
    })
    
    return grouped
  })
  
  // 检测用户地区
  const detectUserRegion = async (): Promise<string> => {
    try {
      // 尝试通过IP地址检测
      const response = await fetch('https://ipapi.co/json/')
      if (response.ok) {
        const data = await response.json()
        const countryCode = data.country_code
        
        if (availableRegions.value.find(r => r.code === countryCode)) {
          return countryCode
        }
      }
    } catch (error) {
      console.warn('IP地址检测失败:', error)
    }
    
    // 尝试通过浏览器语言检测
    try {
      const browserLang = navigator.language || navigator.languages[0]
      const langCode = browserLang.split('-')[0]
      const regionCode = browserLang.split('-')[1]
      
      if (regionCode && availableRegions.value.find(r => r.code === regionCode.toUpperCase())) {
        return regionCode.toUpperCase()
      }
      
      // 根据语言推测地区
      const regionByLang = availableRegions.value.find(r => 
        r.languages.includes(langCode)
      )
      
      if (regionByLang) {
        return regionByLang.code
      }
    } catch (error) {
      console.warn('浏览器语言检测失败:', error)
    }
    
    // 默认返回美国
    return 'US'
  }
  
  // 切换地区
  const switchRegion = async (regionCode: string) => {
    try {
      const region = availableRegions.value.find(r => r.code === regionCode)
      if (!region) {
        throw new Error(`不支持的地区: ${regionCode}`)
      }
      
      currentRegion.value = regionCode
      
      // 保存到本地存储
      localStorage.setItem('preferred-region', regionCode)
      
      // 更新用户地区偏好
      await updateUserRegionPreference(regionCode)
      
      return true
    } catch (error) {
      console.error('切换地区失败:', error)
      return false
    }
  }
  
  // 根据地区获取推荐货币
  const getRegionCurrency = (regionCode: string): string => {
    const region = availableRegions.value.find(r => r.code === regionCode)
    return region?.currency || 'USD'
  }
  
  // 根据地区获取推荐语言
  const getRegionLanguages = (regionCode: string): string[] => {
    const region = availableRegions.value.find(r => r.code === regionCode)
    return region?.languages || ['en']
  }
  
  // 获取地区时区
  const getRegionTimezones = (regionCode: string): string[] => {
    const region = availableRegions.value.find(r => r.code === regionCode)
    return region?.timezones || ['UTC+0']
  }
  
  // 初始化地区
  const initRegion = async () => {
    // 优先级: URL参数 > 本地存储 > 用户设置 > 自动检测 > 默认美国
    const urlParams = new URLSearchParams(window.location.search)
    const urlRegion = urlParams.get('region')
    const storedRegion = localStorage.getItem('preferred-region')
    
    if (urlRegion && availableRegions.value.find(r => r.code === urlRegion.toUpperCase())) {
      currentRegion.value = urlRegion.toUpperCase()
    } else if (storedRegion && availableRegions.value.find(r => r.code === storedRegion)) {
      currentRegion.value = storedRegion
    } else {
      const detectedRegion = await detectUserRegion()
      currentRegion.value = detectedRegion
    }
  }
  
  // 搜索地区
  const searchRegions = (query: string): CountryInfo[] => {
    if (!query) return availableRegions.value
    
    const lowerQuery = query.toLowerCase()
    return availableRegions.value.filter(region =>
      region.code.toLowerCase().includes(lowerQuery) ||
      region.name.toLowerCase().includes(lowerQuery) ||
      region.nativeName.toLowerCase().includes(lowerQuery)
    )
  }
  
  return {
    currentRegion: readonly(currentRegion),
    currentRegionInfo,
    availableRegions: readonly(availableRegions),
    regionsByContinent,
    switchRegion,
    getRegionCurrency,
    getRegionLanguages,
    getRegionTimezones,
    initRegion,
    detectUserRegion,
    searchRegions
  }
}

/**
 * 更新用户地区偏好
 */
async function updateUserRegionPreference(regionCode: string) {
  try {
    const response = await fetch('/api/users/region-preference', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('access_token')}`
      },
      body: JSON.stringify({ preferredRegion: regionCode })
    })
    
    if (!response.ok) {
      throw new Error('更新地区偏好失败')
    }
  } catch (error) {
    console.warn('更新用户地区偏好失败:', error)
  }
}

/**
 * 地区API类
 */
export class RegionAPI {
  private static readonly BASE_URL = '/api/regions'
  
  static async getRegions() {
    const response = await fetch(`${this.BASE_URL}`)
    if (!response.ok) {
      throw new Error('获取地区列表失败')
    }
    return response.json()
  }
  
  static async getRegionInfo(regionCode: string) {
    const response = await fetch(`${this.BASE_URL}/${regionCode}`)
    if (!response.ok) {
      throw new Error('获取地区信息失败')
    }
    return response.json()
  }
  
  static async detectUserLocation() {
    const response = await fetch(`${this.BASE_URL}/detect`)
    if (!response.ok) {
      throw new Error('检测用户位置失败')
    }
    return response.json()
  }
}