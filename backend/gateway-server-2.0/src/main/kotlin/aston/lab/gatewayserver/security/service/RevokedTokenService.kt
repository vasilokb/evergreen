package aston.lab.gatewayserver.security.service

import aston.lab.gatewayserver.security.data.repository.RevokedTokenRepository
import java.util.UUID
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono

@Service
class RevokedTokenService(
    private val revokedTokenRepository: RevokedTokenRepository
) {

    fun isRevoked(jti: UUID): Mono<Boolean> = revokedTokenRepository.existsByJti(jti)
}
