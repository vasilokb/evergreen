package aston.lab.currentaccount.integration;

import aston.lab.currentaccount.config.TestContainersConfig;
import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.data.constant.TypeAccount;
import aston.lab.currentaccount.dto.*;
import aston.lab.currentaccount.exception.ClientStatusConflictException;
import aston.lab.currentaccount.exception.InvalidReferenceException;
import aston.lab.currentaccount.exception.MissingFilterParameterException;
import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;
import aston.lab.currentaccount.integration.client.feign.ClientServiceClient;
import aston.lab.currentaccount.util.TestUtil;
import jakarta.persistence.EntityNotFoundException;
import org.hamcrest.core.StringContains;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@Rollback
class CurrentAccountControllerIT extends TestContainersConfig {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ClientServiceClient clientServiceClient;

    @Autowired
    ObjectMapper objectMapper;


    @Nested
    @DisplayName("Интеграционные тесты по созданию расчётного счёта EP 9.1")
    class createBankAccount {

        String path = TestUtil.BASE_URL + "/currentaccount";
        private CreateBankAccountRequestDto createBankAccountRequestDto;

        @BeforeEach
        void setUp() {
            createBankAccountRequestDto = CreateBankAccountRequestDto.builder()
                    .clientId(UUID.fromString("123e4567-e89b-12d3-a456-426655440002"))
                    .legalStatus(0)
                    .openPurpose(0)
                    .accountCurrency(0)
                    .unitCode(0)
                    .typeAccount(TypeAccount.PAYMENT)
                    .codeCurrency("RUB")
                    .bankDetailsId(UUID.fromString("123e4567-e89b-12d3-a456-426655440001"))
                    .status(Status.ACTIVE)
                    .build();
        }

        @Test
        @DisplayName("Успешное создание расчётного счёта")
        void createBankAccount_returnsCreateBankAccountResponseDto_whenSuccess() throws Exception {
            mockMvc.perform(postRequest(createBankAccountRequestDto))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(jsonPath("$.message").value("Счет 00000000300000000000 успешно создан"));


        }

        @Test
        @DisplayName("Получение InvalidReferenceException при несуществующем входном codeCurrency")
        void createBankAccount_returnsErrorDto_whenInvalidReferenceExceptionOnCodeCurrency() throws Exception {
            createBankAccountRequestDto.setCodeCurrency("RUU");

            mockMvc.perform(postRequest(createBankAccountRequestDto))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(result -> {
                        Exception exception = result.getResolvedException();
                        assertThat(exception).isInstanceOf(InvalidReferenceException.class);
                        assertNotNull(exception);
                        assertEquals("Валюта не найдена", exception.getMessage());
                    })
                    .andExpect(jsonPath("$.message").value(TestUtil.INVALID_REQUEST));

        }

        @Test
        @DisplayName("Получение InvalidReferenceException при несуществующем входном clientAccount")
        void createBankAccount_returnsErrorDto_whenInvalidReferenceExceptionOnClientAccount() throws Exception {
            createBankAccountRequestDto.setClientId(UUID.randomUUID());

            mockMvc.perform(postRequest(createBankAccountRequestDto))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(result -> {
                        Exception exception = result.getResolvedException();
                        assertThat(exception).isInstanceOf(InvalidReferenceException.class);
                        assertNotNull(exception);
                        assertEquals("Клиент не найден", exception.getMessage());
                    })
                    .andExpect(jsonPath("$.message").value(TestUtil.INVALID_REQUEST));
        }

        @Test
        @DisplayName("Получение InvalidReferenceException при несуществующем входном bankDetails")
        void createBankAccount_returnsErrorDto_whenInvalidReferenceExceptionOnBankDetails() throws Exception {
            createBankAccountRequestDto.setBankDetailsId(UUID.randomUUID());

            mockMvc.perform(postRequest(createBankAccountRequestDto))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(result -> {
                        Exception exception = result.getResolvedException();
                        assertThat(exception).isInstanceOf(InvalidReferenceException.class);
                        assertNotNull(exception);
                        assertEquals("Реквизиты банка не найдены", exception.getMessage());
                    })
                    .andExpect(jsonPath("$.message").value(TestUtil.INVALID_REQUEST));
        }

