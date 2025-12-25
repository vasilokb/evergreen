package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.feign.ConfigFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
public class HealthCheck {

    private final ConfigFeignClient feignClient;

    /***
     * Проверка доступа к сервису
     * @param check c true проверяет коннект с feign client других сервисов
     */
    @GetMapping("/health")
    public boolean getHealthCheck(@RequestParam(defaultValue = "false") boolean check) {
        return !check || getHealthCheck();
    }

    private boolean getHealthCheck() {
        try {
            feignClient.gatewayClient.getHealthCheck(false);
            feignClient.resourceClient.getHealthCheck(false);
            feignClient.clientClient.getHealthCheck(false);
            feignClient.notificationsClient.getHealthCheck(false);
            feignClient.orchestratorClient.getHealthCheck(false);
        } catch (Exception e) {
            return false;
        }

        return true;
    }

}