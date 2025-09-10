/**
 * 日期格式化工具函数
 */

/**
 * 格式化日期
 * @param date 日期对象、时间戳或日期字符串
 * @param format 格式化模板
 * @returns 格式化后的日期字符串
 */
export function formatDate(
  date: Date | string | number,
  format: string = 'YYYY-MM-DD HH:mm:ss'
): string {
  const d = new Date(date)
  
  if (isNaN(d.getTime())) {
    return '无效日期'
  }

  const year = d.getFullYear()
  const month = d.getMonth() + 1
  const day = d.getDate()
  const hours = d.getHours()
  const minutes = d.getMinutes()
  const seconds = d.getSeconds()
  const milliseconds = d.getMilliseconds()

  const formatMap: Record<string, string> = {
    'YYYY': year.toString(),
    'YY': year.toString().slice(-2),
    'MM': month.toString().padStart(2, '0'),
    'M': month.toString(),
    'DD': day.toString().padStart(2, '0'),
    'D': day.toString(),
    'HH': hours.toString().padStart(2, '0'),
    'H': hours.toString(),
    'mm': minutes.toString().padStart(2, '0'),
    'm': minutes.toString(),
    'ss': seconds.toString().padStart(2, '0'),
    's': seconds.toString(),
    'SSS': milliseconds.toString().padStart(3, '0')
  }

  let result = format
  Object.keys(formatMap).forEach(key => {
    result = result.replace(new RegExp(key, 'g'), formatMap[key])
  })

  return result
}

/**
 * 格式化相对时间（多久前）
 * @param date 日期对象、时间戳或日期字符串
 * @returns 相对时间字符串
 */
export function formatRelativeTime(date: Date | string | number): string {
  const d = new Date(date)
  const now = new Date()
  const diffMs = now.getTime() - d.getTime()
  const diffSeconds = Math.floor(diffMs / 1000)
  const diffMinutes = Math.floor(diffSeconds / 60)
  const diffHours = Math.floor(diffMinutes / 60)
  const diffDays = Math.floor(diffHours / 24)
  const diffWeeks = Math.floor(diffDays / 7)
  const diffMonths = Math.floor(diffDays / 30)
  const diffYears = Math.floor(diffDays / 365)

  if (diffSeconds < 60) {
    return '刚刚'
  } else if (diffMinutes < 60) {
    return `${diffMinutes}分钟前`
  } else if (diffHours < 24) {
    return `${diffHours}小时前`
  } else if (diffDays < 7) {
    return `${diffDays}天前`
  } else if (diffWeeks < 4) {
    return `${diffWeeks}周前`
  } else if (diffMonths < 12) {
    return `${diffMonths}个月前`
  } else {
    return `${diffYears}年前`
  }
}

/**
 * 格式化时间段
 * @param startDate 开始日期
 * @param endDate 结束日期
 * @returns 时间段字符串
 */
export function formatDateRange(
  startDate: Date | string | number,
  endDate: Date | string | number
): string {
  const start = formatDate(startDate, 'YYYY-MM-DD')
  const end = formatDate(endDate, 'YYYY-MM-DD')
  
  if (start === end) {
    return start
  }
  
  return `${start} 至 ${end}`
}

/**
 * 获取日期的开始时间（00:00:00）
 * @param date 日期
 * @returns 开始时间的Date对象
 */
export function getStartOfDay(date: Date | string | number): Date {
  const d = new Date(date)
  d.setHours(0, 0, 0, 0)
  return d
}

/**
 * 获取日期的结束时间（23:59:59）
 * @param date 日期
 * @returns 结束时间的Date对象
 */
export function getEndOfDay(date: Date | string | number): Date {
  const d = new Date(date)
  d.setHours(23, 59, 59, 999)
  return d
}

/**
 * 获取本周开始日期（周一）
 * @param date 参考日期
 * @returns 本周开始日期
 */
export function getStartOfWeek(date: Date | string | number = new Date()): Date {
  const d = new Date(date)
  const day = d.getDay()
  const diff = d.getDate() - day + (day === 0 ? -6 : 1) // 调整为周一开始
  return new Date(d.setDate(diff))
}

/**
 * 获取本周结束日期（周日）
 * @param date 参考日期
 * @returns 本周结束日期
 */
export function getEndOfWeek(date: Date | string | number = new Date()): Date {
  const startOfWeek = getStartOfWeek(date)
  const endOfWeek = new Date(startOfWeek)
  endOfWeek.setDate(startOfWeek.getDate() + 6)
  return getEndOfDay(endOfWeek)
}

/**
 * 获取本月开始日期
 * @param date 参考日期
 * @returns 本月开始日期
 */
export function getStartOfMonth(date: Date | string | number = new Date()): Date {
  const d = new Date(date)
  return new Date(d.getFullYear(), d.getMonth(), 1)
}

