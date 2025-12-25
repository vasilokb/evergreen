package aston.lab.currentaccount.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "client_account")
public class ClientAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(name = "name_client", nullable = false)
    private String nameClient;

    @Column(name = "inn_client",nullable = false, unique = true, length = 12)
    private String innClient;

    @Column(name = "ogrn_client", nullable = false, unique = true, length = 15)
    private String ogrnClient;

    @Column(name = "okved_client", nullable = false, length = 15)
    private String okvedClient;

    @OneToMany(mappedBy = "clientAccount", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<BankAccount> bankAccounts;

}

