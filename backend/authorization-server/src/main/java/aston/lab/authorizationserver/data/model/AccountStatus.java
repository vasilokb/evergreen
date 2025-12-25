package aston.lab.authorizationserver.data.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

import java.util.UUID;

@Entity
@Table(name = "account_status")
@Getter
@Setter
public class AccountStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String status;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted;

}