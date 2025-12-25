package aston.lab.limitserver.controller;

import aston.lab.limitserver.dto.HealthCheckDto;
import aston.lab.limitserver.integration.loandeal.feign.LoanDealFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
public class HeathCheckController {

    private final LoanDealFeignClient loanDealFeignClient;

    @GetMapping("/api/v1.0/limit/health-check")
    public HealthCheckDto getHealthCheck(
            @RequestParam(name = "check", defaultValue = "false") Boolean check) {
        log.info("Получен запрос getHealthCheck check: {}", check);
        return new HealthCheckDto(!check || getHealthCheck());
    }

    private boolean getHealthCheck() {
        try {
            loanDealFeignClient.getHealthCheck(false);
        } catch (Exception e) {
            return false;
        }
        return true;
    }
}
