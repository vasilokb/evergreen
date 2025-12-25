package aston.lab.loanrequest.demo.integration.limit.service

import aston.lab.loanrequest.demo.dto.HealthCheckDto
import aston.lab.loanrequest.demo.integration.limit.dto.request.LimitRequestLoanRequestIds
import aston.lab.loanrequest.demo.integration.limit.dto.response.LimitInfoResponseDto

interface LimitService {

    fun getHealthCheck(check: Boolean): HealthCheckDto

    fun getLimitInfoByLoanRequestIds(loanRequestIds: LimitRequestLoanRequestIds): List<LimitInfoResponseDto>

}