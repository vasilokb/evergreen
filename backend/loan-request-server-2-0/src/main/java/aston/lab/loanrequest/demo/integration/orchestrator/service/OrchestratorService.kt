package aston.lab.loanrequest.demo.integration.orchestrator.service

import aston.lab.loanrequest.demo.dto.HealthCheckDto
import aston.lab.loanrequest.demo.integration.orchestrator.dto.ClientNotificationDto
import aston.lab.loanrequest.demo.integration.orchestrator.dto.LoanRequestApprovalRequestDto
import java.util.*

interface OrchestratorService {

    fun getHealthCheck(check: Boolean): HealthCheckDto

    fun getClientNotificationChannels(clients: List<UUID>, correlationId: UUID): List<ClientNotificationDto>

    fun startLoanRequestApproval(loanRequestApprovalRequestDto: LoanRequestApprovalRequestDto)
}