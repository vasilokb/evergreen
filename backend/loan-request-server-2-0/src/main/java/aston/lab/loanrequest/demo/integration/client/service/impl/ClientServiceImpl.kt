package aston.lab.loanrequest.demo.integration.client.service.impl

import aston.lab.loanrequest.demo.dto.HealthCheckDto
import aston.lab.loanrequest.demo.integration.client.feign.ClientFeignClient
import aston.lab.loanrequest.demo.integration.client.service.ClientService
import org.springframework.stereotype.Service

@Service
class ClientServiceImpl(
    private val clientFeignClient: ClientFeignClient
): ClientService {

    override fun getHealthCheck(check: Boolean): HealthCheckDto {
        return clientFeignClient.getHealthCheck(check)
    }
}