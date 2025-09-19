package com.mytest.homework.repository;

import com.mytest.homework.data.entity.JackpotReward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for JackpotReward entity operations.
 */
@Repository
public interface JackpotRewardRepository extends JpaRepository<JackpotReward, UUID> {

    /**
     * Check if a reward already exists for a specific bet ID
     * Used for idempotency to prevent duplicate rewards from processing the same bet multiple times
     */
    boolean existsByBetId(UUID betId);
}
