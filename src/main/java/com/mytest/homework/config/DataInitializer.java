package com.mytest.homework.config;

import com.mytest.homework.data.entity.Jackpot;
import com.mytest.homework.repository.JackpotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Initializes default jackpots for testing with higher win chances.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final JackpotRepository jackpotRepository;

    @Override
    public void run(String... args) throws Exception {
        // Check if jackpots already exist
        if (jackpotRepository.count() == 0) {
            createDefaultJackpots();
            log.info("Default jackpots created for testing");
        } else {
            log.info("Jackpots already exist, skipping initialization");
        }
    }

    private void createDefaultJackpots() {
        // Default jackpot with high win chance for testing
        Jackpot defaultJackpot = new Jackpot();
        defaultJackpot.setJackpotId(UUID.fromString("456b7890-c123-4def-9012-345678901234"));
        defaultJackpot.setInitialPoolValue(new BigDecimal("1000.00"));
        defaultJackpot.setCurrentPoolValue(new BigDecimal("1000.00"));
        defaultJackpot.setContributionType(Jackpot.ContributionType.FIXED);
        defaultJackpot.setContributionPercentage(new BigDecimal("10.00")); // 10% of bet amount
        defaultJackpot.setRewardType(Jackpot.RewardType.FIXED);
        defaultJackpot.setRewardChancePercentage(new BigDecimal("15.00")); // 15% chance to win (1 in 6-7 bets)

        jackpotRepository.save(defaultJackpot);

        // High frequency jackpot for very fast testing
        Jackpot highFrequencyJackpot = new Jackpot();
        highFrequencyJackpot.setJackpotId(UUID.fromString("789e1234-f567-89ab-cdef-012345678901"));
        highFrequencyJackpot.setInitialPoolValue(new BigDecimal("500.00"));
        highFrequencyJackpot.setCurrentPoolValue(new BigDecimal("500.00"));
        highFrequencyJackpot.setContributionType(Jackpot.ContributionType.FIXED);
        highFrequencyJackpot.setContributionPercentage(new BigDecimal("15.00")); // 15% of bet amount
        highFrequencyJackpot.setRewardType(Jackpot.RewardType.FIXED);
        highFrequencyJackpot.setRewardChancePercentage(new BigDecimal("25.00")); // 25% chance to win (1 in 4 bets)

        jackpotRepository.save(highFrequencyJackpot);

        log.info("Created default jackpot with 15% win chance: {}", defaultJackpot.getJackpotId());
        log.info("Created high-frequency jackpot with 25% win chance: {}", highFrequencyJackpot.getJackpotId());
    }
}
