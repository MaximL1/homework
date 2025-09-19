package com.mytest.homework.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity representing a jackpot in the database.
 */
@Entity
@Table(name = "jackpots")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Jackpot {

    @Id
    @Column(name = "jackpot_id")
    private UUID jackpotId;

    @Column(name = "initial_pool_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal initialPoolValue;

    @Column(name = "current_pool_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal currentPoolValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "contribution_type", nullable = false)
    private ContributionType contributionType;

    @Column(name = "contribution_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal contributionPercentage;

    @Column(name = "contribution_decay_rate", precision = 5, scale = 2)
    private BigDecimal contributionDecayRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "reward_type", nullable = false)
    private RewardType rewardType;

    @Column(name = "reward_chance_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal rewardChancePercentage;

    @Column(name = "reward_chance_increase_rate", precision = 5, scale = 2)
    private BigDecimal rewardChanceIncreaseRate;

    @Column(name = "reward_chance_pool_limit", precision = 19, scale = 2)
    private BigDecimal rewardChancePoolLimit;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version")
    private Long version;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (currentPoolValue == null) {
            currentPoolValue = initialPoolValue;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ContributionType {
        FIXED, VARIABLE
    }

    public enum RewardType {
        FIXED, VARIABLE
    }
}
