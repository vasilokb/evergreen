package aston.lab.notificationsserver.integration.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(name = "orchestrator-server")
interface OrchestratorClient {

    @GetMapping("/api/v1/orchestrator")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean?): Boolean
}
