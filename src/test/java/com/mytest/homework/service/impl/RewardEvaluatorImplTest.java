package com.mytest.homework.service.impl;

import com.mytest.homework.data.entity.Jackpot;
import com.mytest.homework.service.strategy.RewardStrategyFactory;
import com.mytest.homework.service.strategy.FixedRewardStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RewardEvaluatorImplTest {

    @Mock
    private RewardStrategyFactory rewardStrategyFactory;

    @Mock
    private Random mockRandom;

    private RewardEvaluatorImpl rewardEvaluator;

    @BeforeEach
    void setUp() {
        rewardEvaluator = new RewardEvaluatorImpl(rewardStrategyFactory, mockRandom);
    }

    @Test
    void shouldAwardReward_WhenRandomValueIsWithinChance() {
        // Given
        Jackpot jackpot = createTestJackpot();
        FixedRewardStrategy strategy = new FixedRewardStrategy();

        when(rewardStrategyFactory.getStrategy(Jackpot.RewardType.FIXED))
                .thenReturn(strategy);
        when(mockRandom.nextDouble()).thenReturn(0.10); // 10% - within 15% chance

        // When
        boolean result = rewardEvaluator.shouldAwardReward(jackpot);

        // Then
        assertTrue(result);
        verify(rewardStrategyFactory).getStrategy(Jackpot.RewardType.FIXED);
        verify(mockRandom).nextDouble();
    }

    @Test
    void shouldNotAwardReward_WhenRandomValueIsOutsideChance() {
        // Given
        Jackpot jackpot = createTestJackpot();
        FixedRewardStrategy strategy = new FixedRewardStrategy();

        when(rewardStrategyFactory.getStrategy(Jackpot.RewardType.FIXED))
                .thenReturn(strategy);
        when(mockRandom.nextDouble()).thenReturn(0.20); // 20% - outside 15% chance

        // When
        boolean result = rewardEvaluator.shouldAwardReward(jackpot);

        // Then
        assertFalse(result);
    }

    @Test
    void shouldAwardReward_WhenRandomValueIsExactlyAtBoundary() {
        // Given
        Jackpot jackpot = createTestJackpot();
        FixedRewardStrategy strategy = new FixedRewardStrategy();

        when(rewardStrategyFactory.getStrategy(Jackpot.RewardType.FIXED))
                .thenReturn(strategy);
        when(mockRandom.nextDouble()).thenReturn(0.15); // 15% - exactly at boundary

        // When
        boolean result = rewardEvaluator.shouldAwardReward(jackpot);

        // Then
        assertTrue(result);
    }

    private Jackpot createTestJackpot() {
        Jackpot jackpot = new Jackpot();
        jackpot.setRewardType(Jackpot.RewardType.FIXED);
        jackpot.setRewardChancePercentage(new BigDecimal("15.00")); // 15% chance
        jackpot.setCurrentPoolValue(new BigDecimal("1000.00"));
        jackpot.setInitialPoolValue(new BigDecimal("1000.00"));
        return jackpot;
    }
}
