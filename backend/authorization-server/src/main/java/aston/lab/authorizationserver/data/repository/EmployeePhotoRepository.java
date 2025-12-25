package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.data.model.EmployeePhoto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmployeePhotoRepository extends JpaRepository<EmployeePhoto, UUID> {
    Optional<EmployeePhoto> findByEmployee(Employee employee);

    Optional<EmployeePhoto> findByEmployee_Id(UUID employeeId);
}
