package aston.lab.orchestratorserver.integration.loandeal.feign;

import aston.lab.orchestratorserver.config.FeignConfig;
import aston.lab.orchestratorserver.dto.LoanDealInfoResponseDto;
import feign.Param;
import feign.RequestLine;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "loandeal-server", configuration = FeignConfig.class)
public interface LoanDealFeignClient {

    @RequestLine("GET /api/v1.0/loandeal-service/{dealId}")
    LoanDealInfoResponseDto getLoanDealInfo(@Param("dealId") UUID dealId);
}
