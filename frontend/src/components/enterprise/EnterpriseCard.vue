<template>
  <div 
    class="group cursor-pointer bg-white rounded-xl border border-gray-200 hover:border-primary-300 hover:shadow-enterprise-lg transition-all duration-300 overflow-hidden"
    :class="[
      size === 'sm' ? 'p-4' : 'p-6',
      variant === 'elevated' ? 'shadow-enterprise' : '',
      interactive ? 'transform hover:-translate-y-1' : ''
    ]"
  >
    <!-- Card Header -->
    <div v-if="$slots.header" class="mb-4">
      <slot name="header" />
    </div>
    
    <!-- Card Content -->
    <div class="flex-1">
      <slot />
    </div>
    
    <!-- Card Footer -->
    <div v-if="$slots.footer" class="mt-4 pt-4 border-t border-gray-100">
      <slot name="footer" />
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  size?: 'sm' | 'md' | 'lg'
  variant?: 'default' | 'elevated'
  interactive?: boolean
}

withDefaults(defineProps<Props>(), {
  size: 'md',
  variant: 'default',
  interactive: true
})
</script>