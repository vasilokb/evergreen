package aston.lab.clientserver.data.repository;

import aston.lab.clientserver.data.model.ClientRepresentative;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClientRepresentativeRepository extends JpaRepository<ClientRepresentative, UUID> {
}
