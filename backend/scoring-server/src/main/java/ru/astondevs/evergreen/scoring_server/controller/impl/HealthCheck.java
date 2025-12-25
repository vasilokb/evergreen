package ru.astondevs.evergreen.scoring_server.controller.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.feign.ConfigFeignClient;

@RestController
@RequiredArgsConstructor
@Slf4j
public class HealthCheck {

    private final ConfigFeignClient feignClient;

    /**
     * Проверка доступа к сервису
     * @param check c true проверяет коннект с feign client других сервисов
     */
    @GetMapping("/api/v1/scoring")
    public boolean getHealthCheck(@RequestParam(name = "check", defaultValue = "false") Boolean check) {
        log.info("Получен запрос getHealthCheck Boolean: {}", check);
        return !check || getHealthCheck();
    }

    private boolean getHealthCheck() {
        try {
            feignClient.clientClient.getHealthCheck(false);
            feignClient.authorizationClient.getHealthCheck(false);
            feignClient.gatewayClient.getHealthCheck(false);
            feignClient.notificationsClient.getHealthCheck(false);
            feignClient.orchestratorClient.getHealthCheck(false);
        } catch (Exception e) {
            return false;
        }

        return true;
    }

}

