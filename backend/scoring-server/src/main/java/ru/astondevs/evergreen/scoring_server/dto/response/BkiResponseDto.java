package ru.astondevs.evergreen.scoring_server.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import java.time.LocalDate;
import java.util.List;

@Builder
public record BkiResponseDto(

        Client client,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        CreditList activeCredits,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        CreditList closedCredits
) {

    public record Client(

            String companyName,

            String inn,

            String requestDate
    ) {

    }

    public record CreditList(

            List<Credit> creditList

    ) {

    }

    public record Credit(

            Integer amountRemaining,

            LocalDate startDate,

            Integer totalAmount,

            Integer paidAmount,

            @JsonInclude(JsonInclude.Include.NON_NULL)
            Payments payments,

            Overdue overdue,

            @JsonInclude(JsonInclude.Include.NON_NULL)
            LocalDate closeDate,

            String creditNumber
    ) {

    }

    public record Payments(

            Integer paymentCount,

            Integer plannedPayments
    ) {

    }

    public record Overdue(

            Integer overdueDays,

            String overdueStatus
    ) {

    }

}
