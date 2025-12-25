package ru.astondevs.evergreen.scoring_server.controller.feign.fallback;

import lombok.extern.slf4j.Slf4j;
import ru.astondevs.evergreen.scoring_server.controller.exception.FeignException;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayClient;


@Slf4j
public class GatewayClientFallback implements GatewayClient {

    @Override
    public boolean getHealthCheck(Boolean check) {
        log.error("Ошибка запроса через Feign ResourceClient");
        throw new FeignException("Ошибка запроса через Feign GatewayClient");
    }

}
