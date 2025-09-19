package com.mytest.homework.service.impl;

import com.mytest.homework.data.dto.BetDto;
import com.mytest.homework.data.entity.Jackpot;
import com.mytest.homework.data.entity.JackpotReward;
import com.mytest.homework.data.entity.Bet;
import com.mytest.homework.repository.JackpotRepository;
import com.mytest.homework.repository.JackpotRewardRepository;
import com.mytest.homework.repository.BetRepository;
import com.mytest.homework.service.JackpotService;
import com.mytest.homework.service.RewardEvaluator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of JackpotService using Strategy Pattern.
 * Follows Single Responsibility Principle - handles jackpot operations only.
 * Follows Open/Closed Principle - extensible for new reward types via strategy pattern.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JackpotServiceImpl implements JackpotService {

    private final JackpotRepository jackpotRepository;
    private final JackpotRewardRepository jackpotRewardRepository;
    private final BetRepository betRepository;
    private final RewardEvaluator rewardEvaluator;

    @Override
    @Transactional
    public BigDecimal evaluateJackpotReward(UUID betId) {
        Optional<Bet> betOpt = betRepository.findById(betId);
        if (betOpt.isEmpty()) {
            log.warn("Bet not found with ID: {}", betId);
            return null;
        }

        Bet bet = betOpt.get();
        Optional<Jackpot> jackpotOpt = jackpotRepository.findById(bet.getJackpotId());

        if (jackpotOpt.isEmpty()) {
            log.warn("Jackpot not found with ID: {}", bet.getJackpotId());
            return null;
        }

        Jackpot jackpot = jackpotOpt.get();

        // Use RewardEvaluator service for testable reward logic
        if (rewardEvaluator.shouldAwardReward(jackpot)) {
            // Winner! Award the jackpot
            BigDecimal rewardAmount = jackpot.getCurrentPoolValue();

            // Reset jackpot to initial value
            jackpot.setCurrentPoolValue(jackpot.getInitialPoolValue());
            jackpotRepository.save(jackpot);

            // Save reward record
            JackpotReward reward = new JackpotReward();
            reward.setBetId(betId);
            reward.setUserId(bet.getUserId());
            reward.setJackpotId(bet.getJackpotId());
            reward.setJackpotRewardAmount(rewardAmount);

            jackpotRewardRepository.save(reward);

            log.info("Jackpot won! Bet: {}, Reward: {}", betId, rewardAmount);
            return rewardAmount;
        }

        log.info("No jackpot reward for bet: {}", betId);
        return null;
    }

    // Note: processJackpotContribution is now handled in BetService
    // This follows Single Responsibility Principle
    @Override
    public void processJackpotContribution(BetDto betDto) {
        // This method is deprecated - contribution processing is now handled in BetService
        // to ensure proper transaction management and business logic flow
        log.warn("processJackpotContribution called directly - this should be handled via BetService");
    }
}
