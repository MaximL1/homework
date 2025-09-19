package com.mytest.homework.service.impl;

import com.mytest.homework.data.dto.BetDto;
import com.mytest.homework.data.entity.Bet;
import com.mytest.homework.data.entity.Jackpot;
import com.mytest.homework.data.mapper.BetMapper;
import com.mytest.homework.repository.BetRepository;
import com.mytest.homework.repository.JackpotContributionRepository;
import com.mytest.homework.repository.JackpotRepository;
import com.mytest.homework.service.strategy.ContributionStrategy;
import com.mytest.homework.service.strategy.ContributionStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BetServiceImplTest {

    @Mock
    private BetRepository betRepository;
    @Mock
    private JackpotRepository jackpotRepository;
    @Mock
    private JackpotContributionRepository jackpotContributionRepository;
    @Mock
    private BetMapper betMapper;
    @Mock
    private ContributionStrategyFactory contributionStrategyFactory;
    @Mock
    private ContributionStrategy contributionStrategy;

    private BetServiceImpl betService;

    @BeforeEach
    void setUp() {
        betService = new BetServiceImpl(
            betRepository,
            jackpotRepository,
            jackpotContributionRepository,
            betMapper,
            contributionStrategyFactory
        );
    }

    @Test
    void processBet_ShouldSkipProcessing_WhenBetAlreadyProcessed() {
        // Given
        BetDto betDto = createTestBetDto();
        when(jackpotContributionRepository.existsByBetId(betDto.getBetId())).thenReturn(true);

        // When
        betService.processBet(betDto);

        // Then - verify no processing happens
        verify(jackpotContributionRepository).existsByBetId(betDto.getBetId());
        verify(jackpotRepository, never()).findById(any());
        verify(betRepository, never()).save(any());
        verifyNoMoreInteractions(jackpotRepository, betRepository);
    }

    @Test
    void processBet_ShouldProcessNormally_WhenBetNotProcessedBefore() {
        // Given
        BetDto betDto = createTestBetDto();
        Jackpot jackpot = createTestJackpot();
        Bet bet = createTestBet();

        when(jackpotContributionRepository.existsByBetId(betDto.getBetId())).thenReturn(false);
        when(jackpotRepository.findById(betDto.getJackpotId())).thenReturn(Optional.of(jackpot));
        when(contributionStrategyFactory.getStrategy(jackpot.getContributionType())).thenReturn(contributionStrategy);
        when(contributionStrategy.calculateContribution(jackpot, betDto.getAmount())).thenReturn(new BigDecimal("10.00"));
        when(betMapper.toEntity(betDto)).thenReturn(bet);
        when(betRepository.save(bet)).thenReturn(bet);

        // When
        betService.processBet(betDto);

        // Then
        verify(jackpotContributionRepository).existsByBetId(betDto.getBetId());
        verify(jackpotRepository).findById(betDto.getJackpotId());
        verify(betRepository).save(bet);
        verify(jackpotRepository).save(jackpot);
        verify(jackpotContributionRepository).save(any());
    }

    private BetDto createTestBetDto() {
        return new BetDto(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.fromString("456b7890-c123-4def-9012-345678901234"),
            new BigDecimal("100.00")
        );
    }

    private Jackpot createTestJackpot() {
        Jackpot jackpot = new Jackpot();
        jackpot.setJackpotId(UUID.fromString("456b7890-c123-4def-9012-345678901234"));
        jackpot.setContributionType(Jackpot.ContributionType.FIXED);
        jackpot.setCurrentPoolValue(new BigDecimal("1000.00"));
        jackpot.setInitialPoolValue(new BigDecimal("1000.00"));
        return jackpot;
    }

    private Bet createTestBet() {
        Bet bet = new Bet();
        bet.setBetId(UUID.randomUUID());
        bet.setAmount(new BigDecimal("100.00"));
        return bet;
    }
}
