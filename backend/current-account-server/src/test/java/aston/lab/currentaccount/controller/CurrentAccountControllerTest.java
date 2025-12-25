package aston.lab.currentaccount.controller;

import aston.lab.currentaccount.data.constant.TypeAccount;
import aston.lab.currentaccount.dto.*;
import aston.lab.currentaccount.exception.InvalidReferenceException;
import aston.lab.currentaccount.exception.NotFoundException;
import aston.lab.currentaccount.dto.ClientAccountInfoResponseDto;
import aston.lab.currentaccount.dto.SendCloseApprovalResponseDto;
import aston.lab.currentaccount.service.impl.BankAccountServiceImpl;
import aston.lab.currentaccount.service.impl.ClientAccountServiceImpl;
import aston.lab.currentaccount.util.MessageUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import aston.lab.currentaccount.dto.UpdateClosureReasonRequestDto;
import aston.lab.currentaccount.dto.UpdateClosureReasonResponseDto;
import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.util.TestUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.OffsetDateTime;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.web.client.HttpServerErrorException.InternalServerError;

@WebMvcTest(controllers = CurrentAccountController.class)
@ActiveProfiles("test")
public class CurrentAccountControllerTest {

    private static final String BAD_REQUEST_ERROR_MESSAGE = "Некорректный запрос. Проверьте параметры.";
    private static final String INTERNAL_SERVER_ERROR_MESSAGE = "Ошибка сервера. Повторите попытку запроса позже.";
    private static final Random random = new Random();

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BankAccountServiceImpl bankAccountService;

    @MockitoBean
    private ClientAccountServiceImpl clientAccountService;

    @MockitoBean
    private MessageUtils messageUtils;

    @InjectMocks
    private CurrentAccountController currentAccountController;

    @Nested
    @DisplayName("Тесты для метода контроллера getClientAccountInfo")
    class GetClientAccountInfo {

        static final String URL = "/api/v1.0/currentaccount-service/currentaccount-info/{curAccId}";

        static final UUID VALID_UUID = UUID.randomUUID();

        static final ClientAccountInfoResponseDto VALID_RESPONSE_DTO =
                ClientAccountInfoResponseDto.builder()
                        .clientId(UUID.randomUUID())
                        .bic("044525225")
                        .swiftCode("EVGRRUMS")
                        .build();

        @Test
        @DisplayName("Успешный запрос 200 при наличии обязательных параметров curAccId и requestId")
        void getClientAccountInfo_ShouldReturnOk_WhenRequestIsValid() throws Exception {
            when(bankAccountService.getClientAccountInfo(VALID_UUID)).thenReturn(VALID_RESPONSE_DTO);

            mockMvc.perform(get(URL, VALID_UUID)
                            .header("requestId", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON));

            verify(bankAccountService, times(1)).getClientAccountInfo(VALID_UUID);
        }

