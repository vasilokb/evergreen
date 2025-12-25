package aston.lab.loanrequest.data.model;

import aston.lab.loanrequest.data.constant.FormOwnership;
import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.converter.FormOwnershipConverter;
import aston.lab.loanrequest.data.converter.PurposeConverter;
import aston.lab.loanrequest.data.converter.StatusConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "loan_request")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanRequest {

    @Id
    @Column(name = "request_id")
    private UUID requestId;

    @Column(name = "main_request_id", nullable = false)
    private Long mainRequestId;

    @Column(name = "create_date")
    private OffsetDateTime createDate;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "term_months", nullable = false)
    private short termMonths;

    @Convert(converter = PurposeConverter.class)
    @Column(name = "purpose", nullable = false)
    private Purpose purpose;

    @Column(name = "manager_id", nullable = false)
    private UUID managerId;

    @Column(name = "close_date")
    private OffsetDateTime closeDate;

    @Convert(converter = StatusConverter.class)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "pledge", nullable = false)
    private String pledge;

    @Column(name = "comment")
    private String comment;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(name = "name_client", nullable = false)
    private String nameClient;

    @Convert(converter = FormOwnershipConverter.class)
    @Column(name = "form_ownership", nullable = false)
    private FormOwnership formOwnership;

    @Column(name = "inn_client", nullable = false)
    private String innClient;

    @Column(name = "ogrn_client", nullable = false)
    private String ogrnClient;

    @Column(name = "okved_client", nullable = false)
    private String okvedClient;
}
