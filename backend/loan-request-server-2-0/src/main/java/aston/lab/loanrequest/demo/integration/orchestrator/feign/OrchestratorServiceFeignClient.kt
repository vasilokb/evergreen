package aston.lab.loanrequest.demo.integration.orchestrator.feign

import aston.lab.loanrequest.demo.dto.HealthCheckDto
import aston.lab.loanrequest.demo.integration.orchestrator.dto.ClientNotificationDto
import aston.lab.loanrequest.demo.integration.orchestrator.dto.LoanRequestApprovalRequestDto
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import java.util.UUID

@FeignClient(name = "orchestrator-server")
interface OrchestratorServiceFeignClient {

    @GetMapping("/api/v1.0/orchestrator/health-check")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean): HealthCheckDto


    @PostMapping("/api/v1.0/orchestrator/start-approval")
    fun sendLoanRequestForApproval(loanRequestApprovalRequestDto: LoanRequestApprovalRequestDto)

    @GetMapping("/api/v1.0/orchestrator/channel_notification")
    fun getClientNotificationChannels(
        @RequestBody clients: List<UUID>,
        @RequestHeader("X-Request-ID") requestId: UUID,
    ): List<ClientNotificationDto>
}