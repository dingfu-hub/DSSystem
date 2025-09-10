import api from './index'

// 产品相关接口类型定义
export interface Product {
  id: number
  name: string
  description: string
  shortDescription?: string
  sku: string
  retailPrice: number
  wholesalePrice: number
  costPrice?: number
  currency: string
  stockQuantity: number
  lowStockThreshold?: number
  weight?: number
  dimensions?: string
  status: 'DRAFT' | 'PUBLISHED' | 'DISCONTINUED'
  visibility: 'PUBLIC' | 'PRIVATE' | 'B2B_ONLY' | 'B2C_ONLY'
  isFeatured: boolean
  tags?: string[]
  seoTitle?: string
  seoDescription?: string
  seoKeywords?: string
  viewCount: number
  salesCount: number
  rating?: number
  reviewCount: number
  categoryId?: number
  brandId?: number
  createdAt: string
  updatedAt: string
  category?: Category
  brand?: Brand
  images?: ProductImage[]
}

export interface Category {
  id: number
  name: string
  description?: string
  parentId?: number
  level: number
  sortOrder: number
  isActive: boolean
  productCount: number
}

export interface Brand {
  id: number
  name: string
  description?: string
  logoUrl?: string
  website?: string
  country?: string
  status: 'ACTIVE' | 'INACTIVE'
  isFeatured: boolean
  productCount: number
}

export interface ProductImage {
  id: number
  url: string
  altText?: string
  sortOrder: number
  isPrimary: boolean
}

export interface ProductSearchCriteria {
  keyword?: string
  categoryId?: number
  brandId?: number
  minPrice?: number
  maxPrice?: number
  status?: string
  visibility?: string
  userType?: string
  isFeatured?: boolean
  tags?: string[]
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
  hasNext: boolean
  hasPrevious: boolean
  numberOfElements: number
  empty: boolean
}

export interface ApiResponse<T> {
  success: boolean
  data: T
  message: string
  timestamp: string
}

// 产品API服务
export const productApi = {
  // === 基础CRUD操作 ===
  
  // 获取产品列表
  getProducts: (params: {
    page?: number
    size?: number
    sort?: string
    keyword?: string
    status?: string
    categoryId?: number
    brandId?: number
  } = {}) => {
    return api.get<ApiResponse<PageResponse<Product>>>('/products', { params })
  },

  // 获取产品详情
  getProduct: (id: number, language = 'en') => {
    return api.get<ApiResponse<Product>>(`/products/${id}`, {
      params: { language }
    })
  },

  // 创建产品
  createProduct: (data: Partial<Product>) => {
    return api.post<ApiResponse<Product>>('/products', data)
  },

  // 更新产品
  updateProduct: (id: number, data: Partial<Product>) => {
    return api.put<ApiResponse<Product>>(`/products/${id}`, data)
  },

  // 删除产品
  deleteProduct: (id: number) => {
    return api.delete<ApiResponse<void>>(`/products/${id}`)
  },

  // 批量删除产品
  deleteProducts: (ids: number[]) => {
    return api.delete<ApiResponse<void>>('/products/batch', { data: ids })
  },

  // === 搜索功能 ===
  
  // 搜索产品
  searchProducts: (keyword: string, params: {
    page?: number
    size?: number
    sort?: string
  } = {}) => {
    return api.get<ApiResponse<PageResponse<Product>>>('/products/search', {
      params: { keyword, ...params }
    })
  },

  // 高级搜索
  advancedSearch: (criteria: ProductSearchCriteria, params: {
    page?: number
    size?: number
    sort?: string
  } = {}) => {
    return api.post<ApiResponse<PageResponse<Product>>>('/products/search/advanced', {
      ...criteria,
      ...params
    })
  },

  // === 状态管理 ===
  
  // 发布产品
  publishProduct: (id: number) => {
    return api.put<ApiResponse<void>>(`/products/${id}/publish`)
  },

  // 下架产品
  unpublishProduct: (id: number) => {
    return api.put<ApiResponse<void>>(`/products/${id}/unpublish`)
  },

  // 批量发布
  publishProducts: (ids: number[]) => {
    return api.put<ApiResponse<void>>('/products/batch/publish', ids)
  },

  // 批量下架
  unpublishProducts: (ids: number[]) => {
    return api.put<ApiResponse<void>>('/products/batch/unpublish', ids)
  },

  // === 库存管理 ===
  
  // 更新库存
  updateStock: (id: number, quantity: number) => {
    return api.put<ApiResponse<void>>(`/products/${id}/stock`, { quantity })
  },

  // 批量更新库存
  batchUpdateStock: (updates: { [key: number]: number }) => {
    return api.put<ApiResponse<void>>('/products/stock/batch', updates)
  },

  // 获取低库存产品
  getLowStockProducts: () => {
    return api.get<ApiResponse<Product[]>>('/products/stock/low')
  },

  // 获取缺货产品
  getOutOfStockProducts: () => {
    return api.get<ApiResponse<Product[]>>('/products/stock/out')
  },

  // === 价格管理 ===
  
  // 更新价格
  updatePrice: (id: number, data: {
    retailPrice: number
    wholesalePrice: number
  }) => {
    return api.put<ApiResponse<void>>(`/products/${id}/price`, data)
  },

  // === 特色产品 ===
  
  // 设置特色产品
  setFeatured: (id: number, featured: boolean) => {
    return api.put<ApiResponse<void>>(`/products/${id}/featured`, { featured })
  },

  // 获取特色产品
  getFeaturedProducts: () => {
    return api.get<ApiResponse<Product[]>>('/products/featured')
  },

  // 获取热销产品
  getTopSellingProducts: (limit = 10) => {
    return api.get<ApiResponse<Product[]>>('/products/top-selling', {
      params: { limit }
    })
  },

  // 获取最新产品
  getLatestProducts: (limit = 10) => {
    return api.get<ApiResponse<Product[]>>('/products/latest', {
      params: { limit }
    })
  },

  // === 统计功能 ===
  
  // 获取统计信息
  getStatistics: () => {
    return api.get<ApiResponse<any>>('/products/statistics')
  },

  // === 多语言支持 ===
  
  // 翻译产品
  translateProduct: (id: number, languages: string[]) => {
    return api.put<ApiResponse<void>>(`/products/${id}/translate`, languages)
  }
}

