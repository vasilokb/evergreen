package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.controller.exception.FeignException;
import aston.lab.authorizationserver.controller.feign.fallback.GatewayClientFallback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class GatewayClientFallbackTest {

    private GatewayClientFallback gatewayClientFallback;

    @BeforeEach
    void setUp() {
        gatewayClientFallback = new GatewayClientFallback();
    }

    @Test
    @DisplayName("Должен выбросить FeignException при вызове getHealthCheck с true")
    void getHealthCheck_WithTrue_ShouldThrowFeignException() {

        assertThatThrownBy(() -> gatewayClientFallback.getHealthCheck(true))
                .isInstanceOf(FeignException.class)
                .hasMessage("Ошибка запроса через Feign GatewayClient");
    }

    @Test
    @DisplayName("Должен выбросить FeignException при вызове getHealthCheck с false")
    void getHealthCheck_WithFalse_ShouldThrowFeignException() {

        assertThatThrownBy(() -> gatewayClientFallback.getHealthCheck(false))
                .isInstanceOf(FeignException.class)
                .hasMessage("Ошибка запроса через Feign GatewayClient");
    }

    @Test
    @DisplayName("Должен выбросить FeignException при вызове getHealthCheck с null")
    void getHealthCheck_WithNull_ShouldThrowFeignException() {

        assertThatThrownBy(() -> gatewayClientFallback.getHealthCheck(null))
                .isInstanceOf(FeignException.class)
                .hasMessage("Ошибка запроса через Feign GatewayClient");
    }

    @Test
    @DisplayName("Должен всегда выбрасывать одно и то же исключение при многократных вызовах")
    void getHealthCheck_MultipleCalls_ShouldAlwaysThrowSameException() {

        Boolean[] testValues = {true, false, null, true, false};

        for (Boolean testValue : testValues) {

            assertThatThrownBy(() -> gatewayClientFallback.getHealthCheck(testValue))
                    .isInstanceOf(FeignException.class)
                    .hasMessage("Ошибка запроса через Feign GatewayClient");
        }
    }

    @Test
    @DisplayName("Исключение должно содержать правильное сообщение об ошибке")
    void getHealthCheck_ExceptionMessage_ShouldBeCorrect() {

        FeignException exception = null;
        try {
            gatewayClientFallback.getHealthCheck(true);
        } catch (FeignException e) {
            exception = e;
        }

        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isEqualTo("Ошибка запроса через Feign GatewayClient");
    }

    @Test
    @DisplayName("Поведение должно быть одинаковым для любого значения параметра")
    void getHealthCheck_AnyParameterValue_ShouldBehaveSameWay() {

        Boolean[] testCases = {
                true,
                false,
                null
        };

        for (Boolean testCase : testCases) {

            assertThatThrownBy(() -> gatewayClientFallback.getHealthCheck(testCase))
                    .as("Should throw FeignException for value: %s", testCase)
                    .isInstanceOf(FeignException.class)
                    .hasMessage("Ошибка запроса через Feign GatewayClient");
        }

    }

}
