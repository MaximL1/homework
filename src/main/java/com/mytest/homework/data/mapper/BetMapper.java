package com.mytest.homework.data.mapper;

import com.mytest.homework.data.dto.BetDto;
import com.mytest.homework.data.entity.Bet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface BetMapper {
    BetMapper INSTANCE = Mappers.getMapper(BetMapper.class);

    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    Bet toEntity(BetDto betDto);

    BetDto toDto(Bet bet);
}
