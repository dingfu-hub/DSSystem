package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.ABTest;

/**
 * A/B测试实验Repository
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface ABTestRepository extends JpaRepository<ABTest, Long>, JpaSpecificationExecutor<ABTest> {

    /**
     * 根据状态查找实验
     */
    List<ABTest> findByStatus(ABTest.Status status);

    /**
     * 根据状态分页查找实验
     */
    Page<ABTest> findByStatus(ABTest.Status status, Pageable pageable);

    /**
     * 统计指定状态的实验数量
     */
    long countByStatus(ABTest.Status status);

    /**
     * 查找指定时间范围内的活跃实验
     */
    @Query("SELECT a FROM ABTest a WHERE a.status = :status " +
           "AND a.startTime <= :currentTime AND a.endTime >= :currentTime")
    Page<ABTest> findByStatusAndStartTimeBeforeAndEndTimeAfter(
            @Param("status") ABTest.Status status,
            @Param("currentTime") LocalDateTime startTime,
            @Param("currentTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 查找已结束但状态仍为活跃的实验
     */
    @Query("SELECT a FROM ABTest a WHERE a.status = :status AND a.endTime < :currentTime")
    List<ABTest> findByStatusAndEndTimeBefore(
            @Param("status") ABTest.Status status,
            @Param("currentTime") LocalDateTime currentTime);

    /**
     * 根据创建者查找实验
     */
    Page<ABTest> findByCreatorIdOrderByCreatedAtDesc(Long creatorId, Pageable pageable);

    /**
     * 查找指定类型的实验
     */
    List<ABTest> findByExperimentType(String experimentType);

    /**
     * 根据名称模糊查询
     */
    Page<ABTest> findByNameContainingIgnoreCase(String name, Pageable pageable);
}