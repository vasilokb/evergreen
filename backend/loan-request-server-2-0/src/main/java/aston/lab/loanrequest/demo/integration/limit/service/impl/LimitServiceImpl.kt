package aston.lab.loanrequest.demo.integration.limit.service.impl

import aston.lab.loanrequest.demo.dto.HealthCheckDto
import aston.lab.loanrequest.demo.integration.limit.dto.request.LimitRequestLoanRequestIds
import aston.lab.loanrequest.demo.integration.limit.dto.response.LimitInfoResponseDto
import aston.lab.loanrequest.demo.integration.limit.feign.LimitFeignClient
import aston.lab.loanrequest.demo.integration.limit.service.LimitService
import org.springframework.stereotype.Service

@Service
class LimitServiceImpl(
    private val limitFeignClient: LimitFeignClient
): LimitService {

    override fun getHealthCheck(check: Boolean): HealthCheckDto {
        return limitFeignClient.getHealthCheck(check)
    }

    override fun getLimitInfoByLoanRequestIds(loanRequestIds: LimitRequestLoanRequestIds): List<LimitInfoResponseDto> {
        return limitFeignClient.getLimitInfo(loanRequestIds)
    }

}