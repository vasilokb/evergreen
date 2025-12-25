package aston.lab.gatewayserver.controller

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthCheckController {

    private val log = LoggerFactory.getLogger(javaClass)

    @GetMapping("/health")
    fun getHealthCheck(): Boolean {
        log.info("Получен запрос healthCheck")
        return true
    }
}
