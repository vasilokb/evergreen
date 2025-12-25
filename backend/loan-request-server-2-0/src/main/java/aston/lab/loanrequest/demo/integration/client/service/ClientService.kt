package aston.lab.loanrequest.demo.integration.client.service

import aston.lab.loanrequest.demo.dto.HealthCheckDto

interface ClientService {

    fun getHealthCheck(check: Boolean): HealthCheckDto

}