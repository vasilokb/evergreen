package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.Passport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PassportRepository extends JpaRepository<Passport, UUID> {
}
