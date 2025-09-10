<template>
  <div class="form-field">
    <!-- 标签 -->
    <label
      v-if="label"
      :for="inputId"
      class="block text-sm font-medium text-gray-700 mb-2"
    >
      {{ label }}
      <span v-if="required" class="text-red-500 ml-1">*</span>
    </label>

    <!-- 输入控件 -->
    <div class="relative">
      <!-- 文本输入框 -->
      <input
        v-if="type === 'text' || type === 'email' || type === 'password' || type === 'tel'"
        :id="inputId"
        :type="type"
        :value="modelValue"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="readonly"
        :autocomplete="autocomplete"
        :class="[
          'w-full px-3 py-2 border rounded-lg transition-colors focus:outline-none focus:ring-2',
          {
            'border-gray-300 focus:border-primary-500 focus:ring-primary-500': !hasError,
            'border-red-300 focus:border-red-500 focus:ring-red-500': hasError,
            'bg-gray-50 cursor-not-allowed': disabled,
            'bg-gray-50': readonly
          }
        ]"
        @input="handleInput"
        @blur="handleBlur"
        @focus="handleFocus"
      />

      <!-- 文本域 -->
      <textarea
        v-else-if="type === 'textarea'"
        :id="inputId"
        :value="modelValue"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="readonly"
        :rows="rows || 3"
        :class="[
          'w-full px-3 py-2 border rounded-lg transition-colors focus:outline-none focus:ring-2 resize-vertical',
          {
            'border-gray-300 focus:border-primary-500 focus:ring-primary-500': !hasError,
            'border-red-300 focus:border-red-500 focus:ring-red-500': hasError,
            'bg-gray-50 cursor-not-allowed': disabled,
            'bg-gray-50': readonly
          }
        ]"
        @input="handleInput"
        @blur="handleBlur"
        @focus="handleFocus"
      ></textarea>

      <!-- 选择框 -->
      <select
        v-else-if="type === 'select'"
        :id="inputId"
        :value="modelValue"
        :disabled="disabled"
        :class="[
          'w-full px-3 py-2 border rounded-lg transition-colors focus:outline-none focus:ring-2',
          {
            'border-gray-300 focus:border-primary-500 focus:ring-primary-500': !hasError,
            'border-red-300 focus:border-red-500 focus:ring-red-500': hasError,
            'bg-gray-50 cursor-not-allowed': disabled
          }
        ]"
        @change="handleInput"
        @blur="handleBlur"
        @focus="handleFocus"
      >
        <option v-if="placeholder" value="" disabled>{{ placeholder }}</option>
        <option
          v-for="option in options"
          :key="option.value"
          :value="option.value"
        >
          {{ option.label }}
        </option>
      </select>

      <!-- 验证图标 -->
      <div
        v-if="showValidation && (hasError || isValid)"
        class="absolute inset-y-0 right-0 pr-3 flex items-center pointer-events-none"
      >
        <i
          :class="[
            hasError ? 'fas fa-exclamation-circle text-red-500' : 'fas fa-check-circle text-green-500'
          ]"
        ></i>
      </div>
    </div>

    <!-- 错误消息 -->
    <Transition name="error">
      <div v-if="hasError" class="mt-1 text-sm text-red-600">
        <i class="fas fa-exclamation-triangle mr-1"></i>
        {{ error }}
      </div>
    </Transition>

    <!-- 帮助文本 -->
    <div v-if="helpText && !hasError" class="mt-1 text-sm text-gray-500">
      {{ helpText }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'

interface Option {
  value: string | number
  label: string
}

interface Props {
  modelValue?: any
  label?: string
  type?: 'text' | 'email' | 'password' | 'tel' | 'textarea' | 'select'
  placeholder?: string
  error?: string
  helpText?: string
  required?: boolean
  disabled?: boolean
  readonly?: boolean
  autocomplete?: string
  rows?: number
  options?: Option[]
  showValidation?: boolean
}

interface Emits {
  (e: 'update:modelValue', value: any): void
  (e: 'blur'): void
  (e: 'focus'): void
}

const props = withDefaults(defineProps<Props>(), {
  type: 'text',
  showValidation: true
})

const emit = defineEmits<Emits>()

const inputId = ref(`input-${Math.random().toString(36).substr(2, 9)}`)

const hasError = computed(() => Boolean(props.error))
const isValid = computed(() => props.modelValue && !hasError.value)

const handleInput = (event: Event) => {
  const target = event.target as HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement
  emit('update:modelValue', target.value)
}

const handleBlur = () => {
  emit('blur')
}

const handleFocus = () => {
  emit('focus')
}
</script>

<style scoped>
.error-enter-active,
.error-leave-active {
  transition: all 0.2s ease;
}

.error-enter-from,
.error-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>