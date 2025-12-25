package aston.lab.loanrequest.demo.integration.client.feign

import aston.lab.loanrequest.demo.dto.HealthCheckDto
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(name = "client-server")
interface ClientFeignClient {

    @GetMapping("/api/v1.0/client-service/health-check")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean): HealthCheckDto

}