        private RequestBuilder postRequest(CreateBankAccountRequestDto createBankAccountRequestDto) throws Exception {
            return post(path)
                    .content(objectMapper.writeValueAsString(createBankAccountRequestDto))
                    .characterEncoding(StandardCharsets.UTF_8)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(org.springframework.http.MediaType.APPLICATION_JSON);
        }
    }

    @Nested
    @DisplayName("EP 9.2 Просмотр реестра счетов с использованием фильтрации")
    class GetAccountsWithFiltering {

        private static final String PAGINATION_PATH = "$.pagination.";
        private static final String JSON_CURRENT_PAGE = PAGINATION_PATH + "currentPage";
        private static final String JSON_PAGE_SIZE = PAGINATION_PATH + "pageSize";
        private static final String JSON_TOTAL_PAGES = PAGINATION_PATH + "totalPages";
        private static final String JSON_TOTAL_ITEMS = PAGINATION_PATH + "totalItems";
        private static final String JSON_ITEMS_ON_PAGE = PAGINATION_PATH + "itemsOnPage";
        private static final String JSON_DATA_SIZE = "$.data.size()";

        private static final int PAGE_SIZE = 20;

        @Test
        @DisplayName("Должно вернуть список аккаунтов и параметры пагинации, если аккаунты были найдены")
        void getInfoWithFiltering_whenNotEmptySearchResult_returnResponseWithData() throws Exception {
            mockMvc.perform(postRequest(TestUtil.EP_9_2.paramsWithMatchingAccounts()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(JSON_DATA_SIZE).value(6))
                    .andExpect(jsonPath(JSON_CURRENT_PAGE).value(1))
                    .andExpect(jsonPath(JSON_PAGE_SIZE).value(PAGE_SIZE))
                    .andExpect(jsonPath(JSON_TOTAL_PAGES).value(1))
                    .andExpect(jsonPath(JSON_TOTAL_ITEMS).value(6))
                    .andExpect(jsonPath(JSON_ITEMS_ON_PAGE).value(6));
        }

        @Test
        @DisplayName("Должно вернуть 204 NoContent")
        void getInfoWithFiltering_whenEmptySearchResult_return204NoContent() throws Exception {
            mockMvc.perform(postRequest(TestUtil.EP_9_2.paramsWithNoMatchingAccounts()))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Должно выбрасывать MissingFilterParameterException, если все фильтры null")
        void getInfoWithFiltering_whenAllFiltersNull_throwsMissingFilterParameterException() throws Exception {
            mockMvc.perform(postRequest(TestUtil.EP_9_2.paramsWithNoFilters()))
                    .andExpect(status().isBadRequest())
                    .andExpect(result -> {
                        Exception exception = result.getResolvedException();
                        assertThat(exception).isInstanceOf(MissingFilterParameterException.class);
                        assertNotNull(exception);
                        assertEquals("Укажите хотя бы один из параметров поиска", exception.getMessage());
                    })
                    .andExpect(jsonPath("$.message").value("Укажите хотя бы один из параметров поиска"));
        }

        private RequestBuilder postRequest(BankAccountsInfoWithFilteringRequestDto dto) throws Exception {
            String path = TestUtil.BASE_URL + "/currentaccounts-filter";
            return post(path)
                    .header("requestId", UUID.randomUUID().toString())
                    .content(objectMapper.writeValueAsString(dto))
                    .characterEncoding(StandardCharsets.UTF_8)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON);
        }

    }

    @Nested
    @DisplayName(value = "EP 9.2.1 Просмотр таблицы Реестра счетов из карточки клиента")
    class GetAccountInfoByInn {
        private final BankAccountsInfoByInnRequestDto requestDto = new BankAccountsInfoByInnRequestDto();
        private static final String CLIENT_NAME = "ClientName";
        private static final String CURR_ACC_ID = "123e4567-e89b-12d3-a456-426655440002";

