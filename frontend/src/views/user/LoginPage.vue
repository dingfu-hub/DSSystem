<template>
  <div class="min-h-screen bg-gradient-to-br from-brand-50 to-primary-50 flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8">
    <div class="max-w-md w-full">
      <!-- Logo & Brand -->
      <div class="text-center mb-8">
        <div class="flex justify-center mb-4">
          <div class="w-16 h-16 bg-gradient-to-br from-primary-600 to-primary-700 rounded-2xl flex items-center justify-center shadow-enterprise-lg">
            <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-4m-5 0H9m0 0H5m4 0v-2a2 2 0 011-1h2a2 2 0 011 1v2m-6 0v-2a2 2 0 012-2h2a2 2 0 012 2v2"></path>
            </svg>
          </div>
        </div>
        <h1 class="text-3xl font-bold text-brand-900 mb-2">GlobalFashion</h1>
        <p class="text-brand-600">全球服装精选平台</p>
      </div>

      <!-- Auth Card -->
      <div class="bg-white rounded-2xl shadow-enterprise-xl p-8">
        <div class="mb-6">
          <h2 class="text-2xl font-bold text-center text-brand-900 mb-2">
            {{ isRegisterMode ? '创建账户' : '欢迎回来' }}
          </h2>
          <p class="text-center text-brand-600">
            {{ isRegisterMode ? '注册您的企业账户' : '登录您的账户' }}
          </p>
        </div>

        <!-- Tab Navigation -->
        <div class="flex bg-gray-100 rounded-lg p-1 mb-6">
          <button
            @click="isRegisterMode = false"
            class="flex-1 py-2 px-4 rounded-md text-sm font-medium transition-all duration-200"
            :class="!isRegisterMode ? 'bg-white text-primary-600 shadow-enterprise' : 'text-brand-600 hover:text-brand-900'"
          >
            登录
          </button>
          <button
            @click="isRegisterMode = true"
            class="flex-1 py-2 px-4 rounded-md text-sm font-medium transition-all duration-200"
            :class="isRegisterMode ? 'bg-white text-primary-600 shadow-enterprise' : 'text-brand-600 hover:text-brand-900'"
          >
            注册
          </button>
        </div>

        <!-- Forms -->
        <form @submit.prevent="handleSubmit" class="space-y-6">
          <!-- Login Form -->
          <div v-if="!isRegisterMode" class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-brand-700 mb-2">邮箱地址</label>
              <input
                v-model="loginForm.identifier"
                type="email"
                placeholder="请输入您的邮箱地址"
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition-colors duration-200"
                :class="loginValidation.fields.identifier?.error ? 'border-red-300 focus:ring-red-500 focus:border-red-500' : ''"
                required
                @blur="handleLoginFieldBlur('identifier')"
              />
              <p v-if="loginValidation.fields.identifier?.error" class="mt-1 text-sm text-red-600">
                {{ loginValidation.fields.identifier.error }}
              </p>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-brand-700 mb-2">密码</label>
              <input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入您的密码"
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition-colors duration-200"
                :class="loginValidation.fields.password?.error ? 'border-red-300 focus:ring-red-500 focus:border-red-500' : ''"
                required
                @blur="handleLoginFieldBlur('password')"
              />
              <p v-if="loginValidation.fields.password?.error" class="mt-1 text-sm text-red-600">
                {{ loginValidation.fields.password.error }}
              </p>
            </div>

            <div class="flex items-center justify-between">
              <label class="flex items-center">
                <input
                  v-model="loginForm.rememberMe"
                  type="checkbox"
                  class="w-4 h-4 text-primary-600 border-gray-300 rounded focus:ring-primary-500"
                />
                <span class="ml-2 text-sm text-brand-600">记住我</span>
              </label>
              <a href="#" class="text-sm text-primary-600 hover:text-primary-500 font-medium">
                忘记密码？
              </a>
            </div>
          </div>

          <!-- Register Form -->
          <div v-else class="space-y-4">
            <!-- Basic Information -->
            <div class="grid grid-cols-2 gap-4">
              <FormField
                v-model="registerForm.firstName"
                :label="t('form.firstName')"
                type="text"
                :placeholder="t('form.firstName')"
                :error="registerValidation.fields.firstName?.error"
                @blur="handleRegisterFieldBlur('firstName')"
                @update:model-value="(value) => handleRegisterFieldChange('firstName', value)"
              />
            
              <FormField
                v-model="registerForm.lastName"
                :label="t('form.lastName')"
                type="text"
                :placeholder="t('form.lastName')"
                :error="registerValidation.fields.lastName?.error"
                @blur="handleRegisterFieldBlur('lastName')"
                @update:model-value="(value) => handleRegisterFieldChange('lastName', value)"
              />
            </div>
          
            <FormField
              v-model="registerForm.username"
              :label="t('form.username')"
              type="text"
              :placeholder="t('form.username')"
              :error="registerValidation.fields.username?.error"
              required
              @blur="handleRegisterFieldBlur('username')"
              @update:model-value="(value) => handleRegisterFieldChange('username', value)"
            />
          
            <FormField
              v-model="registerForm.email"
              :label="t('form.email')"
              type="email"
              :placeholder="t('form.email')"
              :error="registerValidation.fields.email?.error"
              required
              autocomplete="email"
              @blur="handleRegisterFieldBlur('email')"
              @update:model-value="(value) => handleRegisterFieldChange('email', value)"
            />
          
            <FormField
              v-model="registerForm.password"
              :label="t('form.password')"
              type="password"
              :placeholder="t('form.password')"
              :error="registerValidation.fields.password?.error"
              required
              autocomplete="new-password"
              @blur="handleRegisterFieldBlur('password')"
              @update:model-value="(value) => handleRegisterFieldChange('password', value)"
            />
          
            <FormField
              v-model="registerForm.confirmPassword"
              :label="t('form.confirmPassword')"
              type="password"
              :placeholder="t('form.confirmPassword')"
              :error="registerValidation.fields.confirmPassword?.error"
              required
              autocomplete="new-password"
              @blur="handleRegisterFieldBlur('confirmPassword')"
              @update:model-value="(value) => handleRegisterFieldChange('confirmPassword', value)"
            />
          
            <FormField
              v-model="registerForm.phone"
              :label="t('form.phone')"
              type="tel"
              :placeholder="t('form.phone')"
              :error="registerValidation.fields.phone?.error"
              @blur="handleRegisterFieldBlur('phone')"
              @update:model-value="(value) => handleRegisterFieldChange('phone', value)"
            />

            <!-- User Type Selection -->
            <div class="space-y-3">
              <label class="block text-sm font-medium text-gray-700">{{ t('form.userType') }}</label>
              <div class="space-y-2">
                <label class="flex items-center">
                  <input
                    v-model="registerForm.userType"
                    type="radio"
                    value="TOC"
                    class="mr-2 text-primary-600 focus:ring-primary-500"
                    @change="handleRegisterFieldChange('userType', 'TOC')"
                  />
                  <span class="text-sm text-gray-700">
                    {{ t('form.personalUser') }} - {{ t('form.personalUserDesc') }}
                  </span>
                </label>
                <label class="flex items-center">
                  <input
                    v-model="registerForm.userType"
                    type="radio"
                    value="TOB"
                    class="mr-2 text-primary-600 focus:ring-primary-500"
                    @change="handleRegisterFieldChange('userType', 'TOB')"
                  />
                  <span class="text-sm text-gray-700">
                    {{ t('form.businessUser') }} - {{ t('form.businessUserDesc') }}
                  </span>
                </label>
              </div>
            </div>

            <!-- Company Information (ToB Users) -->
            <div v-if="registerForm.userType === 'TOB'" class="space-y-4 p-4 bg-gray-50 rounded-lg">
              <h3 class="text-sm font-medium text-gray-900">{{ t('form.companyInfo') }}</h3>
            
              <FormField
                v-model="registerForm.companyName"
                :label="t('form.companyName')"
                type="text"
                :placeholder="t('form.companyName')"
                :error="registerValidation.fields.companyName?.error"
                required
                @blur="handleRegisterFieldBlur('companyName')"
                @update:model-value="(value) => handleRegisterFieldChange('companyName', value)"
              />
            
              <FormField
                v-model="registerForm.position"
                :label="t('form.position')"
                type="text"
                :placeholder="t('form.position')"
                :error="registerValidation.fields.position?.error"
                @blur="handleRegisterFieldBlur('position')"
                @update:model-value="(value) => handleRegisterFieldChange('position', value)"
              />
            </div>
          </div>

          <!-- Submit Button -->
          <button
            type="submit"
            :disabled="isSubmitting"
            class="w-full flex justify-center items-center py-3 px-4 border border-transparent rounded-lg text-sm font-medium text-white bg-primary-600 hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary-500 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-200 transform hover:scale-105"
          >
            <svg v-if="isSubmitting" class="animate-spin -ml-1 mr-2 h-4 w-4 text-white" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            {{ isSubmitting ? '处理中...' : (isRegisterMode ? '创建账户' : '登录') }}
          </button>
        </form>

        <!-- Alternative Actions -->
        <div class="mt-6">
          <div class="relative">
            <div class="absolute inset-0 flex items-center">
              <div class="w-full border-t border-gray-300"></div>
            </div>
            <div class="relative flex justify-center text-sm">
              <span class="px-2 bg-white text-brand-600">或者</span>
            </div>
          </div>

          <div class="mt-6">
            <p class="text-center text-sm text-brand-600">
              {{ isRegisterMode ? '已有账户？' : '没有账户？' }}
              <button
                @click="toggleMode"
                class="font-medium text-primary-600 hover:text-primary-500 transition-colors duration-200"
              >
                {{ isRegisterMode ? '立即登录' : '立即注册' }}
              </button>
            </p>
          </div>
        </div>
      </div>

      <!-- Footer -->
      <div class="text-center mt-8">
        <p class="text-sm text-brand-500">
          © 2024 GlobalFashion. 保留所有权利。
        </p>
        <div class="mt-2 flex justify-center space-x-4 text-sm">
          <a href="#" class="text-brand-500 hover:text-brand-700 transition-colors">隐私政策</a>
          <a href="#" class="text-brand-500 hover:text-brand-700 transition-colors">服务条款</a>
          <a href="#" class="text-brand-500 hover:text-brand-700 transition-colors">帮助中心</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'

