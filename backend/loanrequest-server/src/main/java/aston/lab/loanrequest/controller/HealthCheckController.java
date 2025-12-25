package aston.lab.loanrequest.controller;

import aston.lab.loanrequest.dto.HealthCheckDto;
import aston.lab.loanrequest.integration.limit.feign.LimitFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class HealthCheckController {

    private final LimitFeignClient limitFeignClient;

    public HealthCheckController(LimitFeignClient limitFeignClient) {
        this.limitFeignClient = limitFeignClient;
    }

    @GetMapping("/api/v1.0/loan-request/health-check")
    public HealthCheckDto loanrequest(@RequestParam(defaultValue = "false") boolean check) {

        log.info("Получен запрос getHealthCheck check: {}", check);
        if (check) {
            return getHealthCheck();
        }
        return new HealthCheckDto(true);
    }

    private HealthCheckDto getHealthCheck() {
        boolean result = true;
        try {
            limitFeignClient.getLimit(false);
            log.info("limit-server available");
        } catch (Exception e) {
            log.info("limit-server not available");
            result = false;
        }
        return new HealthCheckDto(result);
    }
}