        @Test
        @DisplayName(value = "Успешное получение данных по ИНН клиента")
        public void getAccountInfoByInn_is_ok() throws Exception {
            requestDto.setInnClient("1234567890");
            mockMvc.perform(getRequest(requestDto))

                    .andExpect(status().is2xxSuccessful())
                    .andExpect(jsonPath("$.data").isNotEmpty())
                    .andExpect(jsonPath("$.data[0].nameClient").value(CLIENT_NAME))
                    .andExpect(jsonPath("$.data[0].currAccId").value(CURR_ACC_ID));
        }

        @ParameterizedTest
        @ValueSource(strings = {"12345678", "123456789012345", "qwertyuiop", "1234567 890", "12345678q", ""})
        @DisplayName(value = "Попытка получения данных с невалидным ИНН")
        public void getAccountInfoByInn_when_inn_invalid(String innClient) throws Exception {
            requestDto.setInnClient(innClient);
            mockMvc.perform(getRequest(requestDto))

                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value(TestUtil.VALIDATION_ERROR));
        }

        @Test
        @DisplayName(value = "Попытка получить данные клиента, которого нет в БД")
        public void getAccountInfoByInn_when_client_not_found() throws Exception {
            requestDto.setInnClient("1234567891");
            mockMvc.perform(getRequest(requestDto))

                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value("Клиент с таким ИНН не найден"));
        }

