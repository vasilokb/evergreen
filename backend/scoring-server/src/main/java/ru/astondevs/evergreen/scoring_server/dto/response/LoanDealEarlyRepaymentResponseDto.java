package ru.astondevs.evergreen.scoring_server.dto.response;

import java.util.List;
import java.util.UUID;

public record LoanDealEarlyRepaymentResponseDto(

        UUID clientId,

        List<LoanData> loanList

) {

    public record LoanData(

            String creditNumber,

            Integer loanTerm,

            Integer realLoanTerm

    ) {

    }

}
