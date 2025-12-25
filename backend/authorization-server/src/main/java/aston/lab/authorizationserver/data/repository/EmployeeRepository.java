package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {

    boolean existsByAccount_Login(String email);

    List<Employee> findByIsDeletedTrueAndEndDateBefore(LocalDate thresholdDate);

    Page<Employee> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);

    Optional<Employee> findByIdAndIsDeletedIsFalse(UUID id);
}
