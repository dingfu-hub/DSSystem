import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Product, Category, Brand, ProductSearchCriteria } from '../api/product'
import { productApi } from '../api/product'
import { useToast } from '../composables/useToast'

export const useProductStore = defineStore('product', () => {
  // 状态
  const products = ref<Product[]>([])
  const categories = ref<Category[]>([])
  const brands = ref<Brand[]>([])
  const currentProduct = ref<Product | null>(null)
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  
  // 分页状态
  const currentPage = ref(0)
  const pageSize = ref(20)
  const totalElements = ref(0)
  const totalPages = ref(0)
  
  // 搜索状态
  const searchKeyword = ref('')
  const searchCriteria = ref<ProductSearchCriteria>({})
  
  // 计算属性
  const featuredProducts = computed(() => 
    products.value.filter(product => product.isFeatured)
  )
  
  const inStockProducts = computed(() => 
    products.value.filter(product => product.stockQuantity > 0)
  )
  
  const outOfStockProducts = computed(() => 
    products.value.filter(product => product.stockQuantity === 0)
  )
  
  const lowStockProducts = computed(() => 
    products.value.filter(product => 
      product.stockQuantity > 0 && 
      product.stockQuantity <= (product.lowStockThreshold || 10)
    )
  )
  
  const publishedProducts = computed(() => 
    products.value.filter(product => product.status === 'PUBLISHED')
  )
  
  const draftProducts = computed(() => 
    products.value.filter(product => product.status === 'DRAFT')
  )

  // 获取通知组件
  const { showSuccess, showError } = useToast()

  // Actions
  /**
   * 获取产品列表
   */
  const fetchProducts = async (page: number = 0, size: number = 20, sort?: string) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await productApi.getProducts({
        page,
        size,
        sort
      })
      
      if (response.data.success) {
        products.value = response.data.data.content
        currentPage.value = response.data.data.page
        pageSize.value = response.data.data.size
        totalElements.value = response.data.data.totalElements
        totalPages.value = response.data.data.totalPages
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '获取产品列表失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 搜索产品
   */
  const searchProducts = async (keyword: string, page: number = 0, size: number = 20) => {
    if (!keyword.trim()) {
      await fetchProducts(page, size)
      return
    }

    isLoading.value = true
    error.value = null
    searchKeyword.value = keyword

    try {
      const response = await productApi.searchProducts(keyword, {
        page,
        size
      })
      
      if (response.data.success) {
        products.value = response.data.data.content
        currentPage.value = response.data.data.page
        pageSize.value = response.data.data.size
        totalElements.value = response.data.data.totalElements
        totalPages.value = response.data.data.totalPages
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '搜索产品失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 高级搜索产品
   */
  const advancedSearch = async (criteria: ProductSearchCriteria, page: number = 0, size: number = 20) => {
    isLoading.value = true
    error.value = null
    searchCriteria.value = { ...criteria }

    try {
      const response = await productApi.advancedSearch(criteria, {
        page,
        size
      })
      
      if (response.data.success) {
        products.value = response.data.data.content
        currentPage.value = response.data.data.page
        pageSize.value = response.data.data.size
        totalElements.value = response.data.data.totalElements
        totalPages.value = response.data.data.totalPages
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '高级搜索产品失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取产品详情
   */
  const fetchProduct = async (id: number) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await productApi.getProduct(id)
      
      if (response.data.success) {
        currentProduct.value = response.data.data
        // 如果产品列表中已存在该产品，则更新它
        const index = products.value.findIndex(p => p.id === id)
        if (index !== -1) {
          products.value[index] = response.data.data
        }
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '获取产品详情失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 创建产品
   */
  const createProduct = async (productData: Partial<Product>) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await productApi.createProduct(productData)
      
      if (response.data.success) {
        const newProduct = response.data.data
        products.value.unshift(newProduct)
        showSuccess('产品创建成功')
        return newProduct
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '产品创建失败'
      error.value = errorMessage
      showError(errorMessage)
      return null
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 更新产品
   */
  const updateProduct = async (id: number, productData: Partial<Product>) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await productApi.updateProduct(id, productData)
      
      if (response.data.success) {
        const updatedProduct = response.data.data
        currentProduct.value = updatedProduct
        
        // 更新产品列表中的产品
        const index = products.value.findIndex(p => p.id === id)
        if (index !== -1) {
          products.value[index] = updatedProduct
        }
        
        showSuccess('产品更新成功')
        return updatedProduct
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '产品更新失败'
      error.value = errorMessage
      showError(errorMessage)
      return null
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 删除产品
   */
  const deleteProduct = async (id: number) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await productApi.deleteProduct(id)
      
      if (response.data.success) {
        // 从产品列表中移除
        products.value = products.value.filter(p => p.id !== id)
        
        // 如果当前产品是被删除的产品，则清空
        if (currentProduct.value?.id === id) {
          currentProduct.value = null
        }
        
        showSuccess('产品删除成功')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '产品删除失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取分类列表
   */
  const fetchCategories = async () => {
    isLoading.value = true
    error.value = null

    try {
      // 这里应该调用分类相关的API，暂时模拟数据
      const mockCategories: Category[] = [
        { id: 1, name: '男装', description: '男士服装', level: 1, sortOrder: 1, isActive: true, productCount: 100 },
        { id: 2, name: '女装', description: '女士服装', level: 1, sortOrder: 2, isActive: true, productCount: 120 },
        { id: 3, name: '童装', description: '儿童服装', level: 1, sortOrder: 3, isActive: true, productCount: 80 },
        { id: 4, name: '鞋靴', description: '各类鞋靴', level: 1, sortOrder: 4, isActive: true, productCount: 60 },
        { id: 5, name: '配饰', description: '各类配饰', level: 1, sortOrder: 5, isActive: true, productCount: 40 }
      ]
      
      categories.value = mockCategories
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '获取分类列表失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取品牌列表
   */
  const fetchBrands = async () => {
    isLoading.value = true
    error.value = null

    try {
      // 这里应该调用品牌相关的API，暂时模拟数据
      const mockBrands: Brand[] = [
        { id: 1, name: 'Nike', description: '耐克', status: 'ACTIVE', isFeatured: true, productCount: 50 },
        { id: 2, name: 'Adidas', description: '阿迪达斯', status: 'ACTIVE', isFeatured: true, productCount: 45 },
        { id: 3, name: 'Uniqlo', description: '优衣库', status: 'ACTIVE', isFeatured: true, productCount: 40 },
        { id: 4, name: 'Zara', description: 'Zara', status: 'ACTIVE', isFeatured: false, productCount: 35 },
        { id: 5, name: 'H&M', description: 'H&M', status: 'ACTIVE', isFeatured: false, productCount: 30 }
      ]
      
      brands.value = mockBrands
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '获取品牌列表失败'
      error.value = errorMessage
      showError(errorMessage)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 发布产品
   */
  const publishProduct = async (id: number) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await productApi.publishProduct(id)
      
      if (response.data.success) {
        // 更新产品状态
        const index = products.value.findIndex(p => p.id === id)
        if (index !== -1) {
          products.value[index].status = 'PUBLISHED'
        }
        
        if (currentProduct.value?.id === id) {
          currentProduct.value.status = 'PUBLISHED'
        }
        
        showSuccess('产品发布成功')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '产品发布失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 下架产品
   */
  const unpublishProduct = async (id: number) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await productApi.unpublishProduct(id)
      
      if (response.data.success) {
        // 更新产品状态
        const index = products.value.findIndex(p => p.id === id)
        if (index !== -1) {
          products.value[index].status = 'DRAFT'
        }
        
        if (currentProduct.value?.id === id) {
          currentProduct.value.status = 'DRAFT'
        }
        
        showSuccess('产品下架成功')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '产品下架失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 更新库存
   */
  const updateStock = async (id: number, quantity: number) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await productApi.updateStock(id, quantity)
      
      if (response.data.success) {
        // 更新产品库存
        const index = products.value.findIndex(p => p.id === id)
        if (index !== -1) {
          products.value[index].stockQuantity = quantity
        }
        
        if (currentProduct.value?.id === id) {
          currentProduct.value.stockQuantity = quantity
        }
        
        showSuccess('库存更新成功')
        return true
      } else {
        throw new Error(response.data.message)
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || '库存更新失败'
      error.value = errorMessage
      showError(errorMessage)
      return false
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 清除搜索状态
   */
  const clearSearch = () => {
    searchKeyword.value = ''
    searchCriteria.value = {}
  }

  /**
   * 重置状态
   */
  const reset = () => {
    products.value = []
    categories.value = []
    brands.value = []
    currentProduct.value = null
    isLoading.value = false
    error.value = null
    currentPage.value = 0
    pageSize.value = 20
    totalElements.value = 0
    totalPages.value = 0
    searchKeyword.value = ''
    searchCriteria.value = {}
  }

  return {
    // 状态
    products,
    categories,
    brands,
    currentProduct,
    isLoading,
    error,
    currentPage,
    pageSize,
    totalElements,
    totalPages,
    searchKeyword,
    searchCriteria,
    
    // 计算属性
    featuredProducts,
    inStockProducts,
    outOfStockProducts,
    lowStockProducts,
    publishedProducts,
    draftProducts,
    
    // Actions
    fetchProducts,
    searchProducts,
    advancedSearch,
    fetchProduct,
    createProduct,
    updateProduct,
    deleteProduct,
    fetchCategories,
    fetchBrands,
    publishProduct,
    unpublishProduct,
    updateStock,
    clearSearch,
    reset
  }
})