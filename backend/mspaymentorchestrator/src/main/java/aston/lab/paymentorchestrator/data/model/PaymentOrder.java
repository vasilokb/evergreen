package aston.lab.paymentorchestrator.data.model;

import aston.lab.paymentorchestrator.data.constant.SourceOrder;
import aston.lab.paymentorchestrator.data.constant.StatusOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Builder
@Entity
@Table(name = "payment_order")
public class PaymentOrder {

    @Id
    @GeneratedValue
    @UuidGenerator
    @EqualsAndHashCode.Include
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", referencedColumnName = "id")
    private ClientInformation client;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "status", nullable = false)
    private StatusOrder status = StatusOrder.READY_TO_CHECK;

    @Column(length = 20, nullable = false)
    @Pattern(regexp = "^[0-9]{20}$", message = "Должен содержать только цифры, состоит из 20 символов")
    private String clientAccount;

    @Column(updatable = false, insertable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @NotNull
    private BigDecimal requestedAmount;

    private UUID dealId;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private SourceOrder source;

    @NotNull
    private String purpose;

    @NotNull
    @Builder.Default
    private boolean isFromKartoteka = false;

}
