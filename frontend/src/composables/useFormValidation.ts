import { ref, computed } from 'vue'

export type ValidationRule = {
  required?: boolean
  minLength?: number
  maxLength?: number
  pattern?: RegExp
  email?: boolean
  phone?: boolean
  password?: boolean
  custom?: (value: any) => string | null
}

export type ValidationError = {
  field: string
  message: string
}

export type FormField = {
  value: any
  rules?: ValidationRule
  error?: string
  touched?: boolean
}

export function useFormValidation<T extends Record<string, any>>(initialValues: T) {
  const fields = ref<Record<keyof T, FormField>>({} as Record<keyof T, FormField>)
  const errors = ref<ValidationError[]>([])
  
  // 初始化字段
  Object.keys(initialValues).forEach(key => {
    fields.value[key] = {
      value: initialValues[key],
      touched: false
    }
  })
  
  const isValid = computed(() => errors.value.length === 0)
  
  const hasErrors = computed(() => errors.value.length > 0)
  
  const values = computed(() => {
    const result = {} as T
    Object.keys(fields.value).forEach(key => {
      result[key] = fields.value[key].value
    })
    return result
  })
  
  const validateField = (fieldName: keyof T): string | null => {
    const field = fields.value[fieldName]
    if (!field?.rules) return null
    
    const value = field.value
    const rules = field.rules
    
    // Required validation
    if (rules.required && (!value || (typeof value === 'string' && value.trim() === ''))) {
      return '此字段为必填项'
    }
    
    // Skip other validations if value is empty and not required
    if (!value || (typeof value === 'string' && value.trim() === '')) {
      return null
    }
    
    // String validations
    if (typeof value === 'string') {
      // Min length
      if (rules.minLength && value.length < rules.minLength) {
        return `最少需要${rules.minLength}个字符`
      }
      
      // Max length
      if (rules.maxLength && value.length > rules.maxLength) {
        return `最多允许${rules.maxLength}个字符`
      }
      
      // Email validation
      if (rules.email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
        if (!emailRegex.test(value)) {
          return '请输入有效的邮箱地址'
        }
      }
      
      // Phone validation
      if (rules.phone) {
        const phoneRegex = /^[+]?[1-9]\d{1,14}$/
        if (!phoneRegex.test(value)) {
          return '请输入有效的手机号码'
        }
      }
      
      // Password validation
      if (rules.password) {
        const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d@$!%*?&]{8,}$/
        if (!passwordRegex.test(value)) {
          return '密码必须包含至少一个大写字母、一个小写字母和一个数字，长度至少8位'
        }
      }
      
      // Pattern validation
      if (rules.pattern && !rules.pattern.test(value)) {
        return '格式不正确'
      }
    }
    
    // Custom validation
    if (rules.custom) {
      return rules.custom(value)
    }
    
    return null
  }
  
  const validate = (): boolean => {
    errors.value = []
    
    Object.keys(fields.value).forEach(fieldName => {
      const error = validateField(fieldName as keyof T)
      if (error) {
        fields.value[fieldName].error = error
        errors.value.push({
          field: fieldName,
          message: error
        })
      } else {
        fields.value[fieldName].error = undefined
      }
    })
    
    return isValid.value
  }
  
  const validateSingle = (fieldName: keyof T): boolean => {
    const error = validateField(fieldName)
    if (error) {
      fields.value[fieldName].error = error
      // Update errors array
      const existingErrorIndex = errors.value.findIndex(e => e.field === fieldName)
      if (existingErrorIndex >= 0) {
        errors.value[existingErrorIndex].message = error
      } else {
        errors.value.push({ field: fieldName as string, message: error })
      }
    } else {
      fields.value[fieldName].error = undefined
      // Remove from errors array
      const errorIndex = errors.value.findIndex(e => e.field === fieldName)
      if (errorIndex >= 0) {
        errors.value.splice(errorIndex, 1)
      }
    }
    
    return !error
  }
  
  const touch = (fieldName: keyof T) => {
    fields.value[fieldName].touched = true
  }
  
  const touchAll = () => {
    Object.keys(fields.value).forEach(key => {
      fields.value[key].touched = true
    })
  }
  
  const reset = () => {
    Object.keys(fields.value).forEach(key => {
      fields.value[key] = {
        value: initialValues[key],
        touched: false,
        error: undefined
      }
    })
    errors.value = []
  }
  
  const setFieldValue = (fieldName: keyof T, value: any) => {
    fields.value[fieldName].value = value
  }
  
  const setFieldRules = (fieldName: keyof T, rules: ValidationRule) => {
    fields.value[fieldName].rules = rules
  }
  
  const setFields = (newFields: Partial<Record<keyof T, FormField>>) => {
    Object.keys(newFields).forEach(key => {
      if (fields.value[key]) {
        fields.value[key] = { ...fields.value[key], ...newFields[key] }
      }
    })
  }
  
  return {
    fields: fields.value,
    errors: errors.value,
    values,
    isValid,
    hasErrors,
    validate,
    validateSingle,
    validateField,
    touch,
    touchAll,
    reset,
    setFieldValue,
    setFieldRules,
    setFields
  }
}