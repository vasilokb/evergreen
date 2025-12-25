package aston.lab.notificationsserver.integration.feign

import org.springframework.stereotype.Component

@Component
data class ConfigFeignClient(

    val clientClient: ClientClient,

    val resourceClient: ResourceClient,

    val orchestratorClient: OrchestratorClient,

    val gatewayClient: GatewayClient,

    val limitClient: LimitClient,

    val loanRequestClient: LoanRequestClient,

    val loanDealClient: LoanDealClient,

    val authorizationClient: AuthorizationClient
)
