package com.mytest.homework.repository;

import com.mytest.homework.data.entity.JackpotContribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for JackpotContribution entity operations.
 */
@Repository
public interface JackpotContributionRepository extends JpaRepository<JackpotContribution, UUID> {

    /**
     * Check if a contribution already exists for a specific bet ID
     * Used for idempotency to prevent duplicate contributions from Kafka replays
     */
    boolean existsByBetId(UUID betId);
}
