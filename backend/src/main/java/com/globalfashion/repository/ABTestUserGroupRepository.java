package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.ABTestUserGroup;

/**
 * A/B测试用户分组Repository
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface ABTestUserGroupRepository extends JpaRepository<ABTestUserGroup, Long>, JpaSpecificationExecutor<ABTestUserGroup> {

    /**
     * 根据实验ID和用户ID查找分组
     */
    Optional<ABTestUserGroup> findByTestIdAndUserId(Long testId, Long userId);

    /**
     * 根据实验ID查找所有分组
     */
    List<ABTestUserGroup> findByTestId(Long testId);

    /**
     * 根据实验ID分页查找所有分组
     */
    Page<ABTestUserGroup> findByTestId(Long testId, Pageable pageable);

    /**
     * 统计指定实验和分组类型的用户数量
     */
    long countByTestIdAndGroupType(Long testId, ABTestUserGroup.GroupType groupType);

    /**
     * 根据实验ID和分组类型查找用户
     */
    List<ABTestUserGroup> findByTestIdAndGroupType(Long testId, ABTestUserGroup.GroupType groupType);

    /**
     * 查找用户参与的所有实验
     */
    List<ABTestUserGroup> findByUserId(Long userId);

    /**
     * 删除指定实验的所有分组
     */
    void deleteByTestId(Long testId);

    /**
     * 统计实验的总用户数
     */
    @Query("SELECT COUNT(DISTINCT ug.userId) FROM ABTestUserGroup ug WHERE ug.testId = :testId")
    long countDistinctUsersByTestId(@Param("testId") Long testId);
}