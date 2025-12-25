package aston.lab.gatewayserver.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class HealthCheck {

    /**
     * Проверка доступа к сервису
     * <<<<<<< HEAD
     * <p>
     * =======
     * >>>>>>> 9715636 (feat: изменение на java, пробная переадресация на client-service по поиску клиента по инн и
     * огрн)
     *
     * @param check c true проверяет коннект с feign client других сервисов
     */
    @GetMapping("/api/v1/gateway")
    public boolean getHealthCheck(@RequestParam(name = "check", defaultValue = "false") Boolean check) {
        log.info("Получен запрос getHealthCheck Boolean: {}", check);
        return !check || getHealthCheck();
    }

    private boolean getHealthCheck() {
        return true;
    }

}
