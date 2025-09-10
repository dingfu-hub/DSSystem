package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Brand;

/**
 * 品牌数据访问接口
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
    
    /**
     * 根据品牌名称查找品牌
     */
    Optional<Brand> findByName(String name);
    
    /**
     * 根据品牌代码查找品牌
     */
    Optional<Brand> findByCode(String code);
    
    /**
     * 检查品牌名称是否存在（排除指定ID）
     */
    boolean existsByNameAndIdNot(String name, Long id);
    
    /**
     * 检查品牌名称是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 检查品牌代码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 搜索品牌（根据名称或描述）
     */
    Page<Brand> findByNameContainingOrDescriptionContaining(String name, String description, Pageable pageable);
    
    /**
     * 查找已认证的品牌
     */
    Page<Brand> findByIsVerified(boolean isVerified, Pageable pageable);
    
    /**
     * 查找激活的品牌
     */
    List<Brand> findByIsActiveTrue();
    
    /**
     * 查找推荐品牌
     */
    List<Brand> findByIsFeaturedTrueAndIsActiveTrueOrderBySortOrderAsc();
    
    /**
     * 根据排序权重查找品牌
     */
    List<Brand> findByIsActiveTrueOrderBySortOrderAsc();
    
    /**
     * 查找热门品牌（按销量排序）
     */
    @Query("SELECT b FROM Brand b WHERE b.isActive = true ORDER BY b.salesCount DESC")
    List<Brand> findPopularBrands(Pageable pageable);
    
    /**
     * 按产品数量排序查找品牌
     */
    @Query("SELECT b FROM Brand b WHERE b.isActive = true ORDER BY b.productCount DESC")
    List<Brand> findByProductCountDesc(Pageable pageable);
}