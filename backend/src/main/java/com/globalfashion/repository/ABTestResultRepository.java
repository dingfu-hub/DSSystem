package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.ABTestResult;
import com.globalfashion.entity.ABTestUserGroup;

/**
 * A/B测试结果记录Repository
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface ABTestResultRepository extends JpaRepository<ABTestResult, Long>, JpaSpecificationExecutor<ABTestResult> {

    /**
     * 根据实验ID查找结果
     */
    List<ABTestResult> findByTestId(Long testId);

    /**
     * 根据实验ID和用户ID查找结果
     */
    List<ABTestResult> findByTestIdAndUserId(Long testId, Long userId);

    /**
     * 统计指定实验和行为的记录数
     */
    long countByTestIdAndAction(Long testId, String action);

    /**
     * 根据实验ID和行为查找结果
     */
    List<ABTestResult> findByTestIdAndAction(Long testId, String action);

    /**
     * 统计指定实验、分组和行为的转化数
     */
    @Query("SELECT COUNT(r) FROM ABTestResult r " +
           "JOIN ABTestUserGroup ug ON r.testId = ug.testId AND r.userId = ug.userId " +
           "WHERE r.testId = :testId AND ug.groupType = :groupType AND r.action = :action")
    long countConversionsByTestAndGroup(
            @Param("testId") Long testId,
            @Param("groupType") ABTestUserGroup.GroupType groupType,
            @Param("action") String action);

    /**
     * 查找指定时间范围内的结果
     */
    List<ABTestResult> findByTestIdAndRecordedAtBetween(
            Long testId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 删除指定实验的所有结果
     */
    void deleteByTestId(Long testId);

    /**
     * 获取实验的行为统计
     */
    @Query("SELECT r.action, COUNT(r), AVG(r.value) FROM ABTestResult r " +
           "WHERE r.testId = :testId GROUP BY r.action")
    List<Object[]> getActionStatisticsByTestId(@Param("testId") Long testId);

    /**
     * 获取用户的行为历史
     */
    List<ABTestResult> findByUserIdOrderByRecordedAtDesc(Long userId);
}