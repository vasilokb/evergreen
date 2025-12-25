package aston.lab.notificationsserver.integration.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(name = "resource-server")
interface ResourceClient {

    @GetMapping("/api/v1/resource")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean?): Boolean
}
