package aston.lab.currentaccount.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "currency")
public class Currency {

    @Id
    @Column(name = "code_currency", nullable = false, length = 3, columnDefinition = "BPCHAR(3)")
    private String codeCurrency;

    @Column(name = "title", nullable = false, length = 128)
    private String title;

}
