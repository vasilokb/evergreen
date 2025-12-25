package aston.lab.orchestratorserver.integration.currentaccount.feign;

import aston.lab.orchestratorserver.config.FeignConfig;
import aston.lab.orchestratorserver.dto.CurrentAccountInfoResponseDto;
import feign.Headers;
import feign.Param;
import feign.RequestLine;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "current-account-server", configuration = FeignConfig.class)
public interface CurrentAccountFeignClient {

    @RequestLine("GET /api/v1.0/currentaccount-service/currentaccount-info/{curAccId}")
    @Headers("requestId: {requestId}")
    CurrentAccountInfoResponseDto getCurrentAccountInfo(
            @Param("requestId") UUID requestId, @Param("curAccId") UUID curAccId);
}
