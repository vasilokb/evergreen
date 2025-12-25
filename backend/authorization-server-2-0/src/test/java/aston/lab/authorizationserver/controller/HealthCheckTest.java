package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.controller.feign.ConfigFeignClient;
import aston.lab.authorizationserver.controller.impl.HealthCheck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthCheckTest {

    @Mock
    private ConfigFeignClient feignClient;

    @InjectMocks
    private HealthCheck healthCheck;

    @Test
    @DisplayName("Health check без проверки feign клиентов - всегда возвращает true")
    void getHealthCheck_WithoutFeignCheck_ShouldReturnTrue() {

        boolean result = healthCheck.getHealthCheck(false);


        assertTrue(result);

    }
}