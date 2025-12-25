package aston.lab.paymentorchestrator.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Builder
@Entity
@Table(name = "client_information")
public class ClientInformation {

    @Id
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(length = 30, nullable = false)
    private String bankName;

    @Column(length = 9, nullable = false)
    private String bic;

    @Column(length = 9, nullable = false)
    private String kpp;

    @NotNull
    private String clientName;

    @Column(length = 12, nullable = false)
    @Pattern(regexp = "\\d{10}|\\d{12}", message = "Должен содержать 10 или 12 цифр")
    private String inn;

    @Column(length = 15, nullable = false)
    @Pattern(regexp = "\\d{13}|\\d{15}", message = "Должен содержать 13 или 15 цифр")
    private String ogrn;

    @Column(length = 15, nullable = false)
    private String okved;

}
