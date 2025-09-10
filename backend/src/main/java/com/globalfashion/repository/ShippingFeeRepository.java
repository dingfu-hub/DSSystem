package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.ShippingFee;
import com.globalfashion.entity.ShippingFee.RuleType;

/**
 * 运费规则仓储接口
 *
 * @author GlobalFashion
 */
@Repository
public interface ShippingFeeRepository extends JpaRepository<ShippingFee, Long> {

    /**
     * 按物流公司和地区查找运费规则
     */
    Optional<ShippingFee> findByProviderIdAndRegionCodeAndIsActiveTrue(Long providerId, String regionCode);

    /**
     * 按物流公司查找所有启用的运费规则
     */
    List<ShippingFee> findByProviderIdAndIsActiveTrueOrderByPriorityAsc(Long providerId);

    /**
     * 按规则类型查询
     */
    Page<ShippingFee> findByRuleTypeAndIsActiveTrue(RuleType ruleType, Pageable pageable);

    /**
     * 查找物流公司的默认运费规则
     */
    @Query("SELECT sf FROM ShippingFee sf WHERE sf.providerId = :providerId AND sf.regionCode IS NULL AND sf.isActive = true ORDER BY sf.priority ASC LIMIT 1")
    Optional<ShippingFee> findDefaultRuleByProviderId(@Param("providerId") Long providerId);

    /**
     * 按地区名称模糊查询
     */
    Page<ShippingFee> findByRegionNameContainingAndIsActiveTrue(String regionName, Pageable pageable);

    /**
     * 统计物流公司的运费规则数量
     */
    long countByProviderIdAndIsActiveTrue(Long providerId);
}
