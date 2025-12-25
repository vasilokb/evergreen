package aston.lab.orchestratorserver.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import aston.lab.orchestratorserver.exception.DataNotFoundException;
import aston.lab.orchestratorserver.integration.client.service.ClientService;
import aston.lab.orchestratorserver.integration.loanrequest.service.LoanRequestService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
public class ProcessingLoanDealServiceImplTest {

    @Mock
    private LoanRequestService loanRequestService;

    @Mock
    private ClientService clientService;

    @InjectMocks
    private ProcessingLoanDealServiceImpl processingLoanDealService;

    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID HEADER_REQUEST_ID = UUID.randomUUID();

    @Nested
    @DisplayName("Тесты метода getChannelNotification")
    class GetChannelNotification {

        private static final String SUB_REQUEST_ID = "121212-1";
        private static final ClientIdDto CLIENT_ID_DTO = new ClientIdDto(CLIENT_ID);
        private static final SubRequestIdDto SUB_REQUEST_ID_DTO =
                SubRequestIdDto.builder().subRequestId(SUB_REQUEST_ID).build();
        private static final ChannelNotificationDto CHANNEL_NOTIFICATION_DTO =
                ChannelNotificationDto.builder()
                        .clientId(CLIENT_ID)
                        .recipient("mail@mail.com")
                        .phoneNumber("+73536402326")
                        .build();

        @Test
        @DisplayName("Успешное получение каналов - success")
        void getChannelNotification_success() {
            when(loanRequestService.getClientIdBySubRequestId(
                            SUB_REQUEST_ID_DTO, HEADER_REQUEST_ID))
                    .thenReturn(CLIENT_ID_DTO);
            when(clientService.getChannelNotification(List.of(CLIENT_ID), HEADER_REQUEST_ID))
                    .thenReturn(ResponseEntity.of(Optional.of(List.of(CHANNEL_NOTIFICATION_DTO))));
            var result = processingLoanDealService.getChannelNotification(
                    HEADER_REQUEST_ID, SUB_REQUEST_ID_DTO);
            assertEquals(result, CHANNEL_NOTIFICATION_DTO);
        }

        @Test
        @DisplayName("Ошибка от loanRequest")
        void getChannelNotification_404LoanRequest() {
            when(loanRequestService.getClientIdBySubRequestId(
                            SUB_REQUEST_ID_DTO, HEADER_REQUEST_ID))
                    .thenThrow(new DataNotFoundException("Данные не найдены"));
            assertThrows(
                    DataNotFoundException.class,
                    () -> processingLoanDealService.getChannelNotification(
                            HEADER_REQUEST_ID, SUB_REQUEST_ID_DTO));
            verify(clientService, never())
                    .getChannelNotification(List.of(CLIENT_ID), HEADER_REQUEST_ID);
        }

        @Test
        @DisplayName("Ошибка от client")
        void getChannelNotification_500() {
            when(loanRequestService.getClientIdBySubRequestId(
                            SUB_REQUEST_ID_DTO, HEADER_REQUEST_ID))
                    .thenReturn(CLIENT_ID_DTO);
            when(clientService.getChannelNotification(List.of(CLIENT_ID), HEADER_REQUEST_ID))
                    .thenThrow(new InternalError("Ошибка сервера"));
            assertThrows(
                    InternalError.class,
                    () -> processingLoanDealService.getChannelNotification(
                            HEADER_REQUEST_ID, SUB_REQUEST_ID_DTO));
        }

        @Test
        @DisplayName("Ошибка - Client прислал пустой список")
        void getChannelNotification_emptyList() {
            List<ChannelNotificationDto> emptyList = List.of();
            when(loanRequestService.getClientIdBySubRequestId(
                            SUB_REQUEST_ID_DTO, HEADER_REQUEST_ID))
                    .thenReturn(CLIENT_ID_DTO);
            when(clientService.getChannelNotification(List.of(CLIENT_ID), HEADER_REQUEST_ID))
                    .thenReturn(ResponseEntity.ofNullable(emptyList));
            assertThrows(
                    DataNotFoundException.class,
                    () -> processingLoanDealService.getChannelNotification(
                            HEADER_REQUEST_ID, SUB_REQUEST_ID_DTO));
        }
    }
}
