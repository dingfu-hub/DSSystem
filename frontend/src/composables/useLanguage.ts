import { ref, computed, readonly } from 'vue'
import { useI18n } from 'vue-i18n'

// 支持的语言列表
export const SUPPORTED_LANGUAGES = [
  { code: 'en', name: 'English', nativeName: 'English', flag: '🇺🇸', rtl: false },
  { code: 'zh', name: 'Chinese', nativeName: '中文', flag: '🇨🇳', rtl: false },
  { code: 'es', name: 'Spanish', nativeName: 'Español', flag: '🇪🇸', rtl: false },
  { code: 'fr', name: 'French', nativeName: 'Français', flag: '🇫🇷', rtl: false },
  { code: 'de', name: 'German', nativeName: 'Deutsch', flag: '🇩🇪', rtl: false },
  { code: 'ja', name: 'Japanese', nativeName: '日本語', flag: '🇯🇵', rtl: false },
  { code: 'ko', name: 'Korean', nativeName: '한국어', flag: '🇰🇷', rtl: false },
  { code: 'pt', name: 'Portuguese', nativeName: 'Português', flag: '🇵🇹', rtl: false },
  { code: 'ru', name: 'Russian', nativeName: 'Русский', flag: '🇷🇺', rtl: false },
  { code: 'ar', name: 'Arabic', nativeName: 'العربية', flag: '🇸🇦', rtl: true },
  { code: 'hi', name: 'Hindi', nativeName: 'हिन्दी', flag: '🇮🇳', rtl: false },
  { code: 'it', name: 'Italian', nativeName: 'Italiano', flag: '🇮🇹', rtl: false },
  { code: 'nl', name: 'Dutch', nativeName: 'Nederlands', flag: '🇳🇱', rtl: false },
  { code: 'sv', name: 'Swedish', nativeName: 'Svenska', flag: '🇸🇪', rtl: false },
  { code: 'pl', name: 'Polish', nativeName: 'Polski', flag: '🇵🇱', rtl: false },
  { code: 'tr', name: 'Turkish', nativeName: 'Türkçe', flag: '🇹🇷', rtl: false }
]

/**
 * 多语言管理组合式函数
 */
export function useLanguage() {
  const { locale, availableLocales } = useI18n()
  
  // 当前语言
  const currentLanguage = ref(locale.value || 'en')
  
  // 获取语言信息
  const getLanguageInfo = (code: string) => {
    return SUPPORTED_LANGUAGES.find(lang => lang.code === code) || SUPPORTED_LANGUAGES[0]
  }
  
  // 当前语言信息
  const currentLanguageInfo = computed(() => getLanguageInfo(currentLanguage.value))
  
  // 切换语言
  const switchLanguage = async (languageCode: string) => {
    try {
      currentLanguage.value = languageCode
      locale.value = languageCode
      
      // 保存到本地存储
      localStorage.setItem('preferred-language', languageCode)
      
      // 更新HTML语言属性
      document.documentElement.lang = languageCode
      
      // 通知服务器用户语言偏好变化
      await updateUserLanguagePreference(languageCode)
      
      return true
    } catch (error) {
      console.error('切换语言失败:', error)
      return false
    }
  }
  
  // 获取浏览器语言
  const getBrowserLanguage = () => {
    const browserLang = navigator.language || navigator.languages[0]
    const langCode = browserLang.split('-')[0]
    return SUPPORTED_LANGUAGES.find(lang => lang.code === langCode)?.code || 'en'
  }
  
  // 初始化语言
  const initLanguage = () => {
    // 优先级: URL参数 > 本地存储 > 用户设置 > 浏览器语言 > 默认英语
    const urlParams = new URLSearchParams(window.location.search)
    const urlLang = urlParams.get('lang')
    const storedLang = localStorage.getItem('preferred-language')
    const browserLang = getBrowserLanguage()
    
    const targetLang = urlLang || storedLang || browserLang || 'en'
    
    if (SUPPORTED_LANGUAGES.find(lang => lang.code === targetLang)) {
      switchLanguage(targetLang)
    }
  }
  
  // 检测文本语言
  const detectTextLanguage = (text: string): string => {
    // 简单的语言检测逻辑
    if (/[\u4e00-\u9fff]/.test(text)) return 'zh'
    if (/[\u3040-\u309f\u30a0-\u30ff]/.test(text)) return 'ja'
    if (/[\uac00-\ud7af]/.test(text)) return 'ko'
    if (/[\u0600-\u06ff]/.test(text)) return 'ar'
    if (/[\u0900-\u097f]/.test(text)) return 'hi'
    return 'en'
  }
  
  // RTL语言检查
  const isRTL = computed(() => {
    return ['ar', 'he', 'fa'].includes(currentLanguage.value)
  })
  
  return {
    currentLanguage: readonly(currentLanguage),
    currentLanguageInfo,
    supportedLanguages: SUPPORTED_LANGUAGES,
    switchLanguage,
    initLanguage,
    detectTextLanguage,
    isRTL,
    getLanguageInfo
  }
}