        @Test
        @DisplayName("Ошибка 400 при попытке выполнения запроса c невалидным обязательным параметром curAccId")
        void getClientAccountInfo_shouldReturnBadRequest_whenInvalidCurAccId() throws Exception {
            mockMvc.perform(get(URL, "INVALID_UUID")
                            .header("requestId", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value(BAD_REQUEST_ERROR_MESSAGE));
        }

        @Test
        @DisplayName("Ошибка 500 при попытке выполнения запроса без обязательного параметра requestId")
        void getClientAccountInfo_shouldReturnInternalServerError_whenInvalidLoanRequestId() throws Exception {
            doThrow(InternalServerError.class).when(bankAccountService).getClientAccountInfo(any());
            mockMvc.perform(get(URL, VALID_UUID)
                            .header("requestId", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value(INTERNAL_SERVER_ERROR_MESSAGE));
        }
    }

    @Nested
    @DisplayName("EP 9.3.2 Отправка на согласование закрытия расчетного счета")
    class SendCloseApproval {
        private static final String URL = TestUtil.BASE_URL + "/close-approvals/";

        @Test
        @DisplayName("Отправка на согласование удаления: успех")
        void sendCloseApproval200() throws Exception {
            UUID id = UUID.randomUUID();

            SendCloseApprovalResponseDto expectedResponse = new SendCloseApprovalResponseDto(
                    SendCloseApprovalResponseDto.StatusEnum.UNDER_REVIEW,
                    "Счет отправлен на согласование начальнику"
            );

            when(bankAccountService.sendCloseApproval(id)).thenReturn(expectedResponse);

            mockMvc.perform(MockMvcRequestBuilders.patch(URL + id)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                    .andExpect(jsonPath("$.message").value("Счет отправлен на согласование начальнику"));
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "123e4567_e89b_12d3_a456_426614174000",
                "3f0e5cиффуифa-8",
                "3f0e5c2a-8f3b-4d",
                "DROP_TABLE",
                "8(800)555-35-35",
                "абсолютная ересь"
        })
        @DisplayName("Отправка на согласование удаления: некорректен path variable")
        void sendCloseApproval400(String input) throws Exception {
            mockMvc.perform(MockMvcRequestBuilders.patch(URL + input)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Отправка на согласование удаления: не найден счет")
        void sendCloseApproval404() throws Exception {
            UUID id = UUID.randomUUID();
            doThrow(EntityNotFoundException.class).when(bankAccountService).sendCloseApproval(id);

            mockMvc.perform(MockMvcRequestBuilders.patch(URL + id)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Отправка на согласование удаления: неизвестная ошибка")
        void sendCloseApproval500() throws Exception {
            UUID id = UUID.randomUUID();
            doThrow(ConcurrentModificationException.class).when(bankAccountService).sendCloseApproval(id);
            String path = URL + id;
            mockMvc.perform(MockMvcRequestBuilders
                            .patch(path)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError());
        }
    }

    @Nested
    @DisplayName("EP 9.3.3 Сохранение причины закрытия расчетного счета")
    class UpdateClosureReason {
        private static final String URL = TestUtil.BASE_URL + "/closure-reason/";
        @Test
        @DisplayName("Сохранение причины закрытия: успех")
        void saveClosureReason200() throws Exception {
            int reason = random.nextInt(Integer.MAX_VALUE) + 1;
            UUID id = UUID.randomUUID();
            String requestId = UUID.randomUUID().toString();
            String path = URL + id;
            UpdateClosureReasonResponseDto expected = new UpdateClosureReasonResponseDto(id, reason);
            UpdateClosureReasonRequestDto request = new UpdateClosureReasonRequestDto(reason);
            System.out.println("ID: " + id + "\nreason: " + reason);
            doReturn(expected).when(bankAccountService).updateClosureReasonAtomic(id, reason);

            mockMvc.perform(MockMvcRequestBuilders
                            .patch(path)
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().json(objectMapper.writeValueAsString(expected), JsonCompareMode.STRICT));
        }

        @Test
        @DisplayName("Сохранение причины закрытия: null")
        void saveClosureReasonNullReason() throws Exception {
            UUID id = UUID.randomUUID();
            String requestId = UUID.randomUUID().toString();
            String path = URL + id;
            UpdateClosureReasonRequestDto request = new UpdateClosureReasonRequestDto(null);

            mockMvc.perform(MockMvcRequestBuilders
                            .patch(path)
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("EP 4.7 GET /api/v1.0/currentaccount-service/{clientId}/accounts")
    class GetActiveClientAccountsTest {

        private static final String BAD_REQUEST_ERROR_MESSAGE = "Некорректный запрос. Проверьте параметры.";
        private static final String INTERNAL_SERVER_ERROR_MESSAGE = "Ошибка сервера. Повторите попытку запроса позже.";
        private final String BASE_URL = "/api/v1.0/currentaccount-service/{clientId}/accounts";
        UUID clientId = UUID.randomUUID();
        String status = "ACTIVE";

        ClientAccountInfo account1 = ClientAccountInfo.builder()
                .currAccId(UUID.randomUUID())
                .accountNumber("40702810100000012345")
                .typeAccount(TypeAccount.PAYMENT)
                .balance(100000.50)
                .openDate(OffsetDateTime.now().minusMonths(6))
                .build();

        ClientAccountInfo account2 = ClientAccountInfo.builder()
                .currAccId(UUID.randomUUID())
                .accountNumber("40817810100000054321")
                .typeAccount(TypeAccount.CREDIT)
                .balance(50000.00)
                .openDate(OffsetDateTime.now().minusMonths(3))
                .build();

        ClientAccountResponseDto responseWithAcc = ClientAccountResponseDto.builder()
                .clientId(clientId)
                .hasActiveAccounts(true)
                .accounts(List.of(account1, account2))
                .build();

        ClientAccountResponseDto responseNoAcc = ClientAccountResponseDto.builder()
                .clientId(clientId)
                .hasActiveAccounts(false)
                .accounts(List.of())
                .build();


        @Test
        @DisplayName("Успешное получение активных счетов клиента - 200 OK")
        void getActiveClientAccounts_success() throws Exception {
            when(bankAccountService.getActiveAccounts(eq(clientId), eq(status))).thenReturn(responseWithAcc);

            mockMvc.perform(get(BASE_URL, clientId)
                            .param("status", status)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.clientId").value(clientId.toString()))
                    .andExpect(jsonPath("$.hasActiveAccounts").value(true))
                    .andExpect(jsonPath("$.accounts.length()").value(2))
                    .andExpect(jsonPath("$.accounts[0].accountNumber").value("40702810100000012345"))
                    .andExpect(jsonPath("$.accounts[0].typeAccount").value("PAYMENT"))
                    .andExpect(jsonPath("$.accounts[0].balance").value(100000.50))
                    .andExpect(jsonPath("$.accounts[1].accountNumber").value("40817810100000054321"))
                    .andExpect(jsonPath("$.accounts[1].typeAccount").value("CREDIT"))
                    .andExpect(jsonPath("$.accounts[1].balance").value(50000.00));
        }

        @Test
        @DisplayName("У клиента нет активных счетов - 200 OK с hasActiveAccounts=false")
        void getActiveClientAccounts_noActiveAccounts() throws Exception {
            when(bankAccountService.getActiveAccounts(eq(clientId), eq(status))).thenReturn(responseNoAcc);

            mockMvc.perform(get(BASE_URL, clientId)
                            .param("status", status)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.clientId").value(clientId.toString()))
                    .andExpect(jsonPath("$.hasActiveAccounts").value(false))
                    .andExpect(jsonPath("$.accounts").isEmpty());
        }

        @Test
        @DisplayName("Клиент не найден - 404 Not Found")
        void getActiveClientAccounts_clientNotFound() throws Exception {
            when(bankAccountService.getActiveAccounts(eq(clientId), eq(status)))
                    .thenThrow(new NotFoundException("Клиент не найден"));

            mockMvc.perform(get(BASE_URL, clientId)
                            .param("status", status)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value("Клиент не найден"));
        }

        @Test
        @DisplayName("Запрос без параметра status - 400 Bad Request")
        void getActiveClientAccounts_withoutStatusParam() throws Exception {
            mockMvc.perform(get(BASE_URL, clientId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value(BAD_REQUEST_ERROR_MESSAGE));

        }

        @Test
        @DisplayName("Некорректный UUID клиента - 400 Bad Request")
        void getActiveClientAccounts_invalidClientId() throws Exception {
            mockMvc.perform(get(BASE_URL, "invalid-uuid")
                            .param("status", "ACTIVE")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value(BAD_REQUEST_ERROR_MESSAGE));
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера - 500 Internal Server Error")
        void getActiveClientAccounts_internalServerError() throws Exception {
            UUID clientId = UUID.randomUUID();
            String status = "ACTIVE";

            when(bankAccountService.getActiveAccounts(eq(clientId), eq(status)))
                    .thenThrow(new RuntimeException("Database connection failed"));

            mockMvc.perform(get(BASE_URL, clientId)
                            .param("status", status)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value(INTERNAL_SERVER_ERROR_MESSAGE));
        }

    }
}
