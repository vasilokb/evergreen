package aston.lab.authorizationserver.service;

import java.util.UUID;

public interface RevokedTokenService {

    void revokeToken(UUID JWTId);

    boolean isRevoked(UUID JWTId);

}