/**
 * 更新用户语言偏好
 */
async function updateUserLanguagePreference(languageCode: string) {
  try {
    const response = await fetch('/api/users/language-preference', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('access_token')}`
      },
      body: JSON.stringify({ preferredLanguage: languageCode })
    })
    
    if (!response.ok) {
      throw new Error('更新语言偏好失败')
    }
  } catch (error) {
    console.warn('更新用户语言偏好失败:', error)
  }
}

/**
 * 翻译API调用
 */
export class TranslationAPI {
  private static readonly BASE_URL = '/api/translations'
  
  static async translateText(text: string, sourceLanguage: string, targetLanguage: string) {
    const response = await fetch(`${this.BASE_URL}/translate`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: new URLSearchParams({
        text,
        sourceLanguage,
        targetLanguage
      })
    })
    
    if (!response.ok) {
      throw new Error('翻译请求失败')
    }
    
    return response.json()
  }
  
  static async getLocalizedText(entityType: string, entityId: number, fieldName: string, languageCode: string, fallbackLanguage?: string) {
    const params = new URLSearchParams({
      languageCode,
      ...(fallbackLanguage && { fallbackLanguage })
    })
    
    const response = await fetch(`${this.BASE_URL}/text/${entityType}/${entityId}/${fieldName}?${params}`)
    
    if (!response.ok) {
      throw new Error('获取本地化文本失败')
    }
    
    const result = await response.json()
    return result.data
  }
  
  static async getEntityLocalizedData(entityType: string, entityId: number) {
    const response = await fetch(`${this.BASE_URL}/content/${entityType}/${entityId}`)
    
    if (!response.ok) {
      throw new Error('获取实体本地化数据失败')
    }
    
    const result = await response.json()
    return result.data
  }
}

/**
 * 本地化内容缓存
 */
class LocalizationCache {
  private cache = new Map<string, any>()
  private readonly TTL = 5 * 60 * 1000 // 5分钟缓存
  
  private getCacheKey(entityType: string, entityId: number, fieldName: string, languageCode: string) {
    return `${entityType}:${entityId}:${fieldName}:${languageCode}`
  }
  
  get(entityType: string, entityId: number, fieldName: string, languageCode: string) {
    const key = this.getCacheKey(entityType, entityId, fieldName, languageCode)
    const cached = this.cache.get(key)
    
    if (cached && Date.now() - cached.timestamp < this.TTL) {
      return cached.data
    }
    
    return null
  }
  
  set(entityType: string, entityId: number, fieldName: string, languageCode: string, data: any) {
    const key = this.getCacheKey(entityType, entityId, fieldName, languageCode)
    this.cache.set(key, {
      data,
      timestamp: Date.now()
    })
  }
  
  clear() {
    this.cache.clear()
  }
}

export const localizationCache = new LocalizationCache()