package com.mytest.homework.repository;

import com.mytest.homework.data.entity.Jackpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for Jackpot entity operations.
 */
@Repository
public interface JackpotRepository extends JpaRepository<Jackpot, UUID> {
}