        private RequestBuilder getRequest(BankAccountsInfoByInnRequestDto requestDto) throws Exception {
            return post(TestUtil.BASE_URL + "/currentaccounts")
                    .content(objectMapper.writeValueAsString(requestDto))
                    .characterEncoding(StandardCharsets.UTF_8)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON);
        }

    }

    @Nested
    @DisplayName(value = "EP 9.3 Закрытие расчетного счета")
    class CloseBankAccount {

        private static final String URI = TestUtil.BASE_URL + "/closeaccount/";
        private static final String CURR_ACC_ID = "123e4567-e89b-12d3-a456-426655440002";
        private static final String CURR_ACC_ID_WITH_MONEY = "123e4567-e89b-12d3-a456-426655440005";
        private static final String CURR_ACC_ID_CLOSED = "123e4567-e89b-12d3-a456-426655440006";
        private static final String NOT_VALID_CURR_ACC_ID = "123e4567-e89b-12d3-a456";
        private static final String WRONG_CURR_ACC_ID = "123e4567-e89b-12d3-a456-426655440003";
        private static final String DEBT_CURR_ACC_ID = "123e4567-e89b-12d3-a456-426655440007";

        @Test
        @DisplayName(value = "Успешное закрытие счёта")
        void closeBankAccount_is_ok() throws Exception {
            mockMvc.perform(patch(URI + CURR_ACC_ID))
                    .andExpect(status().is2xxSuccessful())
                    .andExpect(jsonPath("$.status").value(Status.CLOSED.toString()))
                    .andExpect(jsonPath("$.message").value("Счет успешно закрыт"))
                    .andExpect(jsonPath("$.isClosed").value(true));

        }

        @Test
        @DisplayName(value = "Получение BadRequest при некорректном currAccId")
        void closeBankAccount_is_BadRequest() throws Exception {
            mockMvc.perform(patch(URI + NOT_VALID_CURR_ACC_ID))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value(TestUtil.INVALID_REQUEST));
        }

        @Test
        @DisplayName(value = "Счет не найден")
        void closeBankAccount_is_NotFound() throws Exception {
            mockMvc.perform(patch(URI + WRONG_CURR_ACC_ID))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value("Счет не найден"));
        }

        @ParameterizedTest
        @ValueSource(strings = {DEBT_CURR_ACC_ID, CURR_ACC_ID_CLOSED, CURR_ACC_ID_WITH_MONEY})
        @DisplayName(value = "Закрытие счета невозможно.")
        void closeBankAccount_409(String currAccId) throws Exception {
            mockMvc.perform(patch(URI + currAccId))
                    .andExpect(status().is4xxClientError())
                    .andExpect(jsonPath("$.message",
                            StringContains.containsString("Закрытие счета невозможно.")));
        }

    }

    @Nested
    @DisplayName("EP 9.3.4 Проверка наличия транзакций по расчетному счету")
    class CheckTransactionsExist {
        private static final String CURR_ACC_ID_PATH = "$.currAccId";
        private static final String HAS_TRANSACTION_PATH = "$.hasTransactions";
        private static final String MESSAGE_PATH = "$.message";

        @Test
        @DisplayName("Должно вернуть true, при существовании транзакций по счету")
        void checkTransactionsExist_whenBankAccountExists_returnTrue() throws Exception {
            String currAccId = "bbbbbbbb-2222-2222-2222-bbbbbbbbbbb1";
            mockMvc.perform(getRequest(currAccId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(CURR_ACC_ID_PATH).value("bbbbbbbb-2222-2222-2222-bbbbbbbbbbb1"))
                    .andExpect(jsonPath(HAS_TRANSACTION_PATH).value(true));
        }

        @Test
        @DisplayName("Должно вернуть false, при отсутствии транзакций по счету")
        void checkTransactionsExist_whenBankAccountExists_returnTrue2() throws Exception {
            String currAccId = "bbbbbbbb-2222-2222-2222-bbbbbbbbbbb3";
            mockMvc.perform(getRequest(currAccId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(CURR_ACC_ID_PATH).value("bbbbbbbb-2222-2222-2222-bbbbbbbbbbb3"))
                    .andExpect(jsonPath(HAS_TRANSACTION_PATH).value(false));
        }

        @Test
        @DisplayName("Должно выбрасывать EntityNotFoundException, если расчетный счет не существует")
        void checkTransactionsExist_whenBankAccountNotExists_throwsEntityNotFoundException() throws Exception {
            String currAccId = "bbbbbbbb-2222-2222-2222-bbbbbbbbb444";
            mockMvc.perform(getRequest(currAccId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath(MESSAGE_PATH).isNotEmpty())
                    .andExpect(result -> {
                        Exception exception = result.getResolvedException();
                        assertThat(exception).isInstanceOf(EntityNotFoundException.class);
                        assertNotNull(exception);
                        assertEquals("Счет не найден", exception.getMessage());
                    })
                    .andExpect(jsonPath(MESSAGE_PATH).value("Счет не найден"));
        }

        private RequestBuilder getRequest(String currAccId) {
            String path = UriComponentsBuilder.fromUriString(TestUtil.BASE_URL)
                    .path("/accounts/{accountId}/transactions/check")
                    .buildAndExpand(currAccId)
                    .toUriString();
            return get(path)
                    .header("requestId", UUID.randomUUID().toString())
                    .characterEncoding(StandardCharsets.UTF_8)
                    .accept(org.springframework.http.MediaType.APPLICATION_JSON);
        }
    }

    @Nested
    @DisplayName("Интеграционные тесты по блокировке / разблокировке расчётного счёта EP 9.8")
    class changeStatusBankAccount {

        String path = TestUtil.BASE_URL + "/currentaccount";

        @Test
        @DisplayName("Успешная блокировка расчётного счёта")
        void lockBankAccount_returnsLockOrUnlockAccountResponseDto_whenSuccess() throws Exception {
            mockMvc.perform(patchRequest(TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.BLOCKED,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440002"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(jsonPath("$.message").value("Счет успешно заблокирован"));
        }

        @Test
        @DisplayName("Успешная разблокировка расчётного счёта")
        void unlockBankAccount_returnsLockOrUnlockAccountResponseDto_whenSuccess() throws Exception {
            mockMvc.perform(patchRequest(TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.ACTIVE,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440009"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(jsonPath("$.message").value("Счет успешно разблокирован"));
        }

        @Test
        @DisplayName("EntityNotFoundException при неверном ID")
        void badBankAccount_returnsErrorDto_whenBankAccountNotFoundException() throws Exception {
            mockMvc.perform(patchRequest(TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.ACTIVE,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440100"))))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(result -> {
                        Exception exception = result.getResolvedException();
                        assertThat(exception).isInstanceOf(EntityNotFoundException.class);
                        assertNotNull(exception);
                        assertEquals(" Некорректный запрос. Проверьте параметры.", exception.getMessage());
                    })
                    .andExpect(jsonPath("$.message")
                            .value(" Некорректный запрос. Проверьте параметры."));
        }


        @Test
        @DisplayName("ClientStatusConflictException при одинаковом статусе")
        void repeatBankAccount_returnsErrorDto_whenClientStatusConflictException() throws Exception {
            mockMvc.perform(patchRequest(TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.ACTIVE,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440005"))))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(result -> {
                        Exception exception = result.getResolvedException();
                        assertThat(exception).isInstanceOf(ClientStatusConflictException.class);
                        assertNotNull(exception);
                        assertEquals("Текущий статус счёта не позволяет выполнить операцию.",
                                exception.getMessage());
                    })
                    .andExpect(jsonPath("$.message")
                            .value("Текущий статус счёта не позволяет выполнить операцию."));
        }

        private RequestBuilder patchRequest(LockOrUnlockAccountRequestDto lockOrUnlockAccountRequestDto) throws Exception {
            return patch(path)
                    .content(objectMapper.writeValueAsString(lockOrUnlockAccountRequestDto))
                    .characterEncoding(StandardCharsets.UTF_8)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(org.springframework.http.MediaType.APPLICATION_JSON);
        }
    }

    @Nested
    @DisplayName("EP 9.3.1 Удаление причины закрытия аккаунта")
    class DeleteAccountClosureReason {

        String path = TestUtil.BASE_URL + "/closurereason";

        @Test
        @DisplayName(" успех")
        void deleteAccountClosureReasonSuccess() throws Exception {
            String id = "123e4567-e89b-12d3-a456-426655440006";
            mockMvc.perform(patch(path + "/{currAccId}", id)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("OK"));
        }

        @Test
        @DisplayName(" счёт не найден")
        void deleteAccountClosureReason_404() throws Exception {
            String id = "99999999-9999-9999-9999-999999999999";
            mockMvc.perform(patch(path + "/{currAccId}", id)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Счет клиента не найден"));
        }

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#provideData")
        @DisplayName(" некорректные параметры в path")
        void deleteAccountClosureReason_400(String input) throws Exception {
            mockMvc.perform(patch(path + "/{currAccId}", input)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("EP 6.8.3 Получение информации по счету клиента")
    class GetClientAccountInfo {

        String requestId = UUID.randomUUID().toString();
        String path = TestUtil.BASE_URL + "/currentaccount-info";
        ClientAccountInfoResponseDto success = new ClientAccountInfoResponseDto(
                UUID.fromString("123e4567-e89b-12d3-a456-426655440002"),
                "111",
                "123"
        );

        @Test
        @DisplayName("Успешное получение информации по счету клиента")
        void getClientAccountInfoSuccess() throws Exception {
            String curAccId = "123e4567-e89b-12d3-a456-426655440002";
            MvcResult result = mockMvc.perform(get(path + "/{curAccId}", curAccId)
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andReturn();
            String jsonResponse = result.getResponse().getContentAsString();
            String expected = writeDtoAsString(success);
            assertEquals(expected, jsonResponse);
        }

        @Test
        @DisplayName(" счет не найден")
        void getClientAccountInfo_404() throws Exception {
            mockMvc.perform(get(path + "/{curAccId}", "99999999-9999-9999-9999-999999999999")
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Клиент с curAccId: 99999999-9999-9999-9999-999999999999 не найден"));
        }

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#provideData")
        @DisplayName(" некорректные параметры в path")
        void getClientAccountInfo_400(String input) throws Exception {
            mockMvc.perform(get(path + "/{curAccId}", input)
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName(" отсутствует заголовок requestId")
        void getClientAccountInfo_noHeader() throws Exception {
            String curAccId = "123e4567-e89b-12d3-a456-426655440002";
            mockMvc.perform(get(path + "/{curAccId}", curAccId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("EP 9.3.2 Отправка счета на согласование закрытия")
    class SendCloseApprovalById {
        String path = TestUtil.BASE_URL + "/close-approvals";

        @Test
        @DisplayName(" успех")
        void sendCloseApprovalByIdSuccess() throws Exception {
            String id = "123e4567-e89b-12d3-a456-426655440002";
            mockMvc.perform(patch(path + "/{currAccId}", id)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                    .andExpect(jsonPath("$.message").value("Счет отправлен на согласование начальнику"));

        }

        @Test
        @DisplayName(" счет не найден")
        void sendCloseApprovalById_404() throws Exception {
            String id = "99999999-9999-9999-9999-999999999999";
            mockMvc.perform(patch(path + "/{currAccId}", id)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Счет с таким ID не найден."));
        }

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#provideData")
        @DisplayName(" некорректные параметры")
        void sendCloseApprovalById_400(String input) throws Exception {
            mockMvc.perform(patch(path + "/{currAccId}", input)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("EP 9.3.3 Сохранение причины закрытия расчётного счёта")
    class UpdateClosureReasonId {
        String path = TestUtil.BASE_URL + "/closure-reason";
        Integer closureReasonId = 1;
        UpdateClosureReasonRequestDto request = new UpdateClosureReasonRequestDto(closureReasonId);
        String requestId = UUID.randomUUID().toString();
        String correctId = "123e4567-e89b-12d3-a456-426655440002";
        String incorrectId = "99999999-9999-9999-9999-999999999999";
        String serializedRequest = writeDtoAsString(request);
        UpdateClosureReasonResponseDto response = new UpdateClosureReasonResponseDto(
                UUID.fromString(correctId),
                closureReasonId
        );
        String serializedResponse = writeDtoAsString(response);
        UpdateClosureReasonRequestDto emptyRequest = new UpdateClosureReasonRequestDto();
        String serializedEmptyRequest = writeDtoAsString(emptyRequest);

        @Test
        @DisplayName(" успех")
        void updateClosureReasonId_success() throws Exception {
            MvcResult result = mockMvc.perform(patch(path + "/{currAccId}", correctId)
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(serializedRequest))
                    .andExpect(status().isOk())
                    .andReturn();
            String jsonResponse = result.getResponse().getContentAsString();
            assertEquals(serializedResponse, jsonResponse);
        }

        @Test
        @DisplayName(" счет не найден")
        void updateClosureReasonId_404() throws Exception {
            mockMvc.perform(patch(path + "/{currAccId}", incorrectId)
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(serializedRequest))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Счет с таким ID не найден."));
        }

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#provideData")
        @DisplayName(" некорректный id в path")
        void updateClosureReasonId_IncorrectPathId(String input) throws Exception {
            mockMvc.perform(patch(path + "/{currAccId}", input)
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(serializedRequest))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName(" отсутствует заголовок requestId")
        void updateClosureReasonId_NoRequestIdHeader() throws Exception {
            mockMvc.perform(patch(path + "/{currAccId}", correctId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(serializedRequest))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName(" пустой dto в запросе")
        void updateClosureReasonId_EmptyDto() throws Exception {
            mockMvc.perform(patch(path + "/{currAccId}", correctId)
                            .header("requestId", requestId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(serializedEmptyRequest))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("EP 9.5 Просмотр информации о расчетном счете")
    class GetCurrentAccountInfoByCurrAccId {
        String path = TestUtil.BASE_URL + "/currentaccounts/{currAccId}/info";
        String correctId = "123e4567-e89b-12d3-a456-426655440002";
        String incorrectId = "99999999-9999-9999-9999-999999999999";

        CurrentAccountInfoResponseDto dto = CurrentAccountInfoResponseDto.builder()
                .nameClient("ClientName")
                .accountNumber("12345678901234567891")
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .typeAccount(TypeAccount.PAYMENT)
                .codeCurrency("RUB")
                .status(Status.ACTIVE)
                .balance(0.0)
                .openDate(OffsetDateTime.of(2013, 6, 1, 0, 0, 0, 0, ZoneOffset.of("+03:00")))
                .closeDate(null)
                .serviceFee(BigDecimal.valueOf(2).setScale(2))
                .commissionRepaymentDate(OffsetDateTime.of(2025, 9, 25, 10, 10, 10, 0, ZoneOffset.of("+03:00")))
                .build();

        String response = writeDtoAsString(dto);

        @Test
        @DisplayName(" успех")
        void getCurrentAccountInfoByCurrAccId_success() throws Exception {
            when(clientServiceClient.getClientById(UUID.fromString(correctId)))
                    .thenReturn(ClientInfoDto.builder()
                            .nameClient("ClientName")
                            .innClient("1234567890")
                            .ogrnClient("1234567890123")
                            .build());
            MvcResult result = mockMvc.perform(get(path, correctId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andReturn();
            String jsonResponse = result.getResponse().getContentAsString();
            assertEquals(response, jsonResponse);
        }

        @Test
        @DisplayName("Счет не найден")
        void getCurrentAccountInfoByCurrAccId_404() throws Exception {
            mockMvc.perform(get(path, incorrectId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#provideData")
        @DisplayName(" некорректный id в path")
        void getCurrentAccountInfoByCurrAccId_IncorrectId(String input) throws Exception {
            mockMvc.perform(get(path, input)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("EP 9.9 Изменение даты списания комиссии за обслуживание расчетного счета сотрудником банка")
    class AccountChangeRepaymentDate {
        String path = TestUtil.BASE_URL + "/currentaccount/date";
        String incorrectId = "99999999-9999-9999-9999-999999999999";
        String correctId = "123e4567-e89b-12d3-a456-426655440002";
        OffsetDateTime newDateTimeCorrect = OffsetDateTime.now().plusDays(15);
        OffsetDateTime past = OffsetDateTime.now().minusDays(15);

        @Test
        @DisplayName(" успех")
        void accountChangeRepaymentDate_success() throws Exception {

            ChangeRepaymentDateRequestDto dto = ChangeRepaymentDateRequestDto.builder()
                    .currAccId(UUID.fromString(correctId))
                    .commissionRepaymentDate(newDateTimeCorrect)
                    .build();
            ChangeRepaymentDateResponseDto expectedDto = ChangeRepaymentDateResponseDto.builder()
                    .message("Данные успешно изменены")
                    .commissionRepaymentDate(newDateTimeCorrect)
                    .build();

            String correctRequest = writeDtoAsString(dto);
            String expectedJson = writeDtoAsString(expectedDto);

            MvcResult result = mockMvc.perform(patch(path)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(correctRequest))
                    .andExpect(status().isOk())
                    .andReturn();

            String jsonResponse = result.getResponse().getContentAsString();
            assertEquals(expectedJson, jsonResponse);
        }

        @Test
        @DisplayName(" аккаунт не найден")
        void accountChangeRepaymentDate_404() throws Exception {
            ChangeRepaymentDateRequestDto dto = ChangeRepaymentDateRequestDto.builder()
                    .currAccId(UUID.fromString(incorrectId))
                    .commissionRepaymentDate(newDateTimeCorrect)
                    .build();
            String request = writeDtoAsString(dto);

            mockMvc.perform(patch(path)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isNotFound());
        }

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#incorrectAccountChangeRepaymentDateRequestDto")
        @DisplayName("частично или полностью отсутствуют параметры в запросе")
        void accountChangeRepaymentDate_incorrectDto_400Null(ChangeRepaymentDateRequestDto dto) throws Exception {
            String request = writeDtoAsString(dto);

            mockMvc.perform(patch(path)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isBadRequest());
        }

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#provideOffsetDateTimeTooOldOrTooNew")
        @DisplayName("неправильное время")
        void accountChangeRepaymentDate_incorrectTime_400(OffsetDateTime time) throws Exception {
            ChangeRepaymentDateRequestDto dto = ChangeRepaymentDateRequestDto.builder()
                    .currAccId(UUID.fromString(correctId))
                    .commissionRepaymentDate(time)
                    .build();
            String request = writeDtoAsString(dto);

            mockMvc.perform(patch(path)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isBadRequest());
        }
    }


    @Nested
    @DisplayName("EP 9.11 Согласование закрытия расчетного счёта")
    class ApproveOrRejectAccountClosing {

        String path = TestUtil.BASE_URL + "/closeaccount/{action}";
        String correctAccountNumber = "09876543210987654325";
        String incorrectAccountNumber = "12345678901234567891";

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#provideapproveOrRejectSuccess")
        @DisplayName("Успешное применение обоих действий")
        void approveOrRejectAccountClosing_success(ApproveOrRejectClosing action,
                                                   String accountNumber) throws Exception {
            ApproveOrRejectAccountClosingRequest correctRequest = ApproveOrRejectAccountClosingRequest.builder()
                    .accountNumber(accountNumber)
                    .build();

            String request = writeDtoAsString(correctRequest);

            mockMvc.perform(patch(path, action.getValue())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Null в параметрах dto")
        void approveOrRejectAccountClosing_nullParamDto() throws Exception {
            ApproveOrRejectAccountClosingRequest correctRequest = ApproveOrRejectAccountClosingRequest.builder()
                    .accountNumber(null)
                    .build();

            String request = writeDtoAsString(correctRequest);

            mockMvc.perform(patch(path, ApproveOrRejectClosing.APPROVE.getValue())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Аккаунт не найден")
        void approveOrRejectAccountClosing_404() throws Exception {
            ApproveOrRejectAccountClosingRequest correctRequest = ApproveOrRejectAccountClosingRequest.builder()
                    .accountNumber("99999999999999999999")
                    .build();
            String request = writeDtoAsString(correctRequest);
            mockMvc.perform(patch(path, ApproveOrRejectClosing.APPROVE.getValue())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isNotFound());
        }

        @ParameterizedTest
        @MethodSource("aston.lab.currentaccount.integration.CurrentAccountControllerIT#provideData")
        @DisplayName("некорректные параметры в path")
        void approveOrRejectAccountClosing_incorrectPath(String action) throws Exception {
            ApproveOrRejectAccountClosingRequest correctRequest = ApproveOrRejectAccountClosingRequest.builder()
                    .accountNumber(correctAccountNumber)
                    .build();
            String request = writeDtoAsString(correctRequest);
            mockMvc.perform(patch(path, action)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Попытка подтвердить закрытие аккаунта не в статусе UNDER_REVIEW")
        void approveOrRejectAccountClosing_accNotUnderReview() throws Exception {
            ApproveOrRejectAccountClosingRequest correctRequest = ApproveOrRejectAccountClosingRequest.builder()
                    .accountNumber(incorrectAccountNumber)
                    .build();
            String request = writeDtoAsString(correctRequest);
            mockMvc.perform(patch(path, ApproveOrRejectClosing.APPROVE.getValue()
                    )
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isBadRequest());
        }

    }


    /**
     * =================== Utils =====================
     */

    String writeDtoAsString(Object dto) {
        try {
            return objectMapper.writeValueAsString(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Something went wrong";
    }

    static Stream<String> provideData() {
        return Stream.of(
                "12345678901234567890",
                "123456789012",
                "1234567890",
                ";drop table;",
                "",
                "null"
        );
    }

    static Stream<Arguments> incorrectAccountChangeRepaymentDateRequestDto() {
        return Stream.of(
                Arguments.of(
                        ChangeRepaymentDateRequestDto.builder()
                                .currAccId(UUID.fromString("123e4567-e89b-12d3-a456-426655440002"))
                                .build()
                ),
                Arguments.of(
                        ChangeRepaymentDateRequestDto.builder()
                                .commissionRepaymentDate(OffsetDateTime.parse("2025-11-25T10:10:10+03"))
                                .build()
                ),
                Arguments.of(
                        ChangeRepaymentDateRequestDto.builder()
                                .build()
                )
        );
    }

    static Stream<Arguments> provideOffsetDateTimeTooOldOrTooNew() {
        return Stream.of(
                Arguments.of(
                        OffsetDateTime.now().minusDays(15)
                ),
                Arguments.of(
                        OffsetDateTime.now().plusDays(33)
                )
        );
    }

    static Stream<Arguments> provideapproveOrRejectSuccess() {
        return Stream.of(
                Arguments.of(
                        ApproveOrRejectClosing.APPROVE,
                        "09876543210987654325"
                ),
                Arguments.of(
                        ApproveOrRejectClosing.REJECT,
                        "09876543210987654326"
                )
        );
    }

}