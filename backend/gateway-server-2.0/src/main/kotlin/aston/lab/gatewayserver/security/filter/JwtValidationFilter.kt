package aston.lab.gatewayserver.security.filter

import aston.lab.gatewayserver.security.dto.request.ValidateTokenRequestDto
import aston.lab.gatewayserver.security.exception.TokenInvalidException
import aston.lab.gatewayserver.security.provider.JwtTokenProvider
import aston.lab.gatewayserver.security.service.RevokedTokenService
import com.auth0.jwt.exceptions.TokenExpiredException
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.core.Ordered
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.server.reactive.ServerHttpRequestDecorator
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.HandlerStrategies
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets
import java.util.UUID

@Component
class JwtValidationFilter(
    private val jwtTokenProvider: JwtTokenProvider,
    private val revokedTokenService: RevokedTokenService,
    private val objectMapper: ObjectMapper
) : GlobalFilter, Ordered {

    override fun filter(exchange: ServerWebExchange, chain: GatewayFilterChain): Mono<Void> =
        when {
            //Пути где нужна валидации токена
            !exchange.request.uri.path.startsWith(TOKEN_VALIDATE_PATH) ->
                chain.filter(exchange)
            else -> validateRequest(exchange, chain)
        }

    private fun validateRequest(exchange: ServerWebExchange, chain: GatewayFilterChain): Mono<Void> {
        val serverRequest = ServerRequest.create(exchange, HandlerStrategies.withDefaults().messageReaders())

        return serverRequest.bodyToMono(ValidateTokenRequestDto::class.java)
            .flatMap { dto ->
                jwtTokenProvider.validateAccessToken(dto.accessToken)
                    .flatMap { decodedJwt ->
                        Mono.justOrEmpty(decodedJwt.id)
                            .flatMap { jti -> revokedTokenService.isRevoked(UUID.fromString(jti)) }
                            .map { revoked -> !revoked }
                            .defaultIfEmpty(false)
                            .filter { it }
                            .switchIfEmpty(unauthorized(exchange, "Токен отозван или неверен")
                                .then(Mono.empty()))
                            .flatMap { continueRequestWithBody(exchange, chain, objectMapper.writeValueAsBytes(dto)) }
                    }
            }
            .onErrorResume { ex ->
                val message = when (ex) {
                    is TokenExpiredException -> "У токена истек срок жизни"
                    is TokenInvalidException -> "Неправильный токен"
                    else -> "Ошибка валидации токена: ${ex.message}"
                }
                unauthorized(exchange, message)
            }
    }

    private fun unauthorized(exchange: ServerWebExchange, message: String): Mono<Void> =
        exchange.response.run {
            statusCode = HttpStatus.UNAUTHORIZED
            headers.contentType = MediaType.TEXT_PLAIN
            val buffer = bufferFactory().wrap(message.toByteArray(StandardCharsets.UTF_8))
            writeWith(Mono.just(buffer))
        }

    private fun continueRequestWithBody(
        exchange: ServerWebExchange,
        chain: GatewayFilterChain,
        bytes: ByteArray
    ): Mono<Void> {
        val decoratedRequest = object : ServerHttpRequestDecorator(exchange.request) {
            override fun getHeaders(): HttpHeaders =
                HttpHeaders().apply {
                    putAll(super.getHeaders())
                    if (!containsKey(HttpHeaders.CONTENT_TYPE)) {
                        contentType = MediaType.APPLICATION_JSON
                    }
                    contentLength = bytes.size.toLong()
                }

            override fun getBody(): Flux<DataBuffer> =
                Flux.just(exchange.response.bufferFactory().wrap(bytes))
        }
        return chain.filter(exchange.mutate().request(decoratedRequest).build())
    }

    override fun getOrder(): Int = -1

    companion object {
        private const val TOKEN_VALIDATE_PATH = "/api/auth/v1.0/token/validate"
    }
}
