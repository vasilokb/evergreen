package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.config.JwtProperties;
import aston.lab.authorizationserver.data.model.RevokedToken;
import aston.lab.authorizationserver.data.repository.RevokedTokenRepository;
import aston.lab.authorizationserver.service.RevokedTokenService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class RevokedTokenServiceImpl implements RevokedTokenService {

    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtProperties jwtConfig;

    @Override
    @Transactional
    public void revokeToken(UUID JWTId) {
        LocalDateTime expiredAt = LocalDateTime.now().plusSeconds(jwtConfig.getRefreshTokenExpiration());

        revokedTokenRepository.saveRevokedTokenIfNotExists(
                UUID.randomUUID(),
                JWTId,
                expiredAt
        );
    }

    @Override
    public boolean isRevoked(UUID JWTId) {
        return revokedTokenRepository.existsByJti(JWTId);
    }

}
