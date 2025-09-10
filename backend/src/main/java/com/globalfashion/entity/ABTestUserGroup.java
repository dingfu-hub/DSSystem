package com.globalfashion.entity;

import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * A/B测试用户分组实体
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "ab_test_user_groups")
public class ABTestUserGroup extends BaseEntity {

    /**
     * 实验ID
     */
    @Column(name = "test_id", nullable = false)
    private Long testId;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 分组类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "group_type", nullable = false)
    private GroupType groupType;

    /**
     * 分配时间
     */
    @Column(name = "assigned_at", nullable = false)
    @Builder.Default
    private LocalDateTime assignedAt = LocalDateTime.now();

    /**
     * 用户标识符（如设备ID）
     */
    @Column(name = "user_identifier", length = 100)
    private String userIdentifier;

    /**
     * 分组权重
     */
    @Column(name = "group_weight")
    @Builder.Default
    private Double groupWeight = 1.0;

    /**
     * 分组类型枚举
     */
    public enum GroupType {
        CONTROL("对照组"),
        TREATMENT("实验组");

        private final String description;

        GroupType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}