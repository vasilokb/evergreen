package aston.lab.loandealserver.controller.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(name = "loan-request-server")
interface LoanRequestFeignClient {

    @GetMapping("/api/vi/loan-request/health-check")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean): Boolean
}