/**
 * 获取本月结束日期
 * @param date 参考日期
 * @returns 本月结束日期
 */
export function getEndOfMonth(date: Date | string | number = new Date()): Date {
  const d = new Date(date)
  return new Date(d.getFullYear(), d.getMonth() + 1, 0, 23, 59, 59, 999)
}

/**
 * 获取本年开始日期
 * @param date 参考日期
 * @returns 本年开始日期
 */
export function getStartOfYear(date: Date | string | number = new Date()): Date {
  const d = new Date(date)
  return new Date(d.getFullYear(), 0, 1)
}

/**
 * 获取本年结束日期
 * @param date 参考日期
 * @returns 本年结束日期
 */
export function getEndOfYear(date: Date | string | number = new Date()): Date {
  const d = new Date(date)
  return new Date(d.getFullYear(), 11, 31, 23, 59, 59, 999)
}

/**
 * 计算两个日期之间的天数差
 * @param date1 日期1
 * @param date2 日期2
 * @returns 天数差
 */
export function getDaysDifference(
  date1: Date | string | number,
  date2: Date | string | number
): number {
  const d1 = new Date(date1)
  const d2 = new Date(date2)
  const diffTime = Math.abs(d2.getTime() - d1.getTime())
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24))
}

/**
 * 判断是否为今天
 * @param date 日期
 * @returns 是否为今天
 */
export function isToday(date: Date | string | number): boolean {
  const d = new Date(date)
  const today = new Date()
  return d.toDateString() === today.toDateString()
}

/**
 * 判断是否为昨天
 * @param date 日期
 * @returns 是否为昨天
 */
export function isYesterday(date: Date | string | number): boolean {
  const d = new Date(date)
  const yesterday = new Date()
  yesterday.setDate(yesterday.getDate() - 1)
  return d.toDateString() === yesterday.toDateString()
}

/**
 * 判断是否为本周
 * @param date 日期
 * @returns 是否为本周
 */
export function isThisWeek(date: Date | string | number): boolean {
  const d = new Date(date)
  const startOfWeek = getStartOfWeek()
  const endOfWeek = getEndOfWeek()
  return d >= startOfWeek && d <= endOfWeek
}

/**
 * 判断是否为本月
 * @param date 日期
 * @returns 是否为本月
 */
export function isThisMonth(date: Date | string | number): boolean {
  const d = new Date(date)
  const now = new Date()
  return d.getFullYear() === now.getFullYear() && d.getMonth() === now.getMonth()
}

/**
 * 判断是否为本年
 * @param date 日期
 * @returns 是否为本年
 */
export function isThisYear(date: Date | string | number): boolean {
  const d = new Date(date)
  const now = new Date()
  return d.getFullYear() === now.getFullYear()
}

/**
 * 添加天数
 * @param date 日期
 * @param days 要添加的天数
 * @returns 新的日期
 */
export function addDays(date: Date | string | number, days: number): Date {
  const d = new Date(date)
  d.setDate(d.getDate() + days)
  return d
}

/**
 * 添加月份
 * @param date 日期
 * @param months 要添加的月数
 * @returns 新的日期
 */
export function addMonths(date: Date | string | number, months: number): Date {
  const d = new Date(date)
  d.setMonth(d.getMonth() + months)
  return d
}

/**
 * 添加年份
 * @param date 日期
 * @param years 要添加的年数
 * @returns 新的日期
 */
export function addYears(date: Date | string | number, years: number): Date {
  const d = new Date(date)
  d.setFullYear(d.getFullYear() + years)
  return d
}

/**
 * 获取指定月份的天数
 * @param year 年份
 * @param month 月份（1-12）
 * @returns 天数
 */
export function getDaysInMonth(year: number, month: number): number {
  return new Date(year, month, 0).getDate()
}

/**
 * 获取日期所在季度
 * @param date 日期
 * @returns 季度（1-4）
 */
export function getQuarter(date: Date | string | number): number {
  const d = new Date(date)
  return Math.floor(d.getMonth() / 3) + 1
}

/**
 * 判断是否为闰年
 * @param year 年份
 * @returns 是否为闰年
 */
export function isLeapYear(year: number): boolean {
  return (year % 4 === 0 && year % 100 !== 0) || year % 400 === 0
}

/**
 * 格式化时间段长度
 * @param milliseconds 毫秒数
 * @returns 格式化后的时间段字符串
 */
export function formatDuration(milliseconds: number): string {
  const seconds = Math.floor(milliseconds / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)

  if (days > 0) {
    return `${days}天${hours % 24}小时`
  } else if (hours > 0) {
    return `${hours}小时${minutes % 60}分钟`
  } else if (minutes > 0) {
    return `${minutes}分钟${seconds % 60}秒`
  } else {
    return `${seconds}秒`
  }
}