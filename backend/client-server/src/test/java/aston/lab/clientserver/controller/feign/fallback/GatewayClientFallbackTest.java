package aston.lab.clientserver.controller.feign.fallback;

import aston.lab.clientserver.controller.exception.FeignException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GatewayClientFallbackTest {

    private final GatewayClientFallback fallback = new GatewayClientFallback();

    @Test
    void getHealthCheck_ShouldThrowFeignException() {
        FeignException ex = assertThrows(
                FeignException.class,
                () -> fallback.getHealthCheck(true)
        );

        assertEquals("Ошибка запроса через Feign GatewayClient", ex.getMessage());
    }

}
