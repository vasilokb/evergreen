package aston.lab.employeeserver.data.postgres.repository;

import aston.lab.employeeserver.data.postgres.model.Passport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PassportRepository extends JpaRepository<Passport, UUID> {

}
