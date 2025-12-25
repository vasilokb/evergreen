package aston.lab.loandealserver.controller

import aston.lab.loandealserver.controller.feign.LoanRequestFeignClient
import aston.lab.loandealserver.dto.HealthCheckDto
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthCheckController
@Autowired
constructor(private val loanRequestFeignClient: LoanRequestFeignClient) {

    private val log = LoggerFactory.getLogger(HealthCheckController::class.java)

    @GetMapping("/api/v1.0/loan-deal/health-check")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean): HealthCheckDto {
        log.info("Получен запрос getHealthCheck boolean: {}", check)
        val loanRequestCheck = !check || healthCheck
        return HealthCheckDto(loanRequestCheck)
    }

    private val healthCheck: Boolean
        get() {
            try {
                loanRequestFeignClient.getHealthCheck(false)
            } catch (e: Exception) {
                return false
            }
            return true
        }
}
