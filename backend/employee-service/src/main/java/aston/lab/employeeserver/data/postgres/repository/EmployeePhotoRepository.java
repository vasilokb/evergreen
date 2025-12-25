package aston.lab.employeeserver.data.postgres.repository;

import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface EmployeePhotoRepository extends JpaRepository<EmployeePhoto, UUID> {

    Optional<EmployeePhoto> findByEmployeeId(UUID employeeId);

}
