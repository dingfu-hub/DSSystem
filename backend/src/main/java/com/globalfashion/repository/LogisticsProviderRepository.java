package com.globalfashion.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.LogisticsProvider;

/**
 * 物流公司仓储接口
 *
 * @author GlobalFashion
 */
@Repository
public interface LogisticsProviderRepository extends JpaRepository<LogisticsProvider, Long> {

    /**
     * 根据代码查找物流公司
     */
    Optional<LogisticsProvider> findByCode(String code);

    /**
     * 检查代码是否存在（排除指定ID）
     */
    boolean existsByCodeAndIdNot(String code, Long id);

    /**
     * 查找启用的物流公司
     */
    List<LogisticsProvider> findByIsActiveTrue();

    /**
     * 查找启用的物流公司（按优先级排序）
     */
    List<LogisticsProvider> findByIsActiveTrueOrderByPriorityAsc();

    /**
     * 按名称模糊查询物流公司
     */
    Page<LogisticsProvider> findByNameContainingIgnoreCase(String name, Pageable pageable);

    /**
     * 按状态分页查询物流公司
     */
    @Query("SELECT p FROM LogisticsProvider p WHERE p.isActive = :isActive ORDER BY p.priority ASC, p.createdAt DESC")
    Page<LogisticsProvider> findByIsActive(@Param("isActive") Boolean isActive, Pageable pageable);

    /**
     * 获取可用的物流公司数量
     */
    long countByIsActiveTrue();

    /**
     * 根据目的地、重量和需求查找推荐物流公司
     */
    @Query("SELECT p FROM LogisticsProvider p WHERE p.isActive = :isActive ORDER BY p.priority ASC LIMIT 5")
    List<LogisticsProvider> findRecommendedProviders(@Param("destination") String destination, 
                                                     @Param("weight") BigDecimal weight, 
                                                     @Param("isActive") boolean isActive);
}
