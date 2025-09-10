package com.globalfashion.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.CreateABTestRequest;
import com.globalfashion.dto.request.RecordConversionRequest;
import com.globalfashion.dto.request.UpdateABTestRequest;
import com.globalfashion.entity.ABTest;
import com.globalfashion.entity.ABTestResult;
import com.globalfashion.entity.ABTestUserGroup;

/**
 * A/B测试服务接口
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
public interface ABTestService {

    /**
     * 创建实验
     * 
     * @param abTest 实验信息
     * @return 创建的实验
     */
    ABTest createExperiment(ABTest abTest);

    /**
     * 启动实验
     * 
     * @param testId 实验ID
     * @return 更新后的实验
     */
    ABTest startExperiment(Long testId);

    /**
     * 停止实验
     * 
     * @param testId 实验ID
     * @return 更新后的实验
     */
    ABTest stopExperiment(Long testId);

    /**
     * 暂停实验
     * 
     * @param testId 实验ID
     * @return 更新后的实验
     */
    ABTest pauseExperiment(Long testId);

    /**
     * 分配用户到分组
     * 
     * @param testId 实验ID
     * @param userId 用户ID
     * @return 用户分组
     */
    ABTestUserGroup assignUserToGroup(Long testId, Long userId);

    /**
     * 记录用户行为
     * 
     * @param testId 实验ID
     * @param userId 用户ID
     * @param action 行为动作
     * @param value 行为值
     */
    void recordConversion(Long testId, Long userId, String action, Double value);

    /**
     * 获取实验结果分析
     * 
     * @param testId 实验ID
     * @return 分析结果
     */
    Map<String, Object> getExperimentResults(Long testId);

    /**
     * 计算统计显著性
     * 
     * @param testId 实验ID
     * @param action 目标行为
     * @return 统计分析结果
     */
    Map<String, Object> calculateStatisticalSignificance(Long testId, String action);

    /**
     * 获取用户所在的分组
     * 
     * @param testId 实验ID
     * @param userId 用户ID
     * @return 用户分组
     */
    Optional<ABTestUserGroup> getUserGroup(Long testId, Long userId);

    /**
     * 获取活跃实验列表
     * 
     * @param pageable 分页参数
     * @return 实验列表
     */
    Page<ABTest> getActiveExperiments(Pageable pageable);

    /**
     * 根据ID获取实验
     * 
     * @param testId 实验ID
     * @return 实验信息
     */
    Optional<ABTest> getExperimentById(Long testId);

    /**
     * 更新实验
     * 
     * @param testId 实验ID
     * @param abTest 更新的实验信息
     * @return 更新后的实验
     */
    ABTest updateExperiment(Long testId, ABTest abTest);

    /**
     * 删除实验
     * 
     * @param testId 实验ID
     */
    void deleteExperiment(Long testId);

    /**
     * 获取实验统计信息
     * 
     * @return 统计信息
     */
    Map<String, Object> getExperimentStatistics();

    /**
     * 自动归档已完成的实验
     */
    void archiveCompletedExperiments();

    /**
     * 用户是否在实验中
     * 
     * @param testId 实验ID
     * @param userId 用户ID
     * @return 是否在实验中
     */
    boolean isUserInExperiment(Long testId, Long userId);

    /**
     * 获取流量分割配置
     * 
     * @param testId 实验ID
     * @return 流量分割配置
     */
    Map<String, Object> getTrafficSplitConfig(Long testId);

    // Controller需要的新方法
    
    /**
     * 创建A/B测试
     * 
     * @param request 创建请求
     * @return 创建的测试
     */
    ABTest createTest(CreateABTestRequest request);

    /**
     * 获取A/B测试列表
     * 
     * @param pageable 分页参数
     * @param status 状态过滤
     * @return 测试列表
     */
    Page<ABTest> getTests(Pageable pageable, ABTest.Status status);

    /**
     * 获取A/B测试详情
     * 
     * @param testId 测试ID
     * @return 测试详情
     */
    ABTest getTest(Long testId);

    /**
     * 更新A/B测试
     * 
     * @param testId 测试ID
     * @param request 更新请求
     * @return 更新后的测试
     */
    ABTest updateTest(Long testId, UpdateABTestRequest request);

    /**
     * 启动A/B测试
     * 
     * @param testId 测试ID
     * @return 启动后的测试
     */
    ABTest startTest(Long testId);

    /**
     * 停止A/B测试
     * 
     * @param testId 测试ID
     * @return 停止后的测试
     */
    ABTest stopTest(Long testId);

    /**
     * 暂停A/B测试
     * 
     * @param testId 测试ID
     * @return 暂停后的测试
     */
    ABTest pauseTest(Long testId);

    /**
     * 恢复A/B测试
     * 
     * @param testId 测试ID
     * @return 恢复后的测试
     */
    ABTest resumeTest(Long testId);

    /**
     * 删除A/B测试
     * 
     * @param testId 测试ID
     * @return 是否删除成功
     */
    boolean deleteTest(Long testId);

    /**
     * 获取用户分组列表
     * 
     * @param testId 测试ID
     * @param pageable 分页参数
     * @return 用户分组列表
     */
    List<ABTestUserGroup> getUserGroups(Long testId, Pageable pageable);

    /**
     * 记录转化事件
     * 
     * @param testId 测试ID
     * @param request 转化请求
     * @return 转化结果
     */
    ABTestResult recordConversion(Long testId, RecordConversionRequest request);

    /**
     * 获取测试结果
     * 
     * @param testId 测试ID
     * @return 测试结果列表
     */
    List<ABTestResult> getTestResults(Long testId);

    /**
     * 获取测试统计信息
     * 
     * @param testId 测试ID
     * @return 统计信息
     */
    Map<String, Object> getTestStatistics(Long testId);
}