package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.AuthSource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthSourceRepository extends JpaRepository<AuthSource, UUID> {

    Optional<AuthSource> findByIpAddressAndDeviceIdAndAccountId(String ipAddress, UUID deviceId, UUID accountId);

    List<AuthSource> findByAccountId(UUID accountId);

    boolean existsByIpAddress(String ipAddress);

    boolean existsByDeviceId(UUID deviceId);

    List<AuthSource> findByAccount_EmployeeId(UUID employeeId);
}

