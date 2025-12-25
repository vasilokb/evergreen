package aston.lab.orchestratorserver.controller;

import aston.lab.orchestratorserver.config.ConfigFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class HealthCheck {

    @Autowired
    private ConfigFeignClient feignClient;

    /**
     * Проверка доступа к сервису
     * @param check c true проверяет коннект с feign client других сервисов
     */
    @GetMapping("/api/v1.0/orchestrator")
    public boolean getHealthCheck(@RequestParam(defaultValue = "false") boolean check) {
        log.info("Получен запрос getHealthCheck Boolean: {}", check);
        if (check) {
            return getHealthCheckInternal();
        }
        return true;
    }

    private boolean getHealthCheckInternal() {
        StringBuilder sb = new StringBuilder();
        boolean result = true;

        try {
            feignClient.getLimitFeignClient().getHealthCheck(false);
            sb.append("limit-server available");
        } catch (Exception e) {
            sb.append("limit-server not available");
            result = false;
        }

        try {
            feignClient.getLoanRequestFeignClient().getHealthCheck(false);
            sb.append(", ").append("loanrequest-service available");
        } catch (Exception e) {
            sb.append(", ").append("loanrequest-service not available");
            result = false;
        }

        log.info("Результат опроса: {}", sb);
        return result;
    }
}
