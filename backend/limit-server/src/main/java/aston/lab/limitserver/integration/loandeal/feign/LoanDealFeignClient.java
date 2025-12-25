package aston.lab.limitserver.integration.loandeal.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "loan-deal-server")
public interface LoanDealFeignClient {

    @GetMapping("/api/v1.0/load-deal")
    boolean getHealthCheck(@RequestParam(name = "check", defaultValue = "false") Boolean check);
}
