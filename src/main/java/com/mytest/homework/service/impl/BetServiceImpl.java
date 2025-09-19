package com.mytest.homework.service.impl;

import com.mytest.homework.data.dto.BetDto;
import com.mytest.homework.data.entity.Bet;
import com.mytest.homework.data.entity.Jackpot;
import com.mytest.homework.data.entity.JackpotContribution;
import com.mytest.homework.data.mapper.BetMapper;
import com.mytest.homework.exception.JackpotException;
import com.mytest.homework.repository.BetRepository;
import com.mytest.homework.repository.JackpotContributionRepository;
import com.mytest.homework.repository.JackpotRepository;
import com.mytest.homework.service.BetService;
import com.mytest.homework.service.strategy.ContributionStrategy;
import com.mytest.homework.service.strategy.ContributionStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Service for bet processing following SOLID principles.
 * Single Responsibility: Only handles bet processing logic
 * Open/Closed: Extensible via strategy pattern for new contribution types
 * Liskov Substitution: Uses interfaces for dependencies
 * Interface Segregation: Depends only on needed interfaces
 * Dependency Inversion: Depends on abstractions, not concretions
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BetServiceImpl implements BetService {

    private final BetRepository betRepository;
    private final JackpotRepository jackpotRepository;
    private final JackpotContributionRepository jackpotContributionRepository;
    private final BetMapper betMapper;
    private final ContributionStrategyFactory contributionStrategyFactory;

    @Override
    @Transactional
    public void processBet(BetDto betDto) {
        log.info("Processing bet: {}", betDto.getBetId());

        // Idempotency check - prevent duplicate processing from Kafka retries
        if (jackpotContributionRepository.existsByBetId(betDto.getBetId())) {
            log.warn("Bet {} already processed, skipping to prevent duplicate contribution", betDto.getBetId());
            return;
        }

        // 1. Validate jackpot exists (requirement: bet must contribute to matching jackpot)
        Jackpot jackpot = validateAndGetJackpot(betDto.getJackpotId());

        // 2. Calculate contribution using strategy pattern
        ContributionStrategy strategy = contributionStrategyFactory.getStrategy(jackpot.getContributionType());
        BigDecimal contributionAmount = strategy.calculateContribution(jackpot, betDto.getAmount());

        // 3. Save bet only after successful jackpot validation
        Bet savedBet = saveBet(betDto);

        // 4. Process jackpot contribution
        processJackpotContribution(savedBet, jackpot, contributionAmount);

        log.info("Successfully processed bet: {} with contribution: {}", betDto.getBetId(), contributionAmount);
    }

    private Jackpot validateAndGetJackpot(java.util.UUID jackpotId) {
        Optional<Jackpot> jackpotOpt = jackpotRepository.findById(jackpotId);
        if (jackpotOpt.isEmpty()) {
            throw new JackpotException("Jackpot not found with ID: " + jackpotId + ". Bet cannot be processed.");
        }
        return jackpotOpt.get();
    }

    private Bet saveBet(BetDto betDto) {
        Bet bet = betMapper.toEntity(betDto);
        Bet savedBet = betRepository.save(bet);
        log.info("Saved bet to database: {}", savedBet.getBetId());
        return savedBet;
    }

    private void processJackpotContribution(Bet bet, Jackpot jackpot, BigDecimal contributionAmount) {
        // Update jackpot pool
        BigDecimal newPoolValue = jackpot.getCurrentPoolValue().add(contributionAmount);
        jackpot.setCurrentPoolValue(newPoolValue);
        jackpotRepository.save(jackpot);

        // Save contribution record (as per requirements)
        JackpotContribution contribution = createJackpotContribution(bet, jackpot, contributionAmount, newPoolValue);
        jackpotContributionRepository.save(contribution);

        log.info("Processed jackpot contribution - Bet: {}, Contribution: {}, New Pool: {}",
                bet.getBetId(), contributionAmount, newPoolValue);
    }

    private JackpotContribution createJackpotContribution(Bet bet, Jackpot jackpot, BigDecimal contributionAmount, BigDecimal newPoolValue) {
        JackpotContribution contribution = new JackpotContribution();
        contribution.setBetId(bet.getBetId());
        contribution.setUserId(bet.getUserId());
        contribution.setJackpotId(bet.getJackpotId());
        contribution.setStakeAmount(bet.getAmount()); // Full bet amount as stake
        contribution.setContributionAmount(contributionAmount); // Calculated contribution
        contribution.setCurrentJackpotAmount(newPoolValue);
        return contribution;
    }
}
