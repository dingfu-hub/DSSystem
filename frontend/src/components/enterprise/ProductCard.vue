<template>
  <div class="relative group">
    <!-- Product Image -->
    <div class="aspect-square bg-gradient-to-br from-gray-50 to-gray-100 rounded-xl overflow-hidden relative">
      <!-- Image placeholder or real image -->
      <img 
        v-if="product.image" 
        :src="product.image" 
        :alt="product.name"
        class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
      />
      <div v-else class="absolute inset-0 flex items-center justify-center">
        <svg class="w-16 h-16 text-brand-300 group-hover:text-primary-400 transition-colors duration-300" 
             fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"></path>
        </svg>
      </div>
      
      <!-- Hover Actions -->
      <div class="absolute inset-0 bg-black/20 opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-center justify-center">
        <div class="flex gap-2">
          <button 
            @click="$emit('quickView')"
            class="p-2 bg-white rounded-lg shadow-enterprise hover:scale-110 transition-transform duration-200"
            title="快速查看"
          >
            <svg class="w-5 h-5 text-brand-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
            </svg>
          </button>
          <button 
            @click="$emit('toggleWishlist')"
            class="p-2 bg-white rounded-lg shadow-enterprise hover:scale-110 transition-transform duration-200"
            title="添加到收藏夹"
            :class="{ 'text-red-500': product.isInWishlist, 'text-brand-600': !product.isInWishlist }"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
            </svg>
          </button>
        </div>
      </div>
      
      <!-- Badge -->
      <div v-if="product.badge" class="absolute top-3 left-3">
        <span 
          class="px-2 py-1 text-white text-xs font-medium rounded-lg"
          :class="badgeClass"
        >
          {{ product.badge }}
        </span>
      </div>

      <!-- Discount -->
      <div v-if="product.discount" class="absolute top-3 right-3">
        <span class="px-2 py-1 bg-red-500 text-white text-xs font-medium rounded-lg">
          -{{ product.discount }}%
        </span>
      </div>
    </div>
    
    <!-- Product Info -->
    <div class="p-4">
      <div class="mb-2">
        <h3 class="text-base font-semibold text-brand-900 mb-1 group-hover:text-primary-600 transition-colors duration-200 line-clamp-2">
          {{ product.name }}
        </h3>
        <p class="text-sm text-brand-600">{{ product.category }}</p>
      </div>
      
      <!-- Rating -->
      <div class="flex items-center gap-1 mb-3" v-if="showRating">
        <div class="flex">
          <svg v-for="i in 5" :key="i" 
               class="w-4 h-4" 
               :class="i <= product.rating ? 'text-commerce-400' : 'text-gray-300'"
               fill="currentColor" viewBox="0 0 20 20">
            <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z"></path>
          </svg>
        </div>
        <span class="text-sm text-brand-600 ml-1">({{ product.reviews }})</span>
      </div>
      
      <!-- Price & Action -->
      <div class="flex items-center justify-between">
        <div class="flex items-baseline gap-2">
          <span class="text-lg font-bold text-brand-900">￥{{ product.price }}</span>
          <span v-if="product.originalPrice" class="text-sm text-brand-500 line-through">￥{{ product.originalPrice }}</span>
        </div>
        <EnterpriseButton
          @click="$emit('addToCart')"
          variant="primary"
          size="sm"
          :loading="loading"
          icon-path="M3 3h2l.4 2M7 13h10l4-8H5.4m0 0L7 13m0 0l-2.5 5M7 13l2.5 5m6-5v6a2 2 0 11-4 0v-6m-6 0V9a2 2 0 012-2h4a2 2 0 012 2v4.01"
        >
          {{ compact ? '加购' : '加入购物车' }}
        </EnterpriseButton>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import EnterpriseButton from './EnterpriseButton.vue'

interface Product {
  id: number
  name: string
  category: string
  price: number
  originalPrice?: number
  rating: number
  reviews: number
  badge?: string
  discount?: number
  image?: string
  isInWishlist?: boolean
}

interface Props {
  product: Product
  showRating?: boolean
  compact?: boolean
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showRating: true,
  compact: false,
  loading: false
})

const emit = defineEmits<{
  quickView: []
  toggleWishlist: []
  addToCart: []
}>()

const badgeClass = computed(() => {
  if (!props.product.badge) return ''
  
  const badgeClasses = {
    '热销': 'bg-commerce-500',
    '新品': 'bg-primary-500', 
    '限时': 'bg-red-500',
    '推荐': 'bg-green-500'
  }
  
  return badgeClasses[props.product.badge as keyof typeof badgeClasses] || 'bg-gray-500'
})
</script>