package com.globalfashion.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.dto.request.CreateABTestRequest;
import com.globalfashion.dto.request.RecordConversionRequest;
import com.globalfashion.dto.request.UpdateABTestRequest;
import com.globalfashion.entity.ABTest;
import com.globalfashion.entity.ABTestResult;
import com.globalfashion.entity.ABTestUserGroup;
import com.globalfashion.repository.ABTestRepository;
import com.globalfashion.repository.ABTestResultRepository;
import com.globalfashion.repository.ABTestUserGroupRepository;
import com.globalfashion.service.ABTestService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * A/B测试服务实现类
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ABTestServiceImpl implements ABTestService {

    private final ABTestRepository abTestRepository;
    private final ABTestUserGroupRepository userGroupRepository;
    private final ABTestResultRepository resultRepository;
    private final Random random = new Random();

    @Override
    @Transactional
    public ABTest createExperiment(ABTest abTest) {
        log.info("创建A/B测试实验: {}", abTest.getName());
        
        abTest.setStatus(ABTest.Status.DRAFT);
        return abTestRepository.save(abTest);
    }

    @Override
    @Transactional
    public ABTest startExperiment(Long testId) {
        log.info("启动A/B测试实验: {}", testId);
        
        ABTest abTest = abTestRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("实验不存在"));
        
        abTest.setStatus(ABTest.Status.ACTIVE);
        if (abTest.getStartTime() == null) {
            abTest.setStartTime(LocalDateTime.now());
        }
        
        return abTestRepository.save(abTest);
    }

    @Override
    @Transactional
    public ABTest stopExperiment(Long testId) {
        log.info("停止A/B测试实验: {}", testId);
        
        ABTest abTest = abTestRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("实验不存在"));
        
        abTest.setStatus(ABTest.Status.COMPLETED);
        if (abTest.getEndTime() == null) {
            abTest.setEndTime(LocalDateTime.now());
        }
        
        return abTestRepository.save(abTest);
    }

    @Override
    @Transactional
    public ABTest pauseExperiment(Long testId) {
        log.info("暂停A/B测试实验: {}", testId);
        
        ABTest abTest = abTestRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("实验不存在"));
        
        abTest.setStatus(ABTest.Status.PAUSED);
        return abTestRepository.save(abTest);
    }

    @Override
    @Transactional
    public ABTestUserGroup assignUserToGroup(Long testId, Long userId) {
        log.debug("为用户{}分配A/B测试分组, 实验ID: {}", userId, testId);
        
        // 检查用户是否已经在实验中
        Optional<ABTestUserGroup> existingGroup = userGroupRepository.findByTestIdAndUserId(testId, userId);
        if (existingGroup.isPresent()) {
            return existingGroup.get();
        }
        
        // 检查实验是否存在且活跃
        ABTest abTest = abTestRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("实验不存在"));
        
        if (abTest.getStatus() != ABTest.Status.ACTIVE) {
            throw new RuntimeException("实验未激活");
        }
        
        // 基于流量百分比决定是否参与实验
        if (random.nextInt(100) >= abTest.getTrafficPercentage()) {
            // 用户不参与此实验
            return null;
        }
        
        // 随机分配到控制组或实验组
        ABTestUserGroup.GroupType groupType = random.nextBoolean() ? 
                ABTestUserGroup.GroupType.CONTROL : ABTestUserGroup.GroupType.TREATMENT;
        
        ABTestUserGroup userGroup = ABTestUserGroup.builder()
                .testId(testId)
                .userId(userId)
                .groupType(groupType)
                .assignedAt(LocalDateTime.now())
                .build();
        
        return userGroupRepository.save(userGroup);
    }

    @Override
    @Transactional
    public void recordConversion(Long testId, Long userId, String action, Double value) {
        log.debug("记录用户{}的行为: {}, 实验ID: {}, 值: {}", userId, action, testId, value);
        
        // 检查用户是否在实验中
        Optional<ABTestUserGroup> userGroup = userGroupRepository.findByTestIdAndUserId(testId, userId);
        if (userGroup.isEmpty()) {
            log.debug("用户{}不在实验{}中，跳过记录", userId, testId);
            return;
        }
        
        ABTestResult result = ABTestResult.builder()
                .testId(testId)
                .userId(userId)
                .action(action)
                .value(value)
                .recordedAt(LocalDateTime.now())
                .build();
        
        resultRepository.save(result);
    }

    @Override
    public Map<String, Object> getExperimentResults(Long testId) {
        log.info("获取实验{}的结果分析", testId);
        
        ABTest abTest = abTestRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("实验不存在"));
        
        Map<String, Object> results = new HashMap<>();
        results.put("experimentName", abTest.getName());
        results.put("status", abTest.getStatus());
        results.put("startTime", abTest.getStartTime());
        results.put("endTime", abTest.getEndTime());
        
        // 统计用户分组
        long controlUsers = userGroupRepository.countByTestIdAndGroupType(testId, ABTestUserGroup.GroupType.CONTROL);
        long treatmentUsers = userGroupRepository.countByTestIdAndGroupType(testId, ABTestUserGroup.GroupType.TREATMENT);
        long totalUsers = controlUsers + treatmentUsers;
        
        results.put("controlUsers", controlUsers);
        results.put("treatmentUsers", treatmentUsers);
        results.put("totalUsers", totalUsers);
        
        // 统计转化情况
        long totalConversions = resultRepository.countByTestIdAndAction(testId, "purchase");
        double conversionRate = totalUsers > 0 ? (double) totalConversions / totalUsers : 0.0;
        
        results.put("totalConversions", totalConversions);
        results.put("conversionRate", conversionRate);
        
        return results;
    }

    @Override
    public Map<String, Object> calculateStatisticalSignificance(Long testId, String action) {
        log.info("计算实验{}的统计显著性, 行为: {}", testId, action);
        
        long controlUsers = userGroupRepository.countByTestIdAndGroupType(testId, ABTestUserGroup.GroupType.CONTROL);
        long treatmentUsers = userGroupRepository.countByTestIdAndGroupType(testId, ABTestUserGroup.GroupType.TREATMENT);
        
        long controlConversions = resultRepository.countConversionsByTestAndGroup(testId, ABTestUserGroup.GroupType.CONTROL, action);
        long treatmentConversions = resultRepository.countConversionsByTestAndGroup(testId, ABTestUserGroup.GroupType.TREATMENT, action);
        
        double controlConversionRate = controlUsers > 0 ? (double) controlConversions / controlUsers : 0.0;
        double treatmentConversionRate = treatmentUsers > 0 ? (double) treatmentConversions / treatmentUsers : 0.0;
        
        // 简化的统计显著性计算（实际应用中应使用更精确的统计方法）
        double relativeImprovement = controlConversionRate > 0 ? 
                (treatmentConversionRate - controlConversionRate) / controlConversionRate : 0.0;
        
        // 模拟p值计算（实际应用中需要使用专业的统计库）
        double pValue = Math.abs(relativeImprovement) > 0.05 ? 0.03 : 0.15;
        boolean isSignificant = pValue < 0.05;
        
        Map<String, Object> significance = new HashMap<>();
        significance.put("controlConversionRate", controlConversionRate);
        significance.put("treatmentConversionRate", treatmentConversionRate);
        significance.put("relativeImprovement", relativeImprovement);
        significance.put("pValue", pValue);
        significance.put("isSignificant", isSignificant);
        significance.put("confidenceLevel", 0.95);
        significance.put("controlSampleSize", controlUsers);
        significance.put("treatmentSampleSize", treatmentUsers);
        
        return significance;
    }

    @Override
    public Optional<ABTestUserGroup> getUserGroup(Long testId, Long userId) {
        return userGroupRepository.findByTestIdAndUserId(testId, userId);
    }

    @Override
    public Page<ABTest> getActiveExperiments(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        return abTestRepository.findByStatusAndStartTimeBeforeAndEndTimeAfter(
                ABTest.Status.ACTIVE, now, now, pageable);
    }

    @Override
    public Optional<ABTest> getExperimentById(Long testId) {
        return abTestRepository.findById(testId);
    }

    @Override
    @Transactional
    public ABTest updateExperiment(Long testId, ABTest abTest) {
        log.info("更新A/B测试实验: {}", testId);
        
        ABTest existingTest = abTestRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("实验不存在"));
        
        // 只允许更新特定字段
        existingTest.setName(abTest.getName());
        existingTest.setDescription(abTest.getDescription());
        existingTest.setEndTime(abTest.getEndTime());
        existingTest.setTrafficPercentage(abTest.getTrafficPercentage());
        existingTest.setConfig(abTest.getConfig());
        
        return abTestRepository.save(existingTest);
    }

    @Override
    @Transactional
    public void deleteExperiment(Long testId) {
        log.info("删除A/B测试实验: {}", testId);
        
        ABTest abTest = abTestRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("实验不存在"));
        
        // 删除相关数据
        resultRepository.deleteByTestId(testId);
        userGroupRepository.deleteByTestId(testId);
        abTestRepository.delete(abTest);
    }

    @Override
    public Map<String, Object> getExperimentStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalExperiments = abTestRepository.count();
        long activeExperiments = abTestRepository.countByStatus(ABTest.Status.ACTIVE);
        long completedExperiments = abTestRepository.countByStatus(ABTest.Status.COMPLETED);
        long totalUsers = userGroupRepository.count();
        long totalConversions = resultRepository.count();
        
        stats.put("totalExperiments", totalExperiments);
        stats.put("activeExperiments", activeExperiments);
        stats.put("completedExperiments", completedExperiments);
        stats.put("totalUsers", totalUsers);
        stats.put("totalConversions", totalConversions);
        stats.put("timestamp", LocalDateTime.now());
        
        return stats;
    }

    @Override
    @Transactional
    public void archiveCompletedExperiments() {
        log.info("归档已完成的实验");
        
        LocalDateTime now = LocalDateTime.now();
        List<ABTest> completedTests = abTestRepository.findByStatusAndEndTimeBefore(ABTest.Status.ACTIVE, now);
        
        for (ABTest test : completedTests) {
            test.setStatus(ABTest.Status.COMPLETED);
        }
        
        if (!completedTests.isEmpty()) {
            abTestRepository.saveAll(completedTests);
            log.info("归档了{}个已完成的实验", completedTests.size());
        }
    }

    @Override
    public boolean isUserInExperiment(Long testId, Long userId) {
        return userGroupRepository.findByTestIdAndUserId(testId, userId).isPresent();
    }

    @Override
    public Map<String, Object> getTrafficSplitConfig(Long testId) {
        ABTest abTest = abTestRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("实验不存在"));
        
        Map<String, Object> config = new HashMap<>();
        config.put("trafficPercentage", abTest.getTrafficPercentage());
        config.put("status", abTest.getStatus());
        config.put("startTime", abTest.getStartTime());
        config.put("endTime", abTest.getEndTime());
        
        return config;
    }

    // Controller需要的新方法实现
    
    @Override
    @Transactional
    public ABTest createTest(CreateABTestRequest request) {
        log.info("创建A/B测试: {}", request.getName());
        
        ABTest abTest = ABTest.builder()
                .name(request.getName())
                .description(request.getDescription())
                .trafficPercentage(request.getTrafficPercentage())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .experimentType(request.getExperimentType())
                .config(request.getConfig())
                .successMetric(request.getSuccessMetric())
                .minSampleSize(request.getMinSampleSize())
                .confidenceLevel(request.getConfidenceLevel())
                .creatorId(request.getCreatorId())
                .creatorName(request.getCreatorName())
                .status(ABTest.Status.DRAFT)
                .build();
        
        return abTestRepository.save(abTest);
    }

    @Override
    public Page<ABTest> getTests(Pageable pageable, ABTest.Status status) {
        if (status != null) {
            return abTestRepository.findByStatus(status, pageable);
        }
        return abTestRepository.findAll(pageable);
    }

    @Override
    public ABTest getTest(Long testId) {
        return abTestRepository.findById(testId).orElse(null);
    }

    @Override
    @Transactional
    public ABTest updateTest(Long testId, UpdateABTestRequest request) {
        log.info("更新A/B测试: testId={}", testId);
        
        ABTest existingTest = abTestRepository.findById(testId).orElse(null);
        if (existingTest == null) {
            return null;
        }
        
        // 更新字段
        if (request.getName() != null) {
            existingTest.setName(request.getName());
        }
        if (request.getDescription() != null) {
            existingTest.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            existingTest.setStatus(request.getStatus());
        }
        if (request.getTrafficPercentage() != null) {
            existingTest.setTrafficPercentage(request.getTrafficPercentage());
        }
        if (request.getStartTime() != null) {
            existingTest.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            existingTest.setEndTime(request.getEndTime());
        }
        if (request.getExperimentType() != null) {
            existingTest.setExperimentType(request.getExperimentType());
        }
        if (request.getConfig() != null) {
            existingTest.setConfig(request.getConfig());
        }
        if (request.getSuccessMetric() != null) {
            existingTest.setSuccessMetric(request.getSuccessMetric());
        }
        if (request.getMinSampleSize() != null) {
            existingTest.setMinSampleSize(request.getMinSampleSize());
        }
        if (request.getConfidenceLevel() != null) {
            existingTest.setConfidenceLevel(request.getConfidenceLevel());
        }
        
        return abTestRepository.save(existingTest);
    }

    @Override
    @Transactional
    public ABTest startTest(Long testId) {
        log.info("启动A/B测试: testId={}", testId);
        
        ABTest abTest = abTestRepository.findById(testId).orElse(null);
        if (abTest == null) {
            return null;
        }
        
        abTest.setStatus(ABTest.Status.ACTIVE);
        if (abTest.getStartTime() == null) {
            abTest.setStartTime(LocalDateTime.now());
        }
        
        return abTestRepository.save(abTest);
    }

    @Override
    @Transactional
    public ABTest stopTest(Long testId) {
        log.info("停止A/B测试: testId={}", testId);
        
        ABTest abTest = abTestRepository.findById(testId).orElse(null);
        if (abTest == null) {
            return null;
        }
        
        abTest.setStatus(ABTest.Status.COMPLETED);
        if (abTest.getEndTime() == null) {
            abTest.setEndTime(LocalDateTime.now());
        }
        
        return abTestRepository.save(abTest);
    }

    @Override
    @Transactional
    public ABTest pauseTest(Long testId) {
        log.info("暂停A/B测试: testId={}", testId);
        
        ABTest abTest = abTestRepository.findById(testId).orElse(null);
        if (abTest == null) {
            return null;
        }
        
        abTest.setStatus(ABTest.Status.PAUSED);
        return abTestRepository.save(abTest);
    }

    @Override
    @Transactional
    public ABTest resumeTest(Long testId) {
        log.info("恢复A/B测试: testId={}", testId);
        
        ABTest abTest = abTestRepository.findById(testId).orElse(null);
        if (abTest == null) {
            return null;
        }
        
        abTest.setStatus(ABTest.Status.ACTIVE);
        return abTestRepository.save(abTest);
    }

    @Override
    @Transactional
    public boolean deleteTest(Long testId) {
        log.info("删除A/B测试: testId={}", testId);
        
        ABTest abTest = abTestRepository.findById(testId).orElse(null);
        if (abTest == null) {
            return false;
        }
        
        // 删除相关数据
        resultRepository.deleteByTestId(testId);
        userGroupRepository.deleteByTestId(testId);
        abTestRepository.delete(abTest);
        
        return true;
    }

    @Override
    public List<ABTestUserGroup> getUserGroups(Long testId, Pageable pageable) {
        return userGroupRepository.findByTestId(testId, pageable).getContent();
    }

    @Override
    @Transactional
    public ABTestResult recordConversion(Long testId, RecordConversionRequest request) {
        log.debug("记录转化事件: testId={}, userId={}, action={}", testId, request.getUserId(), request.getAction());
        
        // 检查用户是否在实验中
        Optional<ABTestUserGroup> userGroup = userGroupRepository.findByTestIdAndUserId(testId, request.getUserId());
        if (userGroup.isEmpty()) {
            log.debug("用户{}不在实验{}中，跳过记录", request.getUserId(), testId);
            return null;
        }
        
        ABTestResult result = ABTestResult.builder()
                .testId(testId)
                .userId(request.getUserId())
                .action(request.getAction())
                .value(request.getValue())
                .properties(request.getProperties())
                .userIdentifier(request.getUserIdentifier())
                .pageUrl(request.getPageUrl())
                .referrer(request.getReferrer())
                .recordedAt(LocalDateTime.now())
                .build();
        
        return resultRepository.save(result);
    }

    @Override
    public List<ABTestResult> getTestResults(Long testId) {
        return resultRepository.findByTestId(testId);
    }

    @Override
    public Map<String, Object> getTestStatistics(Long testId) {
        log.info("获取测试统计信息: testId={}", testId);
        
        ABTest abTest = abTestRepository.findById(testId).orElse(null);
        if (abTest == null) {
            return new HashMap<>();
        }
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("testName", abTest.getName());
        statistics.put("status", abTest.getStatus());
        statistics.put("startTime", abTest.getStartTime());
        statistics.put("endTime", abTest.getEndTime());
        
        // 统计用户分组
        long controlUsers = userGroupRepository.countByTestIdAndGroupType(testId, ABTestUserGroup.GroupType.CONTROL);
        long treatmentUsers = userGroupRepository.countByTestIdAndGroupType(testId, ABTestUserGroup.GroupType.TREATMENT);
        long totalUsers = controlUsers + treatmentUsers;
        
        statistics.put("controlUsers", controlUsers);
        statistics.put("treatmentUsers", treatmentUsers);
        statistics.put("totalUsers", totalUsers);
        
        // 统计转化情况
        List<Object[]> actionStats = resultRepository.getActionStatisticsByTestId(testId);
        Map<String, Map<String, Object>> actionStatistics = new HashMap<>();
        
        for (Object[] stat : actionStats) {
            String action = (String) stat[0];
            Long count = (Long) stat[1];
            Double avgValue = (Double) stat[2];
            
            Map<String, Object> actionStat = new HashMap<>();
            actionStat.put("count", count);
            actionStat.put("averageValue", avgValue);
            actionStat.put("conversionRate", totalUsers > 0 ? (double) count / totalUsers : 0.0);
            
            actionStatistics.put(action, actionStat);
        }
        
        statistics.put("actionStatistics", actionStatistics);
        statistics.put("generatedAt", LocalDateTime.now());
        
        return statistics;
    }
}