package aston.lab.notificationsserver.integration.feign

import aston.lab.notificationsserver.dto.response.HealthCheckDto
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(name = "loanrequest-server")
interface LoanRequestClient {

    @GetMapping("/api/v1/loan-request/health-check")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean?): HealthCheckDto
}
