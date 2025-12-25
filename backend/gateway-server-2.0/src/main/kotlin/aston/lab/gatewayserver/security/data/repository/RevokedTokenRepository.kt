package aston.lab.gatewayserver.security.data.repository

import aston.lab.gatewayserver.security.data.model.RevokedToken
import org.springframework.data.repository.reactive.ReactiveCrudRepository
import reactor.core.publisher.Mono
import java.util.UUID

interface RevokedTokenRepository : ReactiveCrudRepository<RevokedToken, UUID> {

    fun existsByJti(jti: UUID): Mono<Boolean>
}
