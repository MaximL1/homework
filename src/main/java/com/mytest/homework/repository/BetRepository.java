package com.mytest.homework.repository;

import com.mytest.homework.data.entity.Bet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for Bet entity operations.
 * Extends JpaRepository to provide CRUD operations.
 */
@Repository
public interface BetRepository extends JpaRepository<Bet, UUID> {
}
