import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Cart, CartItem, AddToCartRequest, UpdateQuantityRequest, SelectItemRequest, BatchSelectRequest } from '../api/cart'
import { cartApi } from '../api/cart'
import { useToast } from '../composables/useToast'
import { useAuthStore } from './authStore'

export const useCartStore = defineStore('cart', () => {
  // 状态
  const cart = ref<Cart | null>(null)
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  const isInitialized = ref(false)
  
  // 获取通知组件和认证store
  const { showSuccess, showError } = useToast()
  const authStore = useAuthStore()

  // 计算属性
  const cartItems = computed(() => cart.value?.items || [])
  
  const totalQuantity = computed(() => 
    cart.value?.totalQuantity || 0
  )
  
  const totalAmount = computed(() => 
    cart.value?.totalAmount || 0
  )
  
  const selectedItems = computed(() => 
    cartItems.value.filter(item => item.isSelected)
  )
  
  const selectedQuantity = computed(() => 
    selectedItems.value.reduce((sum, item) => sum + item.quantity, 0)
  )
  
  const selectedAmount = computed(() => 
    selectedItems.value.reduce((sum, item) => sum + item.totalPrice, 0)
  )
  
  const isEmpty = computed(() => 
    !cartItems.value || cartItems.value.length === 0
  )
  
  const hasSelectedItems = computed(() => 
    selectedItems.value.length > 0
  )
  
  const isCartValid = computed(() => 
    cartItems.value.every(item => item.inStock && !item.priceOutdated)
  )

  // Actions
  /**
   * 初始化购物车
   */
  const initializeCart = async (cartType: 'RETAIL' | 'WHOLESALE' = 'RETAIL') => {
    if (isInitialized.value) return
    
    isLoading.value = true
    error.value = null

    try {
      let response
      if (authStore.isAuthenticated) {
        // 已登录用户获取用户购物车
        response = await cartApi.getUserCart(cartType)
      } else {
        // 游客获取游客购物车
        response = await cartApi.getGuestCart(cartType)
      }
      
      if (response.data.success) {
        cart.value = response.data.data
        isInitialized.value = true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '初始化购物车失败'
      error.value = errorMessage
      console.error('初始化购物车失败:', errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 刷新购物车
   */
  const refreshCart = async () => {
    if (!cart.value) return
    
    isLoading.value = true
    error.value = null

    try {
      const response = await cartApi.getCartById(cart.value.id)
      
      if (response.data.success) {
        cart.value = response.data.data
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '刷新购物车失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 添加商品到购物车
   */
  const addItem = async (request: AddToCartRequest) => {
    isLoading.value = true
    error.value = null

    try {
      let response
      if (authStore.isAuthenticated) {
        // 已登录用户添加商品
        response = await cartApi.addItemToCart(request)
      } else {
        // 游客添加商品
        response = await cartApi.addItemToGuestCart(request)
      }
      
      if (response.data.success) {
        const newItem = response.data.data
        // 更新购物车
        if (cart.value) {
          // 检查商品是否已存在
          const existingItemIndex = cart.value.items.findIndex(
            item => item.productId === newItem.productId
          )
          
          if (existingItemIndex !== -1) {
            // 更新现有项目
            cart.value.items[existingItemIndex] = newItem
          } else {
            // 添加新项目
            cart.value.items.push(newItem)
          }
          
          // 更新购物车统计信息
          await refreshCart()
        } else {
          // 如果没有购物车，重新初始化
          await initializeCart()
        }
        
        showSuccess('商品已添加到购物车')
        return newItem
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '添加商品到购物车失败'
      error.value = errorMessage
      showError(errorMessage)
      return null
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 更新购物车项目数量
   */
  const updateItemQuantity = async (itemId: number, quantity: number) => {
    if (quantity <= 0) {
      await removeItem(itemId)
      return
    }

    isLoading.value = true
    error.value = null

    try {
      const request: UpdateQuantityRequest = { quantity }
      const response = await cartApi.updateCartItemQuantity(itemId, request)
      
      if (response.data.success) {
        const updatedItem = response.data.data
        // 更新购物车中的项目
        if (cart.value) {
          const index = cart.value.items.findIndex(item => item.id === itemId)
          if (index !== -1) {
            cart.value.items[index] = updatedItem
          }
          // 更新购物车统计信息
          await refreshCart()
        }
        
        return updatedItem
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '更新商品数量失败'
      error.value = errorMessage
      showError(errorMessage)
      return null
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 删除购物车项目
   */
  const removeItem = async (itemId: number) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await cartApi.removeCartItem(itemId)
      
      if (response.data.success) {
        // 从购物车中移除项目
        if (cart.value) {
          cart.value.items = cart.value.items.filter(item => item.id !== itemId)
          // 更新购物车统计信息
          await refreshCart()
        }
        
        showSuccess('商品已从购物车移除')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '移除商品失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 批量删除购物车项目
   */
  const removeItems = async (itemIds: number[]) => {
    if (!itemIds.length) return true

    isLoading.value = true
    error.value = null

    try {
      const request = { itemIds }
      const response = await cartApi.removeCartItems(request)
      
      if (response.data.success) {
        // 从购物车中批量移除项目
        if (cart.value) {
          cart.value.items = cart.value.items.filter(
            item => !itemIds.includes(item.id)
          )
          // 更新购物车统计信息
          await refreshCart()
        }
        
        showSuccess('商品已从购物车移除')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '批量移除商品失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 选中/取消选中购物车项目
   */
  const selectItem = async (itemId: number, selected: boolean) => {
    isLoading.value = true
    error.value = null

    try {
      const request: SelectItemRequest = { selected }
      const response = await cartApi.selectCartItem(itemId, request)
      
      if (response.data.success) {
        // 更新购物车中的项目选中状态
        if (cart.value) {
          const item = cart.value.items.find(item => item.id === itemId)
          if (item) {
            item.isSelected = selected
          }
          // 更新购物车统计信息
          await refreshCart()
        }
        
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '更新商品选中状态失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 批量选中/取消选中购物车项目
   */
  const selectItems = async (itemIds: number[], selected: boolean) => {
    if (!itemIds.length) return true

    isLoading.value = true
    error.value = null

    try {
      const request: BatchSelectRequest = { itemIds, selected }
      const response = await cartApi.selectCartItems(request)
      
      if (response.data.success) {
        // 批量更新购物车中的项目选中状态
        if (cart.value) {
          cart.value.items.forEach(item => {
            if (itemIds.includes(item.id)) {
              item.isSelected = selected
            }
          })
          // 更新购物车统计信息
          await refreshCart()
        }
        
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '批量更新商品选中状态失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 全选购物车项目
   */
  const selectAllItems = async () => {
    if (!cart.value) return false

    isLoading.value = true
    error.value = null

    try {
      const response = await cartApi.selectAllCartItems(cart.value.id)
      
      if (response.data.success) {
        // 更新所有项目的选中状态
        if (cart.value) {
          cart.value.items.forEach(item => {
            item.isSelected = true
          })
          // 更新购物车统计信息
          await refreshCart()
        }
        
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '全选商品失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 取消全选购物车项目
   */
  const unselectAllItems = async () => {
    if (!cart.value) return false

    isLoading.value = true
    error.value = null

    try {
      const response = await cartApi.unselectAllCartItems(cart.value.id)
      
      if (response.data.success) {
        // 取消所有项目的选中状态
        if (cart.value) {
          cart.value.items.forEach(item => {
            item.isSelected = false
          })
          // 更新购物车统计信息
          await refreshCart()
        }
        
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '取消全选商品失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 清空购物车
   */
  const clearCart = async () => {
    if (!cart.value) return false

    isLoading.value = true
    error.value = null

    try {
      const response = await cartApi.clearCart(cart.value.id)
      
      if (response.data.success) {
        // 清空购物车
        if (cart.value) {
          cart.value.items = []
          // 更新购物车统计信息
          await refreshCart()
        }
        
        showSuccess('购物车已清空')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '清空购物车失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 应用优惠券
   */
  const applyCoupon = async (couponCode: string) => {
    if (!cart.value) return false

    isLoading.value = true
    error.value = null

    try {
      // 这里应该调用优惠券相关的API
      // 暂时模拟成功
      if (cart.value) {
        cart.value.couponCode = couponCode
        await refreshCart()
      }
      
      showSuccess('优惠券已应用')
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '应用优惠券失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 移除优惠券
   */
  const removeCoupon = async () => {
    if (!cart.value) return false

    isLoading.value = true
    error.value = null

    try {
      // 这里应该调用移除优惠券的API
      // 暂时模拟成功
      if (cart.value) {
        cart.value.couponCode = undefined
        await refreshCart()
      }
      
      showSuccess('优惠券已移除')
      return true
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '移除优惠券失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 验证购物车
   */
  const validateCart = async () => {
    // 这里应该调用购物车验证API
    // 暂时返回模拟结果
    return {
      valid: isCartValid.value,
      issues: [] as any[]
    }
  }

  /**
   * 重置状态
   */
  const reset = () => {
    cart.value = null
    isLoading.value = false
    error.value = null
    isInitialized.value = false
  }

  return {
    // 状态
    cart,
    isLoading,
    error,
    isInitialized,
    
    // 计算属性
    cartItems,
    totalQuantity,
    totalAmount,
    selectedItems,
    selectedQuantity,
    selectedAmount,
    isEmpty,
    hasSelectedItems,
    isCartValid,
    
    // Actions
    initializeCart,
    refreshCart,
    addItem,
    updateItemQuantity,
    removeItem,
    removeItems,
    selectItem,
    selectItems,
    selectAllItems,
    unselectAllItems,
    clearCart,
    applyCoupon,
    removeCoupon,
    validateCart,
    reset
  }
})