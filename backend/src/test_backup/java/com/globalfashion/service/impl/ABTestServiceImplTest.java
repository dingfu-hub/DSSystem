package com.globalfashion.service.impl;

import com.globalfashion.entity.ABTest;
import com.globalfashion.entity.ABTestUserGroup;
import com.globalfashion.entity.ABTestResult;
import com.globalfashion.repository.ABTestRepository;
import com.globalfashion.repository.ABTestUserGroupRepository;
import com.globalfashion.repository.ABTestResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ABTestServiceImpl单元测试
 * 测试A/B测试框架的所有核心功能
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class ABTestServiceImplTest {

    @Mock
    private ABTestRepository abTestRepository;
    
    @Mock
    private ABTestUserGroupRepository userGroupRepository;
    
    @Mock
    private ABTestResultRepository resultRepository;

    @InjectMocks
    private ABTestServiceImpl abTestService;

    private ABTest testExperiment;
    private ABTestUserGroup testUserGroup;
    private ABTestResult testResult;

    @BeforeEach
    void setUp() {
        testExperiment = ABTest.builder()
                .id(1L)
                .name("推荐算法测试")
                .description("测试两种推荐算法的效果")
                .status(ABTest.Status.ACTIVE)
                .trafficPercentage(50)
                .startTime(LocalDateTime.now().minusDays(1))
                .endTime(LocalDateTime.now().plusDays(30))
                .createdAt(LocalDateTime.now())
                .build();

        testUserGroup = ABTestUserGroup.builder()
                .id(1L)
                .testId(1L)
                .userId(1001L)
                .groupType(ABTestUserGroup.GroupType.CONTROL)
                .assignedAt(LocalDateTime.now())
                .build();

        testResult = ABTestResult.builder()
                .id(1L)
                .testId(1L)
                .userId(1001L)
                .action("click")
                .value(1.0)
                .recordedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateExperiment_Success() {
        // Given
        when(abTestRepository.save(any(ABTest.class))).thenReturn(testExperiment);

        // When
        ABTest result = abTestService.createExperiment(testExperiment);

        // Then
        assertNotNull(result);
        assertEquals("推荐算法测试", result.getName());
        assertEquals(ABTest.Status.ACTIVE, result.getStatus());
        verify(abTestRepository).save(any(ABTest.class));
    }

    @Test
    void testStartExperiment_Success() {
        // Given
        testExperiment.setStatus(ABTest.Status.DRAFT);
        when(abTestRepository.findById(1L)).thenReturn(Optional.of(testExperiment));
        when(abTestRepository.save(any(ABTest.class))).thenReturn(testExperiment);

        // When
        ABTest result = abTestService.startExperiment(1L);

        // Then
        assertNotNull(result);
        verify(abTestRepository).findById(1L);
        verify(abTestRepository).save(any(ABTest.class));
    }

    @Test
    void testStopExperiment_Success() {
        // Given
        when(abTestRepository.findById(1L)).thenReturn(Optional.of(testExperiment));
        when(abTestRepository.save(any(ABTest.class))).thenReturn(testExperiment);

        // When
        ABTest result = abTestService.stopExperiment(1L);

        // Then
        assertNotNull(result);
        verify(abTestRepository).findById(1L);
        verify(abTestRepository).save(any(ABTest.class));
    }

    @Test
    void testAssignUserToGroup_NewUser_Success() {
        // Given
        when(userGroupRepository.findByTestIdAndUserId(1L, 1001L)).thenReturn(Optional.empty());
        when(userGroupRepository.save(any(ABTestUserGroup.class))).thenReturn(testUserGroup);
        when(abTestRepository.findById(1L)).thenReturn(Optional.of(testExperiment));

        // When
        ABTestUserGroup result = abTestService.assignUserToGroup(1L, 1001L);

        // Then
        assertNotNull(result);
        verify(userGroupRepository).findByTestIdAndUserId(1L, 1001L);
        verify(userGroupRepository).save(any(ABTestUserGroup.class));
    }

    @Test
    void testAssignUserToGroup_ExistingUser_ReturnsExisting() {
        // Given
        when(userGroupRepository.findByTestIdAndUserId(1L, 1001L)).thenReturn(Optional.of(testUserGroup));

        // When
        ABTestUserGroup result = abTestService.assignUserToGroup(1L, 1001L);

        // Then
        assertNotNull(result);
        assertEquals(ABTestUserGroup.GroupType.CONTROL, result.getGroupType());
        verify(userGroupRepository).findByTestIdAndUserId(1L, 1001L);
        verify(userGroupRepository, never()).save(any());
    }

    @Test
    void testRecordConversion_Success() {
        // Given
        when(userGroupRepository.findByTestIdAndUserId(1L, 1001L)).thenReturn(Optional.of(testUserGroup));
        when(resultRepository.save(any(ABTestResult.class))).thenReturn(testResult);

        // When
        abTestService.recordConversion(1L, 1001L, "purchase", 99.99);

        // Then
        verify(userGroupRepository).findByTestIdAndUserId(1L, 1001L);
        verify(resultRepository).save(any(ABTestResult.class));
    }

    @Test
    void testRecordConversion_UserNotInExperiment_NoAction() {
        // Given
        when(userGroupRepository.findByTestIdAndUserId(1L, 1001L)).thenReturn(Optional.empty());

        // When
        abTestService.recordConversion(1L, 1001L, "purchase", 99.99);

        // Then
        verify(userGroupRepository).findByTestIdAndUserId(1L, 1001L);
        verify(resultRepository, never()).save(any());
    }

    @Test
    void testGetExperimentResults_Success() {
        // Given
        when(abTestRepository.findById(1L)).thenReturn(Optional.of(testExperiment));
        when(resultRepository.countByTestIdAndAction(1L, "click")).thenReturn(100L);
        when(resultRepository.countByTestIdAndAction(1L, "purchase")).thenReturn(15L);
        when(userGroupRepository.countByTestIdAndGroupType(1L, ABTestUserGroup.GroupType.CONTROL)).thenReturn(500L);
        when(userGroupRepository.countByTestIdAndGroupType(1L, ABTestUserGroup.GroupType.TREATMENT)).thenReturn(500L);

        // When
        Map<String, Object> results = abTestService.getExperimentResults(1L);

        // Then
        assertNotNull(results);
        assertTrue(results.containsKey("experimentName"));
        assertTrue(results.containsKey("status"));
        assertTrue(results.containsKey("totalUsers"));
        assertTrue(results.containsKey("conversionRate"));
        assertEquals("推荐算法测试", results.get("experimentName"));
        assertEquals(1000L, results.get("totalUsers"));
    }

    @Test
    void testCalculateStatisticalSignificance_Success() {
        // Given
        when(abTestRepository.findById(1L)).thenReturn(Optional.of(testExperiment));
        when(resultRepository.countConversionsByTestAndGroup(1L, ABTestUserGroup.GroupType.CONTROL, "purchase")).thenReturn(25L);
        when(resultRepository.countConversionsByTestAndGroup(1L, ABTestUserGroup.GroupType.TREATMENT, "purchase")).thenReturn(35L);
        when(userGroupRepository.countByTestIdAndGroupType(1L, ABTestUserGroup.GroupType.CONTROL)).thenReturn(500L);
        when(userGroupRepository.countByTestIdAndGroupType(1L, ABTestUserGroup.GroupType.TREATMENT)).thenReturn(500L);

        // When
        Map<String, Object> significance = abTestService.calculateStatisticalSignificance(1L, "purchase");

        // Then
        assertNotNull(significance);
        assertTrue(significance.containsKey("pValue"));
        assertTrue(significance.containsKey("isSignificant"));
        assertTrue(significance.containsKey("confidenceLevel"));
        assertTrue(significance.containsKey("controlConversionRate"));
        assertTrue(significance.containsKey("treatmentConversionRate"));
        assertTrue(significance.containsKey("relativeImprovement"));
    }

    @Test
    void testGetActiveExperiments_Success() {
        // Given
        Page<ABTest> experimentPage = new PageImpl<>(Arrays.asList(testExperiment));
        when(abTestRepository.findByStatusAndStartTimeBeforeAndEndTimeAfter(
                eq(ABTest.Status.ACTIVE), any(), any(), any()))
                .thenReturn(experimentPage);

        // When
        Page<ABTest> result = abTestService.getActiveExperiments(PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(abTestRepository).findByStatusAndStartTimeBeforeAndEndTimeAfter(
                eq(ABTest.Status.ACTIVE), any(), any(), any());
    }

    @Test
    void testGetExperimentById_Success() {
        // Given
        when(abTestRepository.findById(1L)).thenReturn(Optional.of(testExperiment));

        // When
        Optional<ABTest> result = abTestService.getExperimentById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("推荐算法测试", result.get().getName());
        verify(abTestRepository).findById(1L);
    }

    @Test
    void testDeleteExperiment_Success() {
        // Given
        when(abTestRepository.findById(1L)).thenReturn(Optional.of(testExperiment));

        // When
        abTestService.deleteExperiment(1L);

        // Then
        verify(abTestRepository).findById(1L);
        verify(abTestRepository).delete(testExperiment);
    }

    @Test
    void testUpdateExperiment_Success() {
        // Given
        ABTest updatedTest = ABTest.builder()
                .name("更新的实验")
                .description("更新的描述")
                .trafficPercentage(75)
                .build();
                
        when(abTestRepository.findById(1L)).thenReturn(Optional.of(testExperiment));
        when(abTestRepository.save(any(ABTest.class))).thenReturn(testExperiment);

        // When
        ABTest result = abTestService.updateExperiment(1L, updatedTest);

        // Then
        assertNotNull(result);
        verify(abTestRepository).findById(1L);
        verify(abTestRepository).save(any(ABTest.class));
    }

    @Test
    void testGetUserGroup_Success() {
        // Given
        when(userGroupRepository.findByTestIdAndUserId(1L, 1001L)).thenReturn(Optional.of(testUserGroup));

        // When
        Optional<ABTestUserGroup> result = abTestService.getUserGroup(1L, 1001L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(ABTestUserGroup.GroupType.CONTROL, result.get().getGroupType());
        verify(userGroupRepository).findByTestIdAndUserId(1L, 1001L);
    }

    @Test
    void testGetExperimentStatistics_Success() {
        // Given
        when(abTestRepository.count()).thenReturn(10L);
        when(abTestRepository.countByStatus(ABTest.Status.ACTIVE)).thenReturn(3L);
        when(abTestRepository.countByStatus(ABTest.Status.COMPLETED)).thenReturn(5L);
        when(userGroupRepository.count()).thenReturn(5000L);
        when(resultRepository.count()).thenReturn(1500L);

        // When
        Map<String, Object> stats = abTestService.getExperimentStatistics();

        // Then
        assertNotNull(stats);
        assertTrue(stats.containsKey("totalExperiments"));
        assertTrue(stats.containsKey("activeExperiments"));
        assertTrue(stats.containsKey("completedExperiments"));
        assertTrue(stats.containsKey("totalUsers"));
        assertTrue(stats.containsKey("totalConversions"));
        
        assertEquals(10L, stats.get("totalExperiments"));
        assertEquals(3L, stats.get("activeExperiments"));
        assertEquals(5L, stats.get("completedExperiments"));
        assertEquals(5000L, stats.get("totalUsers"));
        assertEquals(1500L, stats.get("totalConversions"));
    }

    @Test
    void testArchiveCompletedExperiments_Success() {
        // Given
        ABTest completedTest = ABTest.builder()
                .id(2L)
                .status(ABTest.Status.ACTIVE)
                .endTime(LocalDateTime.now().minusDays(1))
                .build();
                
        when(abTestRepository.findByStatusAndEndTimeBefore(eq(ABTest.Status.ACTIVE), any()))
                .thenReturn(Arrays.asList(completedTest));
        when(abTestRepository.saveAll(any())).thenReturn(Arrays.asList(completedTest));

        // When
        abTestService.archiveCompletedExperiments();

        // Then
        verify(abTestRepository).findByStatusAndEndTimeBefore(eq(ABTest.Status.ACTIVE), any());
        verify(abTestRepository).saveAll(any());
    }
}