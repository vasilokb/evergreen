package aston.lab.employeeserver.controller.feign;

import aston.lab.employeeserver.dto.request.GetLoanDealsByInnClientRequestDto;
import aston.lab.employeeserver.dto.LoanDealsWidgetDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

@FeignClient(name = "loanDealClient", url = "${services.loandeal.url}")
public interface LoanDealClient {

    @GetMapping("/api/v1.0/loandeal-service/deals")
    List<LoanDealsWidgetDto> getLoanDealsByInnClient(@RequestBody GetLoanDealsByInnClientRequestDto requestDto);

}