// Reactive state
const isRegisterMode = ref(false)
const isSubmitting = ref(false)

// Form data
const loginForm = reactive({
  identifier: '',
  password: '',
  rememberMe: false
})

const registerForm = reactive({
  firstName: '',
  lastName: '',
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  phone: '',
  userType: 'TOC',
  companyName: '',
  position: ''
})

// Validation states
const loginValidation = reactive({
  fields: {
    identifier: { error: '' },
    password: { error: '' }
  }
})

const registerValidation = reactive({
  fields: {
    firstName: { error: '' },
    lastName: { error: '' },
    username: { error: '' },
    email: { error: '' },
    password: { error: '' },
    confirmPassword: { error: '' },
    phone: { error: '' },
    companyName: { error: '' },
    position: { error: '' }
  }
})

// Methods
const toggleMode = () => {
  isRegisterMode.value = !isRegisterMode.value
  // Clear forms when switching
  Object.keys(loginForm).forEach(key => {
    if (typeof loginForm[key as keyof typeof loginForm] === 'string') {
      ;(loginForm as any)[key] = ''
    } else if (typeof loginForm[key as keyof typeof loginForm] === 'boolean') {
      ;(loginForm as any)[key] = false
    }
  })
  Object.keys(registerForm).forEach(key => {
    if (typeof registerForm[key as keyof typeof registerForm] === 'string') {
      ;(registerForm as any)[key] = key === 'userType' ? 'TOC' : ''
    }
  })
}

const handleSubmit = async () => {
  isSubmitting.value = true
  
  try {
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    if (isRegisterMode.value) {
      console.log('Register:', registerForm)
    } else {
      console.log('Login:', loginForm)
    }
  } catch (error) {
    console.error('Auth error:', error)
  } finally {
    isSubmitting.value = false
  }
}

const handleLoginFieldBlur = (field: string) => {
  // Add validation logic here
  console.log('Login field blur:', field)
}

const handleRegisterFieldBlur = (field: string) => {
  // Add validation logic here
  console.log('Register field blur:', field)
}
</script>