// 分类API服务
export const categoryApi = {
  // 获取分类列表
  getCategories: (params: {
    page?: number
    size?: number
    sort?: string
    parentId?: number
    isActive?: boolean
  } = {}) => {
    return api.get<ApiResponse<PageResponse<Category>>>('/categories', { params })
  },

  // 获取分类树结构
  getCategoryTree: () => {
    return api.get<ApiResponse<Category[]>>('/categories/tree')
  },

  // 获取分类详情
  getCategory: (id: number, language = 'en') => {
    return api.get<ApiResponse<Category>>(`/categories/${id}`, {
      params: { language }
    })
  },

  // 创建分类
  createCategory: (data: Partial<Category>) => {
    return api.post<ApiResponse<Category>>('/categories', data)
  },

  // 更新分类
  updateCategory: (id: number, data: Partial<Category>) => {
    return api.put<ApiResponse<Category>>(`/categories/${id}`, data)
  },

  // 删除分类
  deleteCategory: (id: number) => {
    return api.delete<ApiResponse<void>>(`/categories/${id}`)
  },

  // 激活/停用分类
  toggleStatus: (id: number, isActive: boolean) => {
    const action = isActive ? 'activate' : 'deactivate'
    return api.put<ApiResponse<void>>(`/categories/${id}/${action}`)
  }
}

// 品牌API服务
export const brandApi = {
  // 获取品牌列表
  getBrands: (params: {
    page?: number
    size?: number
    sort?: string
    keyword?: string
    status?: string
    country?: string
    featured?: boolean
  } = {}) => {
    return api.get<ApiResponse<PageResponse<Brand>>>('/brands', { params })
  },

  // 获取品牌详情
  getBrand: (id: number, language = 'en') => {
    return api.get<ApiResponse<Brand>>(`/brands/${id}`, {
      params: { language }
    })
  },

  // 创建品牌
  createBrand: (data: Partial<Brand>) => {
    return api.post<ApiResponse<Brand>>('/brands', data)
  },

  // 更新品牌
  updateBrand: (id: number, data: Partial<Brand>) => {
    return api.put<ApiResponse<Brand>>(`/brands/${id}`, data)
  },

  // 删除品牌
  deleteBrand: (id: number) => {
    return api.delete<ApiResponse<void>>(`/brands/${id}`)
  },

  // 获取特色品牌
  getFeaturedBrands: () => {
    return api.get<ApiResponse<Brand[]>>('/brands/featured')
  },

  // 设置特色品牌
  setFeatured: (id: number, featured: boolean) => {
    return api.put<ApiResponse<void>>(`/brands/${id}/featured`, { featured })
  },

  // 激活/停用品牌
  toggleStatus: (id: number, isActive: boolean) => {
    const action = isActive ? 'activate' : 'deactivate'
    return api.put<ApiResponse<void>>(`/brands/${id}/${action}`)
  }
}

// 产品采集API服务
export const collectionApi = {
  // 采集单个产品
  collectProduct: (url: string) => {
    return api.post<ApiResponse<any>>('/collection/collect', { url })
  },

  // 批量采集
  collectProducts: (data: {
    platform: string
    urls?: string[]
    keyword?: string
    limit?: number
  }) => {
    return api.post<ApiResponse<any>>('/collection/batch', data)
  },

  // 搜索多平台产品
  searchAllPlatforms: (keyword: string, limit = 20) => {
    return api.post<ApiResponse<any>>('/collection/search', {
      keyword,
      limit
    })
  },

  // 获取支持的平台
  getSupportedPlatforms: () => {
    return api.get<ApiResponse<string[]>>('/collection/platforms')
  },

  // 获取采集统计
  getCollectionStatistics: () => {
    return api.get<ApiResponse<any>>('/collection/statistics')
  }
}