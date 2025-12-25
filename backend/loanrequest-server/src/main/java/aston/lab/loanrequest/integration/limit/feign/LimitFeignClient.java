package aston.lab.loanrequest.integration.limit.feign;

import aston.lab.loanrequest.dto.HealthCheckDto;
import aston.lab.loanrequest.integration.limit.dto.request.LimitIdRequestDto;
import aston.lab.loanrequest.integration.limit.dto.request.LimitRequestLoanRequestIds;
import aston.lab.loanrequest.integration.limit.dto.response.LimitAutofillResponseDto;
import aston.lab.loanrequest.integration.limit.dto.response.LimitFilteredResponseDto;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "limit-server")
public interface LimitFeignClient {

    @GetMapping("/api/v1.0/limit/health-check")
    HealthCheckDto getLimit(@RequestParam(defaultValue = "false") boolean check);

    @PostMapping("/api/v1.0/limit-service/limit")
    ResponseEntity<List<LimitFilteredResponseDto>> getLimitInfo(
            @RequestBody LimitRequestLoanRequestIds loanRequestId);

    @PostMapping("/api/v1.0/limit-service/limit")
    List<LimitAutofillResponseDto> getLimitListById(@RequestBody LimitIdRequestDto loanRequestId);
}
