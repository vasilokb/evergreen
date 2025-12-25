package aston.lab.currentaccount.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bank_details")
public class BankDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "bank_details_id", nullable = false)
    private UUID bankDetailsId;

    @Column(name = "bank_name", nullable = false)
    private String bankName;

    @Column(name = "address", nullable = false)
    private String address;

    @Column(name = "bic", nullable = false, length = 9)
    private String bic;

    @Column(name = "kpp", nullable = false, length = 9)
    private String kpp;

    @Column(name = "inn", nullable = false, length = 12)
    private String inn;

    @Column(name = "swift_code", nullable = false, length = 3)
    private String swiftCode;

}
