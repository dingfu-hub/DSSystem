package com.globalfashion.controller.admin;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.CreateABTestRequest;
import com.globalfashion.dto.request.RecordConversionRequest;
import com.globalfashion.dto.request.UpdateABTestRequest;
import com.globalfashion.entity.ABTest;
import com.globalfashion.entity.ABTestResult;
import com.globalfashion.entity.ABTestUserGroup;
import com.globalfashion.service.ABTestService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * A/B测试管理控制器
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/abtest")
@Tag(name = "A/B测试管理", description = "A/B测试实验管理相关接口")
@PreAuthorize("hasRole('ADMIN')")
public class ABTestController {

    @Autowired
    private ABTestService abTestService;

    @PostMapping
    @Operation(summary = "创建A/B测试", description = "创建新的A/B测试实验")
    public ResponseEntity<ApiResult<ABTest>> createTest(@Valid @RequestBody CreateABTestRequest request) {
        log.info("创建A/B测试: {}", request.getName());
        
        ABTest test = abTestService.createTest(request);
        return ResponseEntity.ok(ApiResult.success("A/B测试创建成功", test));
    }

    @GetMapping
    @Operation(summary = "获取A/B测试列表", description = "分页获取A/B测试实验列表")
    public ResponseEntity<ApiResult<Page<ABTest>>> getTests(
            @PageableDefault(size = 20) Pageable pageable,
            @Parameter(description = "测试状态") @RequestParam(required = false) ABTest.Status status) {
        
        Page<ABTest> tests = abTestService.getTests(pageable, status);
        return ResponseEntity.ok(ApiResult.success(tests));
    }

    @GetMapping("/{testId}")
    @Operation(summary = "获取A/B测试详情", description = "获取指定A/B测试的详细信息")
    public ResponseEntity<ApiResult<ABTest>> getTest(
            @Parameter(description = "测试ID") @PathVariable Long testId) {
        
        ABTest test = abTestService.getTest(testId);
        if (test == null) {
            return ResponseEntity.ok(ApiResult.error("A/B测试不存在"));
        }
        
        return ResponseEntity.ok(ApiResult.success(test));
    }

    @PutMapping("/{testId}")
    @Operation(summary = "更新A/B测试", description = "更新A/B测试配置信息")
    public ResponseEntity<ApiResult<ABTest>> updateTest(
            @Parameter(description = "测试ID") @PathVariable Long testId,
            @Valid @RequestBody UpdateABTestRequest request) {
        
        log.info("更新A/B测试: testId={}", testId);
        
        ABTest test = abTestService.updateTest(testId, request);
        if (test == null) {
            return ResponseEntity.ok(ApiResult.error("A/B测试不存在"));
        }
        
        return ResponseEntity.ok(ApiResult.success("A/B测试更新成功", test));
    }

    @PostMapping("/{testId}/start")
    @Operation(summary = "启动A/B测试", description = "启动指定的A/B测试实验")
    public ResponseEntity<ApiResult<ABTest>> startTest(
            @Parameter(description = "测试ID") @PathVariable Long testId) {
        
        log.info("启动A/B测试: testId={}", testId);
        
        ABTest test = abTestService.startTest(testId);
        if (test == null) {
            return ResponseEntity.ok(ApiResult.error("A/B测试不存在"));
        }
        
        return ResponseEntity.ok(ApiResult.success("A/B测试已启动", test));
    }

    @PostMapping("/{testId}/stop")
    @Operation(summary = "停止A/B测试", description = "停止指定的A/B测试实验")
    public ResponseEntity<ApiResult<ABTest>> stopTest(
            @Parameter(description = "测试ID") @PathVariable Long testId) {
        
        log.info("停止A/B测试: testId={}", testId);
        
        ABTest test = abTestService.stopTest(testId);
        if (test == null) {
            return ResponseEntity.ok(ApiResult.error("A/B测试不存在"));
        }
        
        return ResponseEntity.ok(ApiResult.success("A/B测试已停止", test));
    }

    @PostMapping("/{testId}/pause")
    @Operation(summary = "暂停A/B测试", description = "暂停指定的A/B测试实验")
    public ResponseEntity<ApiResult<ABTest>> pauseTest(
            @Parameter(description = "测试ID") @PathVariable Long testId) {
        
        log.info("暂停A/B测试: testId={}", testId);
        
        ABTest test = abTestService.pauseTest(testId);
        if (test == null) {
            return ResponseEntity.ok(ApiResult.error("A/B测试不存在"));
        }
        
        return ResponseEntity.ok(ApiResult.success("A/B测试已暂停", test));
    }

