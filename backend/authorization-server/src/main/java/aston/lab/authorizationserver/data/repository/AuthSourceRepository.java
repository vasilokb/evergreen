package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.AuthSource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthSourceRepository extends JpaRepository<AuthSource, UUID> {

    Optional<AuthSource> findByIpAddressAndDeviceIdAndEmployeeId(String ipAddress, UUID deviceId, UUID employeeId);

    List<AuthSource> findByEmployeeId(UUID employeeId);

    boolean existsByIpAddress(String ipAddress);

    boolean existsByDeviceId(UUID deviceId);

}
