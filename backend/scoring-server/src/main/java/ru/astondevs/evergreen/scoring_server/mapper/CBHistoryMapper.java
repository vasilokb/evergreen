package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.data.model.CBHistory;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import java.math.BigDecimal;
import java.time.LocalDate;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CBHistoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "client", source = "client")
    @Mapping(target = "openLoans", source = "openLoans")
    @Mapping(target = "totalDebt", source = "totalDebt")
    @Mapping(target = "overdue", source = "overdue")
    @Mapping(target = "averageLoanTerm", source = "averageLoanTerm")
    @Mapping(target = "debtIncomeRatio", source = "debtIncomeRatio")
    CBHistory toEntity(Client client, Integer openLoans, BigDecimal totalDebt, Boolean overdue,
                       LocalDate averageLoanTerm, BigDecimal debtIncomeRatio);

}
