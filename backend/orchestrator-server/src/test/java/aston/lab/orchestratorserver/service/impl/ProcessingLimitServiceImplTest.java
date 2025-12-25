package aston.lab.orchestratorserver.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.orchestratorserver.config.ConfigFeignClient;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientEmailResponseDto;
import aston.lab.orchestratorserver.dto.LimitExpirationNotificationRequestDto;
import aston.lab.orchestratorserver.dto.LimitWithClientInfoResponseDto;
import aston.lab.orchestratorserver.integration.client.feign.ClientFeignClient;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.LoanRequestInfoDto;
import aston.lab.orchestratorserver.integration.loanrequest.feign.LoanRequestFeignClient;
import aston.lab.orchestratorserver.service.mapper.LimitWithClientInfoMapper;
import feign.FeignException;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class ProcessingLimitServiceImplTest {

    @Mock
    private ConfigFeignClient feignClient;

    @Mock
    private LoanRequestFeignClient loanRequestFeignClient;

    @Mock
    private ClientFeignClient clientFeignClient;

    @Mock
    private LimitWithClientInfoMapper clientInfoMapper;

    @InjectMocks
    private ProcessingLimitServiceImpl processingLimitService;

    static final UUID REQUEST_ID = UUID.randomUUID();

    static final UUID CLIENT_ID = UUID.randomUUID();

    static final UUID X_REQUEST_ID = UUID.randomUUID();

    @Nested
    @DisplayName("Тесты для метода aggregateClientData")
    class AggregateClientData {

        private final LoanRequestInfoDto LOAN_REQUEST_DTO = new LoanRequestInfoDto(
                REQUEST_ID, 123456789L, CLIENT_ID, "OOO Technologies", "Approved");

        private final ChannelNotificationDto CLIENT_CONTACT_DTO =
                new ChannelNotificationDto(CLIENT_ID, "ivanov22@mail.com", "+73536402326");

        private final LimitExpirationNotificationRequestDto REQUEST_DTO =
                new LimitExpirationNotificationRequestDto(REQUEST_ID, OffsetDateTime.now());

        private final LimitWithClientInfoResponseDto RESPONSE_DTO =
                new LimitWithClientInfoResponseDto(
                        "ivanov22@mail.com",
                        REQUEST_DTO.getLoanRequestId(),
                        123456789L,
                        "OOO Technologies",
                        "Approved",
                        REQUEST_DTO.getDecisionValidUntil());

        @Test
        @DisplayName("Должен вернуть агрегированные данные при успешных вызовах")
        void shouldAggregateClientData_whenRequestOk() {
            doReturn(loanRequestFeignClient).when(feignClient).getLoanRequestFeignClient();
            doReturn(clientFeignClient).when(feignClient).getClientFeignClient();

            doReturn(List.of(LOAN_REQUEST_DTO))
                    .when(loanRequestFeignClient)
                    .getLoanRequestInfoByIds(any());

            doReturn(ResponseEntity.ok(List.of(CLIENT_CONTACT_DTO)))
                    .when(clientFeignClient)
                    .getChannelNotification(any(), any());

            doReturn(RESPONSE_DTO).when(clientInfoMapper).merge(any(), any(), any());

            var result =
                    processingLimitService.aggregateClientData(X_REQUEST_ID, List.of(REQUEST_DTO));

            assertThat(result)
                    .hasSize(1)
                    .first()
                    .usingRecursiveComparison()
                    .isEqualTo(RESPONSE_DTO);

            verify(clientInfoMapper, times(1)).merge(any(), any(), any());
        }

        @Test
        @DisplayName(
                "Должен бросить FeignException.BadRequest, если loanrequest-service вернул 400")
        void shouldThrowBadRequest_whenLoanRequestServiceReturns400() {
            when(feignClient.getLoanRequestFeignClient()).thenReturn(loanRequestFeignClient);

            when(loanRequestFeignClient.getLoanRequestInfoByIds(any()))
                    .thenThrow(FeignException.BadRequest.class);

            assertThrows(
                    FeignException.BadRequest.class,
                    () -> processingLimitService.aggregateClientData(
                            X_REQUEST_ID, List.of(REQUEST_DTO)));

            verify(feignClient, never()).getClientFeignClient();
            verify(clientFeignClient, never()).getChannelNotification(any(), any());
            verify(clientInfoMapper, never()).merge(any(), any(), any());
        }

        @Test
        @DisplayName("Тест ServerError")
        void shouldThrowException_whenClientFeignReturns500() {
            when(feignClient.getLoanRequestFeignClient()).thenReturn(loanRequestFeignClient);

            when(loanRequestFeignClient.getLoanRequestInfoByIds(any()))
                    .thenThrow(QueryTimeoutException.class);

            assertThrows(
                    RuntimeException.class,
                    () -> processingLimitService.aggregateClientData(
                            X_REQUEST_ID, List.of(REQUEST_DTO)));

            verify(feignClient, atLeastOnce()).getLoanRequestFeignClient();
            verify(feignClient, never()).getClientFeignClient();
            verify(clientFeignClient, never()).getChannelNotification(any(), any());
        }
    }

    @Nested
    @DisplayName("Тесты для метода getClientEmailData")
    class GetClientEmailDataTest {

        private final UUID REQUEST_ID = UUID.randomUUID();
        private final UUID CLIENT_ID = UUID.randomUUID();

        private final LoanRequestInfoDto LOAN_REQUEST_DTO = new LoanRequestInfoDto(
                REQUEST_ID, 123456789L, CLIENT_ID, "OOO Technologies", "APPROVED");

        private final ChannelNotificationDto CHANNEL_NOTIFICATION_DTO =
                new ChannelNotificationDto(CLIENT_ID, "ivanov22@mail.com", "+73536402326");

        private final ClientEmailResponseDto EXPECTED_RESPONSE_DTO = new ClientEmailResponseDto(
                REQUEST_ID,
                "OOO Technologies",
                CLIENT_ID,
                123456789L,
                "APPROVED",
                "ivanov22@mail.com");

        @Test
        @DisplayName("Должен вернуть данные при успешных вызовах")
        void shouldReturnClientEmailData_whenRequestsAndClientsFound() {
            UUID xRequestId = UUID.randomUUID();
            List<UUID> requestIds = List.of(REQUEST_ID);

            doReturn(loanRequestFeignClient).when(feignClient).getLoanRequestFeignClient();
            doReturn(clientFeignClient).when(feignClient).getClientFeignClient();

            doReturn(List.of(LOAN_REQUEST_DTO))
                    .when(loanRequestFeignClient)
                    .getLoanRequestInfoByIds(requestIds);

            ResponseEntity<List<ChannelNotificationDto>> responseEntity =
                    ResponseEntity.ok(List.of(CHANNEL_NOTIFICATION_DTO));
            doReturn(responseEntity)
                    .when(clientFeignClient)
                    .getChannelNotification(eq(List.of(CLIENT_ID)), eq(xRequestId));

            List<ClientEmailResponseDto> result =
                    processingLimitService.getClientEmailData(xRequestId, requestIds);

            assertThat(result)
                    .hasSize(1)
                    .first()
                    .usingRecursiveComparison()
                    .isEqualTo(EXPECTED_RESPONSE_DTO);

            verify(loanRequestFeignClient).getLoanRequestInfoByIds(requestIds);
            verify(clientFeignClient)
                    .getChannelNotification(eq(List.of(CLIENT_ID)), eq(xRequestId));
        }

        @Test
        @DisplayName("Должен корректно обрабатывать отсутствие email (null)")
        void shouldHandleMissingEmail() {
            UUID xRequestId = UUID.randomUUID();
            List<UUID> requestIds = List.of(REQUEST_ID);

            doReturn(loanRequestFeignClient).when(feignClient).getLoanRequestFeignClient();
            doReturn(clientFeignClient).when(feignClient).getClientFeignClient();

            doReturn(List.of(LOAN_REQUEST_DTO))
                    .when(loanRequestFeignClient)
                    .getLoanRequestInfoByIds(requestIds);

            ResponseEntity<List<ChannelNotificationDto>> responseEntity =
                    ResponseEntity.ok(Collections.emptyList());
            doReturn(responseEntity)
                    .when(clientFeignClient)
                    .getChannelNotification(eq(List.of(CLIENT_ID)), eq(xRequestId));

            List<ClientEmailResponseDto> result =
                    processingLimitService.getClientEmailData(xRequestId, requestIds);

            assertThat(result)
                    .hasSize(1)
                    .first()
                    .extracting(
                            ClientEmailResponseDto::getRecipient,
                            ClientEmailResponseDto::getRecipient)
                    .containsExactly(null, null);
        }

        @Test
        @DisplayName("Должен пробрасывать исключение при ошибке Feign в loanrequest-service")
        void shouldPropagateFeignExceptionFromLoanRequestService() {
            UUID xRequestId = UUID.randomUUID();
            List<UUID> requestIds = List.of(REQUEST_ID);

            doReturn(loanRequestFeignClient).when(feignClient).getLoanRequestFeignClient();
            doThrow(FeignException.BadRequest.class)
                    .when(loanRequestFeignClient)
                    .getLoanRequestInfoByIds(requestIds);

            FeignException.BadRequest exception = assertThrows(
                    FeignException.BadRequest.class,
                    () -> processingLimitService.getClientEmailData(xRequestId, requestIds));

            verify(clientFeignClient, never()).getChannelNotification(any(), any());
        }

        @Test
        @DisplayName("Должен пробрасывать исключение при ошибке Feign в client-service")
        void shouldPropagateFeignExceptionFromClientService() {
            UUID xRequestId = UUID.randomUUID();
            List<UUID> requestIds = List.of(REQUEST_ID);

            doReturn(loanRequestFeignClient).when(feignClient).getLoanRequestFeignClient();
            doReturn(clientFeignClient).when(feignClient).getClientFeignClient();

            doReturn(List.of(LOAN_REQUEST_DTO))
                    .when(loanRequestFeignClient)
                    .getLoanRequestInfoByIds(requestIds);

            doThrow(FeignException.InternalServerError.class)
                    .when(clientFeignClient)
                    .getChannelNotification(any(), any());

            FeignException.InternalServerError exception = assertThrows(
                    FeignException.InternalServerError.class,
                    () -> processingLimitService.getClientEmailData(xRequestId, requestIds));
        }
    }
}
