package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, UUID> {

    boolean existsByJti(UUID jti);

    @Modifying
    @Query(value = """
            INSERT INTO revoked_token (id, jti, expired_at)
            SELECT :id, :jti, :expiredAt
            WHERE NOT EXISTS (
            SELECT 1 FROM revoked_token WHERE jti = :jti)
            """, nativeQuery = true)
    void saveRevokedTokenIfNotExists(
            @Param("id") UUID id,
            @Param("jti") UUID jti,
            @Param("expiredAt") LocalDateTime expiredAt
    );

}
