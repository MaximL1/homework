package com.mytest.homework.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity representing a jackpot reward in the database.
 */
@Entity
@Table(name = "jackpot_rewards",
       uniqueConstraints = @UniqueConstraint(columnNames = "bet_id"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JackpotReward {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "bet_id", nullable = false)
    private UUID betId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "jackpot_id", nullable = false)
    private UUID jackpotId;

    @Column(name = "jackpot_reward_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal jackpotRewardAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
