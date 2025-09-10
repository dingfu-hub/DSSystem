<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 联系我们横幅 -->
    <div class="bg-white shadow-sm">
      <div class="container mx-auto px-4 py-12">
        <h1 class="text-4xl font-bold text-gray-900 text-center">{{ t('pages.contact.title') }}</h1>
        <p class="mt-4 text-xl text-gray-600 text-center max-w-3xl mx-auto">
          {{ t('pages.contact.subtitle') }}
        </p>
      </div>
    </div>

    <!-- 联系表单 -->
    <div class="container mx-auto px-4 py-12">
      <div class="max-w-2xl mx-auto">
        <div class="bg-white rounded-lg shadow-sm p-8">
          <form @submit.prevent="submitForm">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label for="firstName" class="block text-sm font-medium text-gray-700 mb-2">
                  {{ t('form.firstName') }}
                </label>
                <input
                  id="firstName"
                  type="text"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                  required
                />
              </div>
              
              <div>
                <label for="lastName" class="block text-sm font-medium text-gray-700 mb-2">
                  {{ t('form.lastName') }}
                </label>
                <input
                  id="lastName"
                  type="text"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                  required
                />
              </div>
            </div>

            <div class="mt-6">
              <label for="email" class="block text-sm font-medium text-gray-700 mb-2">
                {{ t('form.email') }}
              </label>
              <input
                id="email"
                type="email"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                required
              />
            </div>

            <div class="mt-6">
              <label for="message" class="block text-sm font-medium text-gray-700 mb-2">
                {{ t('form.message') }}
              </label>
              <textarea
                id="message"
                rows="6"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                required
              ></textarea>
            </div>

            <div class="mt-8">
              <button
                type="submit"
                class="w-full px-6 py-3 bg-primary-600 text-white font-medium rounded-lg hover:bg-primary-700 transition-colors"
              >
                {{ t('form.submit') }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

// 设置页面标题
document.title = `${t('pages.contact.title')} - ${t('common.siteName')}`

const submitForm = () => {
  // 处理表单提交
  console.log('Contact form submitted')
}
</script>