    @PostMapping("/{testId}/resume")
    @Operation(summary = "恢复A/B测试", description = "恢复已暂停的A/B测试实验")
    public ResponseEntity<ApiResult<ABTest>> resumeTest(
            @Parameter(description = "测试ID") @PathVariable Long testId) {
        
        log.info("恢复A/B测试: testId={}", testId);
        
        ABTest test = abTestService.resumeTest(testId);
        if (test == null) {
            return ResponseEntity.ok(ApiResult.error("A/B测试不存在"));
        }
        
        return ResponseEntity.ok(ApiResult.success("A/B测试已恢复", test));
    }

    @DeleteMapping("/{testId}")
    @Operation(summary = "删除A/B测试", description = "删除指定的A/B测试实验")
    public ResponseEntity<ApiResult<Void>> deleteTest(
            @Parameter(description = "测试ID") @PathVariable Long testId) {
        
        log.info("删除A/B测试: testId={}", testId);
        
        boolean success = abTestService.deleteTest(testId);
        if (!success) {
            return ResponseEntity.ok(ApiResult.error("A/B测试不存在或无法删除"));
        }
        
        return ResponseEntity.ok(ApiResult.success("A/B测试删除成功", (Void) null));
    }

    @PostMapping("/{testId}/assign")
    @Operation(summary = "分配用户分组", description = "为用户分配A/B测试分组")
    public ResponseEntity<ApiResult<ABTestUserGroup>> assignUserGroup(
            @Parameter(description = "测试ID") @PathVariable Long testId,
            @Parameter(description = "用户ID") @RequestParam Long userId) {
        
        ABTestUserGroup group = abTestService.assignUserToGroup(testId, userId);
        if (group == null) {
            return ResponseEntity.ok(ApiResult.error("用户分组分配失败"));
        }
        
        return ResponseEntity.ok(ApiResult.success("用户分组分配成功", group));
    }

    @GetMapping("/{testId}/groups")
    @Operation(summary = "获取用户分组", description = "获取A/B测试的用户分组信息")
    public ResponseEntity<ApiResult<List<ABTestUserGroup>>> getUserGroups(
            @Parameter(description = "测试ID") @PathVariable Long testId,
            @PageableDefault(size = 50) Pageable pageable) {
        
        List<ABTestUserGroup> groups = abTestService.getUserGroups(testId, pageable);
        return ResponseEntity.ok(ApiResult.success(groups));
    }

    @PostMapping("/{testId}/conversion")
    @Operation(summary = "记录转化事件", description = "记录用户在A/B测试中的转化事件")
    public ResponseEntity<ApiResult<ABTestResult>> recordConversion(
            @Parameter(description = "测试ID") @PathVariable Long testId,
            @Valid @RequestBody RecordConversionRequest request) {
        
        ABTestResult result = abTestService.recordConversion(testId, request);
        if (result == null) {
            return ResponseEntity.ok(ApiResult.error("转化事件记录失败"));
        }
        
        return ResponseEntity.ok(ApiResult.success("转化事件记录成功", result));
    }

    @GetMapping("/{testId}/results")
    @Operation(summary = "获取测试结果", description = "获取A/B测试的统计结果")
    public ResponseEntity<ApiResult<List<ABTestResult>>> getTestResults(
            @Parameter(description = "测试ID") @PathVariable Long testId) {
        
        List<ABTestResult> results = abTestService.getTestResults(testId);
        return ResponseEntity.ok(ApiResult.success(results));
    }

    @GetMapping("/{testId}/statistics")
    @Operation(summary = "获取测试统计", description = "获取A/B测试的详细统计信息")
    public ResponseEntity<ApiResult<Map<String, Object>>> getTestStatistics(
            @Parameter(description = "测试ID") @PathVariable Long testId) {
        
        Map<String, Object> statistics = abTestService.getTestStatistics(testId);
        return ResponseEntity.ok(ApiResult.success(statistics));
    }

    @GetMapping("/{testId}/significance")
    @Operation(summary = "计算统计显著性", description = "计算A/B测试结果的统计显著性")
    public ResponseEntity<ApiResult<Map<String, Object>>> calculateSignificance(
            @Parameter(description = "测试ID") @PathVariable Long testId,
            @Parameter(description = "转化指标") @RequestParam(defaultValue = "CONVERSION_RATE") String metric) {
        
        Map<String, Object> significance = abTestService.calculateStatisticalSignificance(testId, metric);
        return ResponseEntity.ok(ApiResult.success(significance));
    }
}