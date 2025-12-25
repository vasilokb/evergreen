package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountHistoryResponseDto;
import java.math.BigDecimal;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountHistoryMapper {

    @Mapping(target = "clientId", source = "clientId")
    @Mapping(target = "accountHistory", source = "result")
    @Mapping(target = "status", constant = "success")
    @Mapping(target = "message", constant = "История операций по счетам рассчитана и сохранена в базе данных")
    AccountHistoryResponseDto toAccountHistoryResponseDto(UUID clientId, BigDecimal result);

}
