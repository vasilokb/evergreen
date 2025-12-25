package aston.lab.orchestratorserver.integration.loanrequest.feign;

import aston.lab.orchestratorserver.config.FeignConfig;
import aston.lab.orchestratorserver.config.constant.HeaderName;
import aston.lab.orchestratorserver.data.dto.LoanRequestDataDto;
import aston.lab.orchestratorserver.data.dto.SubRequestDto;
import aston.lab.orchestratorserver.data.dto.SubRequestResponseDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.dto.GetRequestsFilterRequestDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.LoanRequestInfoResponseDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import aston.lab.orchestratorserver.dto.SubRequestInfoResponseDto;
import aston.lab.orchestratorserver.dto.UpdateStatusRequestDto;
import aston.lab.orchestratorserver.dto.UpdateStatusesDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.ApprovedStatusResponseDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.LoanRequestInfoDto;
import feign.Headers;
import feign.Param;
import feign.QueryMap;
import feign.RequestLine;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "loanrequest-server", configuration = FeignConfig.class)
public interface LoanRequestFeignClient {

    @RequestLine("GET /api/v1.0/loanrequest-service/health-check")
    Boolean getHealthCheck(@Param("check") Boolean check);

    @RequestLine("POST {path}")
    ApprovedStatusResponseDto updateStatus(
            @Param("path") String path, LoanRequestIdDto loanRequestIdDto);

    @RequestLine("DELETE {path}?loanRequestId={loanRequestId}")
    @Headers(HeaderName.X_SAGA_ID + ": {sagaId}")
    MessageResponseDto abortUpdateStatus(
            @Param("path") String path,
            @Param("loanRequestId") String loanRequestId,
            @Param("sagaId") UUID sagaId);

    @RequestLine("PATCH /api/v1.0/loanrequest-service/change-statuses")
    ResponseEntity<Void> setRejectedStatuses(
            @Valid @RequestBody UpdateStatusesDto updateStatusesDto);

    @RequestLine("GET /api/v1.0/loanrequest-service/search/{requestId}")
    Optional<LoanRequestDataDto> getLoanRequestData(@Param("requestId") UUID requestId);

    @RequestLine("POST {path}")
    SubRequestResponseDto createSubRequest(@Param("path") String path, SubRequestDto subRequestDto);

    @RequestLine("DELETE {path}?subRequestId={subRequestId}")
    MessageResponseDto cancelSubRequestCreate(
            @Param("path") String path, @Param("subRequestId") String subRequestId);

    @RequestLine("POST /api/v1.0/loanrequest-service/status/update")
    MessageResponseDto updateLoanRequestStatus(UpdateStatusRequestDto updateStatusRequestDto);

    @RequestLine("POST /api/v1.0/loanrequest-service/request_data_message")
    List<LoanRequestInfoDto> getLoanRequestInfoByIds(@RequestBody List<UUID> requestIds);

    @RequestLine("POST /api/v1.0/loanrequest-service/request_data_client")
    @Headers(HeaderName.X_REQUEST_ID + ": {requestId}")
    ClientIdDto getClientIdBySubRequestId(
            @RequestBody SubRequestIdDto subRequestIdDto, @Param("requestId") UUID requestId);

    @RequestLine("GET /api/v1.0/loanrequest-service/loanrequest")
    LoanRequestInfoResponseDto getFilteredLoanRequestInfo(
            @QueryMap GetRequestsFilterRequestDto getRequestsFilterRequestDto);

    @RequestLine("GET /api/v1.0/loanrequest-service/financing-info/{subRequestId}")
    SubRequestInfoResponseDto getSubRequestInfo(@Param("subRequestId") String subRequestId);
}
