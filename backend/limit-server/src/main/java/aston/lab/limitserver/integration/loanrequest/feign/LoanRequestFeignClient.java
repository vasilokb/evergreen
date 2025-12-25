package aston.lab.limitserver.integration.loanrequest.feign;

import aston.lab.limitserver.dto.feign.UpdateStatusesDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "loanrequest-server")
public interface LoanRequestFeignClient {

    @PatchMapping("/api/v1.0/loanrequest-service/change-statuses")
    ResponseEntity<Void> setRejectedStatuses(@RequestBody UpdateStatusesDto updateStatusesDto);
}
