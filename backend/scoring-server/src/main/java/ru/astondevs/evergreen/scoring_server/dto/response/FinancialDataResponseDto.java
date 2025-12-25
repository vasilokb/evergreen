package ru.astondevs.evergreen.scoring_server.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record FinancialDataResponseDto(

        UUID clientId,

        BigDecimal financialData,

        String status,

        String message

) {

}
