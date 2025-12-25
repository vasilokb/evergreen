package aston.lab.paymentorchestrator.controller;

import aston.lab.paymentorchestrator.dto.HealthCheckDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/paymentorchestrator-server")
public class HealthCheckController {

    @GetMapping("/health-check")
    public HealthCheckDto getHealthCheck(@RequestParam(name = "check", defaultValue = "false") Boolean check) {
        log.info("Health check request received. Deep check: {}", check);

        boolean status = !check || performDeepHealthCheck();
        return new HealthCheckDto(status);
    }

    private boolean performDeepHealthCheck() {
        try {
            return checkExternalServices();
        } catch (Exception e) {
            log.error("Deep health check failed: {}", e.getMessage());
            return false;
        }
    }

    private boolean checkExternalServices() {
        //todo Логика проверки внешних сервисов
        return true;
    }

}
