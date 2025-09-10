<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 页面标题 -->
    <div class="bg-white shadow-sm border-b">
      <div class="container mx-auto px-4 py-6">
        <h1 class="text-2xl font-bold text-gray-900">{{ t('pages.user.profile.title') }}</h1>
        <p class="mt-1 text-sm text-gray-600">{{ t('pages.user.profile.subtitle') }}</p>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="container mx-auto px-4 py-8">
      <div class="max-w-4xl mx-auto">
        <!-- 标签导航 -->
        <div class="mb-8">
          <nav class="flex space-x-8" aria-label="Tabs">
            <button
              v-for="tab in tabs"
              :key="tab.id"
              @click="activeTab = tab.id"
              :class="[
                'whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm transition-colors',
                activeTab === tab.id
                  ? 'border-primary-500 text-primary-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              ]"
            >
              <i :class="tab.icon" class="mr-2"></i>
              {{ t(tab.label) }}
            </button>
          </nav>
        </div>

        <!-- 标签内容 -->
        <div class="bg-white rounded-lg shadow">
          <!-- 基本信息 -->
          <div v-show="activeTab === 'basic'" class="p-6">
            <div class="flex items-center justify-between mb-6">
              <h2 class="text-lg font-medium text-gray-900">{{ t('pages.user.profile.basicInfo') }}</h2>
              <button
                @click="editMode.basic = !editMode.basic"
                class="inline-flex items-center px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
              >
                <i class="fas fa-edit mr-2"></i>
                {{ editMode.basic ? t('common.cancel') : t('common.edit') }}
              </button>
            </div>

            <form @submit.prevent="saveBasicInfo">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <!-- 头像 -->
                <div class="md:col-span-2">
                  <label class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.avatar') }}
                  </label>
                  <div class="flex items-center space-x-4">
                    <div class="relative">
                      <img
                        :src="userInfo.avatar || '/default-avatar.png'"
                        :alt="userInfo.fullName"
                        class="w-20 h-20 rounded-full object-cover border-4 border-gray-200"
                      />
                      <button
                        v-if="editMode.basic"
                        type="button"
                        @click="uploadAvatar"
                        class="absolute inset-0 flex items-center justify-center bg-black bg-opacity-50 rounded-full text-white hover:bg-opacity-70 transition-opacity"
                      >
                        <i class="fas fa-camera"></i>
                      </button>
                    </div>
                    <div v-if="editMode.basic">
                      <button
                        type="button"
                        @click="uploadAvatar"
                        class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-50"
                      >
                        {{ t('form.changeAvatar') }}
                      </button>
                    </div>
                  </div>
                </div>

                <!-- 用户名 -->
                <div>
                  <label for="username" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.username') }}
                  </label>
                  <input
                    id="username"
                    v-model="userInfo.username"
                    type="text"
                    :disabled="!editMode.basic"
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                    required
                  />
                </div>

                <!-- 邮箱 -->
                <div>
                  <label for="email" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.email') }}
                  </label>
                  <div class="relative">
                    <input
                      id="email"
                      v-model="userInfo.email"
                      type="email"
                      :disabled="!editMode.basic"
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                      required
                    />
                    <span
                      v-if="userInfo.emailVerified"
                      class="absolute right-3 top-2.5 text-green-500"
                      :title="t('form.verified')"
                    >
                      <i class="fas fa-check-circle"></i>
                    </span>
                  </div>
                </div>

                <!-- 名字 -->
                <div>
                  <label for="firstName" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.firstName') }}
                  </label>
                  <input
                    id="firstName"
                    v-model="userInfo.firstName"
                    type="text"
                    :disabled="!editMode.basic"
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                  />
                </div>

                <!-- 姓氏 -->
                <div>
                  <label for="lastName" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.lastName') }}
                  </label>
                  <input
                    id="lastName"
                    v-model="userInfo.lastName"
                    type="text"
                    :disabled="!editMode.basic"
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                  />
                </div>

                <!-- 手机号 -->
                <div>
                  <label for="phone" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.phone') }}
                  </label>
                  <div class="relative">
                    <input
                      id="phone"
                      v-model="userInfo.phone"
                      type="tel"
                      :disabled="!editMode.basic"
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                    />
                    <span
                      v-if="userInfo.phoneVerified"
                      class="absolute right-3 top-2.5 text-green-500"
                      :title="t('form.verified')"
                    >
                      <i class="fas fa-check-circle"></i>
                    </span>
                  </div>
                </div>

                <!-- 性别 -->
                <div>
                  <label for="gender" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.gender') }}
                  </label>
                  <select
                    id="gender"
                    v-model="userInfo.gender"
                    :disabled="!editMode.basic"
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                  >
                    <option value="">{{ t('form.selectGender') }}</option>
                    <option value="MALE">{{ t('form.male') }}</option>
                    <option value="FEMALE">{{ t('form.female') }}</option>
                    <option value="OTHER">{{ t('form.other') }}</option>
                  </select>
                </div>

                <!-- 用户类型 -->
                <div class="md:col-span-2">
                  <label class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.userType') }}
                  </label>
                  <div class="flex space-x-4">
                    <label class="flex items-center">
                      <input
                        v-model="userInfo.userType"
                        type="radio"
                        value="TOC"
                        :disabled="!editMode.basic"
                        class="mr-2 text-primary-600 focus:ring-primary-500"
                      />
                      <span class="text-sm text-gray-700">{{ t('form.personalUser') }}</span>
                    </label>
                    <label class="flex items-center">
                      <input
                        v-model="userInfo.userType"
                        type="radio"
                        value="TOB"
                        :disabled="!editMode.basic"
                        class="mr-2 text-primary-600 focus:ring-primary-500"
                      />
                      <span class="text-sm text-gray-700">{{ t('form.businessUser') }}</span>
                    </label>
                  </div>
                </div>

                <!-- 企业信息（仅ToB用户） -->
                <template v-if="userInfo.userType === 'TOB'">
                  <div class="md:col-span-2">
                    <h3 class="text-md font-medium text-gray-900 mb-4 mt-6 border-t pt-6">
                      {{ t('pages.user.profile.companyInfo') }}
                    </h3>
                  </div>

                  <div>
                    <label for="companyName" class="block text-sm font-medium text-gray-700 mb-2">
                      {{ t('form.companyName') }}
                    </label>
                    <input
                      id="companyName"
                      v-model="userInfo.companyName"
                      type="text"
                      :disabled="!editMode.basic"
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                    />
                  </div>

                  <div>
                    <label for="position" class="block text-sm font-medium text-gray-700 mb-2">
                      {{ t('form.position') }}
                    </label>
                    <input
                      id="position"
                      v-model="userInfo.position"
                      type="text"
                      :disabled="!editMode.basic"
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                    />
                  </div>

                  <div class="md:col-span-2">
                    <label for="companyAddress" class="block text-sm font-medium text-gray-700 mb-2">
                      {{ t('form.companyAddress') }}
                    </label>
                    <textarea
                      id="companyAddress"
                      v-model="userInfo.companyAddress"
                      rows="3"
                      :disabled="!editMode.basic"
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                    ></textarea>
                  </div>

                  <div>
                    <label for="companySize" class="block text-sm font-medium text-gray-700 mb-2">
                      {{ t('form.companySize') }}
                    </label>
                    <select
                      id="companySize"
                      v-model="userInfo.companySize"
                      :disabled="!editMode.basic"
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                    >
                      <option value="">{{ t('form.selectCompanySize') }}</option>
                      <option value="SMALL">{{ t('form.smallCompany') }}</option>
                      <option value="MEDIUM">{{ t('form.mediumCompany') }}</option>
                      <option value="LARGE">{{ t('form.largeCompany') }}</option>
                      <option value="ENTERPRISE">{{ t('form.enterpriseCompany') }}</option>
                    </select>
                  </div>

                  <div>
                    <label for="taxNumber" class="block text-sm font-medium text-gray-700 mb-2">
                      {{ t('form.taxNumber') }}
                    </label>
                    <input
                      id="taxNumber"
                      v-model="userInfo.taxNumber"
                      type="text"
                      :disabled="!editMode.basic"
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                    />
                  </div>
                </template>
              </div>

              <!-- 保存按钮 -->
              <div v-if="editMode.basic" class="mt-6 flex justify-end space-x-3">
                <button
                  type="button"
                  @click="editMode.basic = false"
                  class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-50"
                >
                  {{ t('common.cancel') }}
                </button>
                <button
                  type="submit"
                  class="px-4 py-2 bg-primary-600 text-white text-sm font-medium rounded-md hover:bg-primary-700"
                >
                  {{ t('common.save') }}
                </button>
              </div>
            </form>
          </div>

          <!-- 安全设置 -->
          <div v-show="activeTab === 'security'" class="p-6">
            <h2 class="text-lg font-medium text-gray-900 mb-6">{{ t('pages.user.profile.security') }}</h2>
            
            <div class="space-y-6">
              <!-- 修改密码 -->
              <div class="border-b pb-6">
                <h3 class="text-md font-medium text-gray-900 mb-4">{{ t('pages.user.profile.changePassword') }}</h3>
                <form @submit.prevent="changePassword" class="space-y-4">
                  <div>
                    <label for="currentPassword" class="block text-sm font-medium text-gray-700 mb-2">
                      {{ t('form.currentPassword') }}
                    </label>
                    <input
                      id="currentPassword"
                      v-model="passwordForm.currentPassword"
                      type="password"
                      class="w-full max-w-md px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                      required
                    />
                  </div>
                  <div>
                    <label for="newPassword" class="block text-sm font-medium text-gray-700 mb-2">
                      {{ t('form.newPassword') }}
                    </label>
                    <input
                      id="newPassword"
                      v-model="passwordForm.newPassword"
                      type="password"
                      class="w-full max-w-md px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                      required
                    />
                  </div>
                  <div>
                    <label for="confirmPassword" class="block text-sm font-medium text-gray-700 mb-2">
                      {{ t('form.confirmPassword') }}
                    </label>
                    <input
                      id="confirmPassword"
                      v-model="passwordForm.confirmPassword"
                      type="password"
                      class="w-full max-w-md px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                      required
                    />
                  </div>
                  <button
                    type="submit"
                    class="px-4 py-2 bg-primary-600 text-white text-sm font-medium rounded-md hover:bg-primary-700"
                  >
                    {{ t('pages.user.profile.updatePassword') }}
                  </button>
                </form>
              </div>

              <!-- 二次认证 -->
              <div class="border-b pb-6">
                <div class="flex items-center justify-between">
                  <div>
                    <h3 class="text-md font-medium text-gray-900">{{ t('pages.user.profile.twoFactor') }}</h3>
                    <p class="text-sm text-gray-600 mt-1">{{ t('pages.user.profile.twoFactorDesc') }}</p>
                  </div>
                  <button
                    @click="toggleTwoFactor"
                    :class="[
                      'relative inline-flex h-6 w-11 flex-shrink-0 cursor-pointer rounded-full border-2 border-transparent transition-colors duration-200 ease-in-out focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2',
                      userInfo.twoFactorEnabled ? 'bg-primary-600' : 'bg-gray-200'
                    ]"
                  >
                    <span
                      :class="[
                        'pointer-events-none inline-block h-5 w-5 transform rounded-full bg-white shadow ring-0 transition duration-200 ease-in-out',
                        userInfo.twoFactorEnabled ? 'translate-x-5' : 'translate-x-0'
                      ]"
                    />
                  </button>
                </div>
              </div>

              <!-- 登录历史 -->
              <div>
                <h3 class="text-md font-medium text-gray-900 mb-4">{{ t('pages.user.profile.loginHistory') }}</h3>
                <div class="bg-gray-50 rounded-lg p-4">
                  <div class="space-y-3">
                    <div v-if="userInfo.lastLoginAt" class="flex justify-between text-sm">
                      <span class="text-gray-600">{{ t('pages.user.profile.lastLogin') }}:</span>
                      <span class="font-medium">{{ formatDate(userInfo.lastLoginAt) }}</span>
                    </div>
                    <div v-if="userInfo.lastLoginIp" class="flex justify-between text-sm">
                      <span class="text-gray-600">{{ t('pages.user.profile.lastLoginIp') }}:</span>
                      <span class="font-medium">{{ userInfo.lastLoginIp }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 偏好设置 -->
          <div v-show="activeTab === 'preferences'" class="p-6">
            <div class="flex items-center justify-between mb-6">
              <h2 class="text-lg font-medium text-gray-900">{{ t('pages.user.profile.preferences') }}</h2>
              <button
                @click="editMode.preferences = !editMode.preferences"
                class="inline-flex items-center px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
              >
                <i class="fas fa-edit mr-2"></i>
                {{ editMode.preferences ? t('common.cancel') : t('common.edit') }}
              </button>
            </div>

            <form @submit.prevent="savePreferences">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <!-- 语言偏好 -->
                <div>
                  <label for="preferredLanguage" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.preferredLanguage') }}
                  </label>
                  <select
                    id="preferredLanguage"
                    v-model="userInfo.preferredLanguage"
                    :disabled="!editMode.preferences"
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                  >
                    <option value="en">English</option>
                    <option value="zh">中文</option>
                    <option value="es">Español</option>
                    <option value="fr">Français</option>
                    <option value="de">Deutsch</option>
                    <option value="ja">日本語</option>
                    <option value="ko">한국어</option>
                  </select>
                </div>

                <!-- 货币偏好 -->
                <div>
                  <label for="preferredCurrency" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.preferredCurrency') }}
                  </label>
                  <select
                    id="preferredCurrency"
                    v-model="userInfo.preferredCurrency"
                    :disabled="!editMode.preferences"
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                  >
                    <option value="USD">USD - 美元</option>
                    <option value="EUR">EUR - 欧元</option>
                    <option value="GBP">GBP - 英镑</option>
                    <option value="CNY">CNY - 人民币</option>
                    <option value="JPY">JPY - 日元</option>
                    <option value="KRW">KRW - 韩元</option>
                  </select>
                </div>

                <!-- 时区 -->
                <div>
                  <label for="timezone" class="block text-sm font-medium text-gray-700 mb-2">
                    {{ t('form.timezone') }}
                  </label>
                  <select
                    id="timezone"
                    v-model="userInfo.timezone"
                    :disabled="!editMode.preferences"
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 disabled:bg-gray-50"
                  >
                    <option value="UTC">UTC</option>
                    <option value="Asia/Shanghai">Asia/Shanghai</option>
                    <option value="Asia/Tokyo">Asia/Tokyo</option>
                    <option value="Europe/London">Europe/London</option>
                    <option value="America/New_York">America/New_York</option>
                    <option value="America/Los_Angeles">America/Los_Angeles</option>
                  </select>
                </div>
              </div>

              <!-- 保存按钮 -->
              <div v-if="editMode.preferences" class="mt-6 flex justify-end space-x-3">
                <button
                  type="button"
                  @click="editMode.preferences = false"
                  class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-50"
                >
                  {{ t('common.cancel') }}
                </button>
                <button
                  type="submit"
                  class="px-4 py-2 bg-primary-600 text-white text-sm font-medium rounded-md hover:bg-primary-700"
                >
                  {{ t('common.save') }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useNotification } from '@/composables/useNotification'
import { userApi } from '@/api'
import FormField from '@/components/form/FormField.vue'

const { t } = useI18n()
const { success, error } = useNotification()

// 设置页面标题
document.title = `${t('pages.user.profile.title')} - ${t('common.siteName')}`

// 活动标签
const activeTab = ref('basic')

// 编辑模式
const editMode = reactive({
  basic: false,
  preferences: false
})

// 标签配置
const tabs = [
  { id: 'basic', label: 'pages.user.profile.basicInfo', icon: 'fas fa-user' },
  { id: 'security', label: 'pages.user.profile.security', icon: 'fas fa-shield-alt' },
  { id: 'preferences', label: 'pages.user.profile.preferences', icon: 'fas fa-cog' }
]

// 用户信息
const userInfo = reactive({
  id: 1,
  username: 'john_doe',
  email: 'john@example.com',
  firstName: 'John',
  lastName: 'Doe',
  phone: '+1234567890',
  avatar: '',
  gender: 'MALE',
  userType: 'TOC',
  companyName: '',
  companyAddress: '',
  position: '',
  companySize: '',
  taxNumber: '',
  preferredLanguage: 'en',
  preferredCurrency: 'USD',
  timezone: 'UTC',
  emailVerified: true,
  phoneVerified: false,
  twoFactorEnabled: false,
  lastLoginAt: '2024-01-01T10:00:00',
  lastLoginIp: '192.168.1.1'
})

// 密码表单
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 加载用户信息
onMounted(() => {
  loadUserInfo()
})

const loadUserInfo = async () => {
  try {
    const response = await userApi.getCurrentUser()
    const user = response.data.data
    
    // 更新用户信息
    Object.assign(userInfo, {
      id: user.id,
      username: user.username,
      email: user.email,
      firstName: user.firstName || '',
      lastName: user.lastName || '',
      phone: user.phone || '',
      avatar: user.avatar || '',
      gender: user.gender || '',
      userType: user.userType,
      companyName: user.companyName || '',
      companyAddress: user.companyAddress || '',
      position: user.position || '',
      companySize: user.companySize || '',
      taxNumber: user.taxNumber || '',
      preferredLanguage: user.preferredLanguage,
      preferredCurrency: user.preferredCurrency,
      timezone: user.timezone,
      emailVerified: user.emailVerified,
      phoneVerified: user.phoneVerified,
      twoFactorEnabled: user.twoFactorEnabled,
      lastLoginAt: user.lastLoginAt,
      lastLoginIp: user.lastLoginIp
    })
  } catch (err) {
    console.error('Failed to load user info:', err)
    error('加载失败', '无法获取用户信息')
  }
}

const saveBasicInfo = async () => {
  try {
    const response = await userApi.updateUser(userInfo.id, {
      username: userInfo.username,
      email: userInfo.email,
      firstName: userInfo.firstName,
      lastName: userInfo.lastName,
      phone: userInfo.phone,
      gender: userInfo.gender as any,
      userType: userInfo.userType as any,
      companyName: userInfo.companyName,
      companyAddress: userInfo.companyAddress,
      position: userInfo.position,
      companySize: userInfo.companySize as any,
      taxNumber: userInfo.taxNumber
    })
    
    success('保存成功', '用户信息已更新')
    editMode.basic = false
  } catch (err) {
    console.error('Failed to save basic info:', err)
    error('保存失败', '请稍后重试')
  }
}

const savePreferences = async () => {
  try {
    const response = await userApi.updateUser(userInfo.id, {
      preferredLanguage: userInfo.preferredLanguage,
      preferredCurrency: userInfo.preferredCurrency,
      timezone: userInfo.timezone
    })
    
    success('保存成功', '偏好设置已更新')
    editMode.preferences = false
  } catch (err) {
    console.error('Failed to save preferences:', err)
    error('保存失败', '请稍后重试')
  }
}

const changePassword = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    error('密码不匹配', t('form.passwordMismatch'))
    return
  }

  try {
    await userApi.updatePassword(userInfo.id, {
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword
    })
    
    success('修改成功', '密码已更新')
    
    // 清空表单
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (err) {
    console.error('Failed to change password:', err)
    error('修改失败', '请检查当前密码是否正确')
  }
}

const toggleTwoFactor = async () => {
  try {
    await userApi.updateTwoFactor(userInfo.id, !userInfo.twoFactorEnabled)
    
    userInfo.twoFactorEnabled = !userInfo.twoFactorEnabled
    success('更新成功', `二次认证已${userInfo.twoFactorEnabled ? '启用' : '禁用'}`)
  } catch (err) {
    console.error('Failed to toggle two factor:', err)
    error('更新失败', '请稍后重试')
  }
}

const uploadAvatar = () => {
  // TODO: 实现头像上传
  console.log('Upload avatar...')
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString()
}
</script>