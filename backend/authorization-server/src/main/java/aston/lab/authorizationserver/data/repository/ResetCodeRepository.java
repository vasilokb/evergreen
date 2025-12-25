package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.ResetCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ResetCodeRepository extends JpaRepository<ResetCode, UUID> {

    boolean existsByEmailAndCodeAndExpiredAtAfter(String email, String code, LocalDateTime expireAt);

    void deleteByEmailAndCode(String email, String code);

}
