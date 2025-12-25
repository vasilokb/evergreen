package aston.lab.gatewayserver.security.provider

import aston.lab.gatewayserver.config.JwtProperties
import aston.lab.gatewayserver.security.exception.TokenInvalidException
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import com.auth0.jwt.exceptions.TokenExpiredException
import com.auth0.jwt.interfaces.DecodedJWT
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono

@Component
class JwtTokenProvider(
    private val jwtProperties: JwtProperties
) {

    private fun algorithm(): Algorithm = Algorithm.HMAC256(jwtProperties.secret)

    //Потом можно будет добавить другие виды токенов
    fun validateAccessToken(token: String): Mono<DecodedJWT> {
        return validateToken(token, "ACCESS")
    }

    private fun validateToken(token: String, tokenType: String): Mono<DecodedJWT> {
        return Mono.fromCallable {
            JWT
                .require(algorithm())
                .withClaim("type", tokenType)
                .build()
                .verify(token)
        }
            .onErrorMap(TokenExpiredException::class.java) { it }
            .onErrorMap(JWTVerificationException::class.java) { TokenInvalidException() }
            .subscribeOn(reactor.core.scheduler.Schedulers.parallel())
    }
}
