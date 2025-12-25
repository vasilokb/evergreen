package aston.lab.loanrequest.demo.integration.limit.feign

import aston.lab.loanrequest.demo.dto.HealthCheckDto
import aston.lab.loanrequest.demo.integration.limit.dto.request.LimitRequestLoanRequestIds
import aston.lab.loanrequest.demo.integration.limit.dto.response.LimitInfoResponseDto
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(name = "limit-server")
interface LimitFeignClient {

    @GetMapping("/api/v1.0/limit-service/health-check")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean): HealthCheckDto

    @PostMapping("/api/v1.0/limit-service/limit")
    fun getLimitInfo(@RequestBody loanRequestId: LimitRequestLoanRequestIds): List<LimitInfoResponseDto>

}
