package aston.lab.notificationsserver.integration.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(name = "authorization-server")
interface AuthorizationClient {

    @GetMapping("/api/v1/authorization")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean?): Boolean

    @PostMapping("/auth/v1.0/validate-token")
    fun validateToken()
}
