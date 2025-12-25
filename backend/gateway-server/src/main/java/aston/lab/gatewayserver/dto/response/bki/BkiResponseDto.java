package aston.lab.gatewayserver.dto.response.bki;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Builder;
import java.time.LocalDate;
import java.util.List;

@Builder
@XmlAccessorType(XmlAccessType.FIELD)
public record BkiResponseDto(

        @XmlElement
        Client client,

        @XmlElement(name = "paymentCount")
        CreditList activeCredits,

        @XmlElement(name = "paymentCount")
        CreditList closedCredits
) {

    @XmlAccessorType(XmlAccessType.FIELD)
    public record Client(

            @XmlElement(name = "companyName")
            String companyName,

            @XmlElement(name = "INN")
            String inn,

            @XmlElement(name = "requestDate")
            String requestDate
    ) {

    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public record CreditList(

            @XmlElement(name = "credit")
            List<Credit> creditList
    ) {

    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public record Credit(

            @XmlElement
            Integer amountRemaining,

            @XmlElement
            LocalDate startDate,

            @XmlElement
            Integer totalAmount,

            @XmlElement
            Integer paidAmount,

            @XmlElement(required = false)
            Payments payments,

            @XmlElement
            Overdue overdue,

            @XmlElement(required = false)
            LocalDate closeDate
    ) {

    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public record Payments(

            @XmlElement(name = "paymentCount")
            Integer paymentCount,

            @XmlElement(name = "plannedPayments")
            Integer plannedPayments
    ) {

    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public record Overdue(
            @XmlElement
            Integer overdueDays,

            @XmlElement
            String overdueStatus
    ) {

    }
}
