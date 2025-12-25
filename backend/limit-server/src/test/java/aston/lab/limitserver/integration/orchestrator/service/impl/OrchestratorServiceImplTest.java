package aston.lab.limitserver.integration.orchestrator.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.integration.orchestrator.dto.request.LimitExpirationNotificationDto;
import aston.lab.limitserver.integration.orchestrator.dto.response.LimitWithClientInfoResponseDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import aston.lab.limitserver.integration.orchestrator.service.mapper.LimitWithExpirationRequestDtoMapper;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrchestratorServiceImplTest {

    @Mock
    private OrchestratorFeignClient feignClient;

    @Mock
    private LimitWithExpirationRequestDtoMapper dtoMapper;

    @InjectMocks
    private OrchestratorServiceImpl orchestratorService;

    private final LoanLimit loanLimit = LoanLimit.builder()
            .loanRequestId(UUID.randomUUID())
            .decisionValidUntil(OffsetDateTime.now())
            .build();

    private final LimitExpirationNotificationDto expirationNotificationDto =
            new LimitExpirationNotificationDto(
                    loanLimit.getLoanRequestId(), loanLimit.getDecisionValidUntil());

    private final LimitWithClientInfoResponseDto withExpirationDto =
            new LimitWithClientInfoResponseDto(
                    "test@test.ru",
                    expirationNotificationDto.getLoanRequestId(),
                    111000001000L,
                    "ООО 'ИТехнологии'",
                    "Approved",
                    loanLimit.getDecisionValidUntil());

    @Nested
    @DisplayName("Тесты для метода getClientInfo")
    class GetClientInfo {

        @Test
        @DisplayName("Успешный вызов метода")
        void whenGetClientInfoCalled_thenFeignClientInvokedAndResultReturned() {
            doReturn(expirationNotificationDto).when(dtoMapper).toDto(loanLimit);
            doReturn(List.of(withExpirationDto))
                    .when(feignClient)
                    .getClientInfo(List.of(expirationNotificationDto));

            List<LimitWithClientInfoResponseDto> result =
                    orchestratorService.getClientInfo(List.of(loanLimit));

            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(withExpirationDto);

            verify(dtoMapper, times(1)).toDto(loanLimit);
            verify(feignClient, times(1)).getClientInfo(List.of(expirationNotificationDto));
        }

        @Test
        @DisplayName("Тест на проверку правильного маппинга полей")
        void checkingCorrectMappingFields() {
            doReturn(expirationNotificationDto).when(dtoMapper).toDto(loanLimit);
            doReturn(List.of(withExpirationDto))
                    .when(feignClient)
                    .getClientInfo(List.of(expirationNotificationDto));

            List<LimitWithClientInfoResponseDto> result =
                    orchestratorService.getClientInfo(List.of(loanLimit));

            assertThat(withExpirationDto.getRecipient()).isEqualTo(result.get(0).getRecipient());
            assertThat(withExpirationDto.getRequestId()).isEqualTo(result.get(0).getRequestId());
            assertThat(withExpirationDto.getNameClient())
                    .isEqualTo(result.get(0).getNameClient());
            assertThat(withExpirationDto.getStatus()).isEqualTo(result.get(0).getStatus());
            assertThat(withExpirationDto.getDecisionValidUntil())
                    .isEqualTo(result.get(0).getDecisionValidUntil());
        }
    }
}
