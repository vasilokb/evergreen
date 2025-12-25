package aston.lab.orchestratorserver.integration.limit.feign;

import aston.lab.orchestratorserver.config.FeignConfig;
import aston.lab.orchestratorserver.config.constant.HeaderName;
import aston.lab.orchestratorserver.data.dto.ApprovedAmountResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedRateResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedTermMonthsResponseDto;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceRequestDto;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceResponseDto;
import aston.lab.orchestratorserver.data.dto.LimitDataDto;
import aston.lab.orchestratorserver.data.dto.LimitInfoResponseDto;
import aston.lab.orchestratorserver.data.dto.LoanRequestIdsDto;
import aston.lab.orchestratorserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import feign.Headers;
import feign.Param;
import feign.RequestLine;
import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "limit-server", configuration = FeignConfig.class)
public interface LimitFeignClient {

    @RequestLine("GET /api/v1.0/limit/health-check")
    Boolean getHealthCheck(@Param("check") Boolean check);

    @RequestLine("POST {path}")
    ApprovedAmountResponseDto calculateLimit(
            @Param("path") String path, LoanRequestIdDto loanRequestIdDto);

    @RequestLine("DELETE {path}?loanRequestId={loanRequestId}")
    MessageResponseDto deleteApprovedAmount(
            @Param("path") String path, @Param("loanRequestId") String loanRequestId);

    @RequestLine("POST {path}")
    @Headers(HeaderName.X_SAGA_ID + ": {sagaId}")
    ApprovedTermMonthsResponseDto calculateTerm(
            @Param("path") String path,
            LoanRequestIdDto loanRequestIdDto,
            @Param("sagaId") UUID sagaId);

    @RequestLine("DELETE {path}?loanRequestId={loanRequestId}")
    MessageResponseDto deleteTermMonths(
            @Param("path") String path, @Param("loanRequestId") String loanRequestId);

    @RequestLine("POST {path}")
    @Headers({"X-Saga-ID: {sagaId}", "Content-Type: application/json"})
    ApprovedRateResponseDto calculateRate(
            @Param("sagaId") UUID sagaId,
            @Param("path") String path,
            LoanRequestIdDto loanRequestIdDto);

    @RequestLine("DELETE {path}?loanRequestId={loanRequestId}")
    MessageResponseDto deleteLimitRate(
            @Param("path") String path, @Param("loanRequestId") String loanRequestId);

    @RequestLine("POST /api/v1.0/limit-service/limit")
    List<LimitDataDto> getLimitData(@RequestBody LoanRequestIdsDto requestIds);

    @RequestLine("PATCH {path}")
    CalculateBalanceResponseDto calculateBalance(
            @Param("path") String path, CalculateBalanceRequestDto calculateBalanceRequestDto);

    @RequestLine("POST {path}")
    MessageResponseDto rollbackBalance(
            @Param("path") String path, CalculateBalanceRequestDto calculateBalanceRequestDto);

    @RequestLine("POST /api/v1.0/limit-service/limit")
    List<LimitInfoResponseDto> getLimitInfo(@RequestBody LoanRequestIdsDto requestIds);

    @RequestLine("GET /api/v1.0/limit-service/{limitId}")
    @Headers("X-Request-ID: {requestId}")
    LimitSpecificInfoResponseDto getLimitDocumentInfo(
            @Param("limitId") UUID limitId, @Param("requestId") UUID requestId);
}
