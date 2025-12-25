package aston.lab.loanrequest.demo.integration.orchestrator.service.impl

import aston.lab.loanrequest.demo.dto.HealthCheckDto
import aston.lab.loanrequest.demo.integration.orchestrator.dto.ClientNotificationDto
import aston.lab.loanrequest.demo.integration.orchestrator.dto.LoanRequestApprovalRequestDto
import aston.lab.loanrequest.demo.integration.orchestrator.feign.OrchestratorServiceFeignClient
import aston.lab.loanrequest.demo.integration.orchestrator.service.OrchestratorService
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import java.util.*

@Service
class OrchestratorServiceImpl(
    private val orchestratorServiceFeignClient: OrchestratorServiceFeignClient,
): OrchestratorService {

    override fun getHealthCheck(check: Boolean): HealthCheckDto {
        return orchestratorServiceFeignClient.getHealthCheck(check)
    }

    override fun getClientNotificationChannels(clients: List<UUID>, correlationId: UUID): List<ClientNotificationDto> {
        return orchestratorServiceFeignClient.getClientNotificationChannels(clients, correlationId)
    }

    @Async
    override fun startLoanRequestApproval(loanRequestApprovalRequestDto: LoanRequestApprovalRequestDto) {
        orchestratorServiceFeignClient.sendLoanRequestForApproval(loanRequestApprovalRequestDto)
    }

}