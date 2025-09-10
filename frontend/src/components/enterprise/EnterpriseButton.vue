<template>
  <button
    :type="type"
    :disabled="disabled"
    class="inline-flex items-center justify-center font-semibold rounded-lg transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-offset-2"
    :class="[
      sizeClasses,
      variantClasses,
      disabled ? 'opacity-50 cursor-not-allowed' : 'transform hover:scale-105',
      fullWidth ? 'w-full' : ''
    ]"
  >
    <svg 
      v-if="loading" 
      class="animate-spin -ml-1 mr-2 h-4 w-4" 
      fill="none" 
      viewBox="0 0 24 24"
    >
      <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
      <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
    </svg>
    
    <svg 
      v-else-if="iconPath" 
      class="w-4 h-4"
      :class="{ 'mr-2': $slots.default }"
      fill="none" 
      stroke="currentColor" 
      viewBox="0 0 24 24"
    >
      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="iconPath"></path>
    </svg>
    
    <slot />
  </button>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  variant?: 'primary' | 'secondary' | 'outline' | 'ghost' | 'commerce'
  size?: 'sm' | 'md' | 'lg'
  type?: 'button' | 'submit' | 'reset'
  disabled?: boolean
  loading?: boolean
  fullWidth?: boolean
  iconPath?: string
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'primary',
  size: 'md',
  type: 'button',
  disabled: false,
  loading: false,
  fullWidth: false
})

const sizeClasses = computed(() => {
  const sizes = {
    sm: 'px-4 py-2 text-sm',
    md: 'px-6 py-3 text-base',
    lg: 'px-8 py-4 text-lg'
  }
  return sizes[props.size]
})

const variantClasses = computed(() => {
  const variants = {
    primary: 'bg-primary-600 hover:bg-primary-700 text-white shadow-button hover:shadow-button-hover focus:ring-primary-500',
    commerce: 'bg-commerce-500 hover:bg-commerce-600 text-white shadow-button hover:shadow-button-hover focus:ring-commerce-500',
    secondary: 'bg-brand-600 hover:bg-brand-700 text-white shadow-button hover:shadow-button-hover focus:ring-brand-500',
    outline: 'border-2 border-gray-300 hover:border-primary-500 hover:bg-primary-50 text-brand-700 focus:ring-primary-500',
    ghost: 'text-brand-700 hover:bg-gray-100 focus:ring-gray-500'
  }
  return variants[props.variant]
})
</script>