package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.data.constant.TypeAccount;
import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.data.model.BankDetails;
import aston.lab.currentaccount.data.model.ClientAccount;
import aston.lab.currentaccount.data.model.ClosureReason;
import aston.lab.currentaccount.data.model.Currency;
import aston.lab.currentaccount.data.projection.ActiveClientAccountInfoProjection;
import aston.lab.currentaccount.data.projection.ClientAccountInfoProjection;
import aston.lab.currentaccount.data.repository.BankAccountRepository;
import aston.lab.currentaccount.data.repository.BankDetailsRepository;
import aston.lab.currentaccount.data.repository.ClientAccountRepository;
import aston.lab.currentaccount.data.repository.CurrencyRepository;
import aston.lab.currentaccount.data.repository.TransactionAccountRepository;
import aston.lab.currentaccount.dto.ApproveOrRejectAccountClosingDto;
import aston.lab.currentaccount.dto.ApproveOrRejectAccountClosingRequest;
import aston.lab.currentaccount.dto.ApproveOrRejectClosing;
import aston.lab.currentaccount.dto.BankAccountsInfoPageResponseDto;
import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto;
import aston.lab.currentaccount.dto.ChangeRepaymentDateRequestDto;
import aston.lab.currentaccount.dto.ChangeRepaymentDateResponseDto;
import aston.lab.currentaccount.dto.CheckTransactionsExistResponseDto;
import aston.lab.currentaccount.dto.ClientAccountInfo;
import aston.lab.currentaccount.dto.ClientAccountInfoResponseDto;
import aston.lab.currentaccount.dto.ClientAccountResponseDto;
import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;
import aston.lab.currentaccount.dto.CreateBankAccountRequestDto;
import aston.lab.currentaccount.dto.CreateBankAccountResponseDto;
import aston.lab.currentaccount.dto.CurrentAccountInfoResponseDto;
import aston.lab.currentaccount.dto.DeleteAccountClosureReasonResponseDto;
import aston.lab.currentaccount.dto.LockOrUnlockAccountRequestDto;
import aston.lab.currentaccount.dto.LockOrUnlockAccountResponseDto;
import aston.lab.currentaccount.dto.MainAccountAssignmentRequestDto;
import aston.lab.currentaccount.dto.MainAccountAssignmentResponseDto;
import aston.lab.currentaccount.dto.UpdateClosureReasonResponseDto;
import aston.lab.currentaccount.exception.AccountConflictException;
import aston.lab.currentaccount.exception.AccountNotAwaitingConfirmation;
import aston.lab.currentaccount.exception.BankAccountStatusException;
import aston.lab.currentaccount.exception.ClientStatusConflictException;
import aston.lab.currentaccount.exception.InvalidReferenceException;
import aston.lab.currentaccount.exception.NotFoundException;
import aston.lab.currentaccount.integration.kafka.producer.service.KafkaSenderServiceOutbox;
import aston.lab.currentaccount.integration.client.service.ClientService;
import aston.lab.currentaccount.service.mapper.BankAccountMapper;
import aston.lab.currentaccount.service.mapper.ClientAccountMapper;
import aston.lab.currentaccount.service.mapper.CurrentAccountMapper;
import aston.lab.currentaccount.service.mapper.KafkaMessageMapper;
import aston.lab.currentaccount.service.validator.ValidationService;
import aston.lab.currentaccount.util.MessageUtils;
import aston.lab.currentaccount.util.TestUtil;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit-тесты для BankAccountServiceImpl")
class BankAccountServiceImplTest {

    private static final UUID CURR_ACC_ID = UUID.randomUUID();

    private static BankAccount bankAccount;
    private static ClientAccount clientAccount;
    private static Currency currency;
    private static BankDetails bankDetails;

    @Mock
    private CurrencyRepository currencyRepository;
    @Mock
    private ClientAccountRepository clientAccountRepository;
    @Mock
    private BankAccountRepository bankAccountRepository;
    @Mock
    ClientAccountMapper clientAccountMapper;
    @Mock
    private BankDetailsRepository bankDetailsRepository;
    @Mock
    private TransactionAccountRepository transactionAccountRepository;
    @Spy
    private ValidationService validator;
    @Spy
    private BankAccountMapper bankAccountMapper = Mappers.getMapper(BankAccountMapper.class);
    @Mock
    private ClientAccountInfoProjection clientAccountInfoProjection;
    @Mock
    private KafkaSenderServiceOutbox kafkaSenderServiceOutbox;
    @Mock
    private KafkaMessageMapper kafkaMessageMapper;
    @Mock
    private MessageUtils messageUtils;
    @Mock
    private ClientService clientService;
    @Mock
    private CurrentAccountMapper currentAccountMapper;
    @InjectMocks
    private BankAccountServiceImpl bankAccountService;


    @Nested
    @DisplayName("Тесты по созданию расчётного счёта EP 9.1")
    class CreateBankAccountTest {

        private static CreateBankAccountRequestDto createBankAccountRequestDto;
        private static CreateBankAccountResponseDto createBankAccountResponseDto;

        @BeforeEach
        void setUp() {
            bankAccount = TestUtil.createbankAccount();
            bankDetails = TestUtil.createBankDetails();
            currency = TestUtil.createCurrency();
            clientAccount = TestUtil.createClientAccount();
            createBankAccountRequestDto = TestUtil.createBankAccountRequestDto();
            createBankAccountResponseDto = TestUtil.createBankAccountResponseDto();
        }

        public static Stream<Arguments> provideNullDataToEP91CreateBankAccount() {
            return Stream.of(

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(UUID.randomUUID())
                                                            .legalStatus(0)
                                                            .openPurpose(0)
                                                            .accountCurrency(null)
                                                            .unitCode(0)
                                                            .typeAccount(TypeAccount.PAYMENT)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(UUID.randomUUID())
                                                            .status(Status.ACTIVE)
                                                            .build()),

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(null)
                                                            .legalStatus(0)
                                                            .openPurpose(0)
                                                            .accountCurrency(0)
                                                            .unitCode(0)
                                                            .typeAccount(TypeAccount.PAYMENT)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(UUID.randomUUID())
                                                            .status(Status.ACTIVE)
                                                            .build()),

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(UUID.randomUUID())
                                                            .legalStatus(0)
                                                            .openPurpose(0)
                                                            .accountCurrency(0)
                                                            .unitCode(0)
                                                            .typeAccount(TypeAccount.PAYMENT)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(null)
                                                            .status(Status.ACTIVE)
                                                            .build()),

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(UUID.randomUUID())
                                                            .legalStatus(null)
                                                            .openPurpose(0)
                                                            .accountCurrency(0)
                                                            .unitCode(0)
                                                            .typeAccount(TypeAccount.PAYMENT)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(UUID.randomUUID())
                                                            .status(Status.ACTIVE)
                                                            .build()),

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(UUID.randomUUID())
                                                            .legalStatus(0)
                                                            .openPurpose(null)
                                                            .accountCurrency(0)
                                                            .unitCode(0)
                                                            .typeAccount(TypeAccount.PAYMENT)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(UUID.randomUUID())
                                                            .status(Status.ACTIVE)
                                                            .build()),

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(UUID.randomUUID())
                                                            .legalStatus(0)
                                                            .openPurpose(0)
                                                            .accountCurrency(null)
                                                            .unitCode(0)
                                                            .typeAccount(TypeAccount.PAYMENT)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(UUID.randomUUID())
                                                            .status(Status.ACTIVE)
                                                            .build()),

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(UUID.randomUUID())
                                                            .legalStatus(0)
                                                            .openPurpose(0)
                                                            .accountCurrency(0)
                                                            .unitCode(null)
                                                            .typeAccount(TypeAccount.PAYMENT)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(UUID.randomUUID())
                                                            .status(Status.ACTIVE)
                                                            .build()),

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(UUID.randomUUID())
                                                            .legalStatus(0)
                                                            .openPurpose(0)
                                                            .accountCurrency(0)
                                                            .unitCode(0)
                                                            .typeAccount(null)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(UUID.randomUUID())
                                                            .status(Status.ACTIVE)
                                                            .build()),

                    Arguments.of(CreateBankAccountRequestDto.builder()
                                                            .clientId(UUID.randomUUID())
                                                            .legalStatus(null)
                                                            .openPurpose(0)
                                                            .accountCurrency(0)
                                                            .unitCode(0)
                                                            .typeAccount(TypeAccount.PAYMENT)
                                                            .codeCurrency("RUB")
                                                            .bankDetailsId(UUID.randomUUID())
                                                            .status(Status.ACTIVE)
                                                            .build())
            );
        }

        @Test
        @DisplayName("Успешное создание расчётного счёта")
        void createBankAccount_returnsCreateBankAccountResponseDto_whenSuccess() {
            when(currencyRepository.findById(any(String.class)))
                    .thenReturn(Optional.of(currency));
            when(bankDetailsRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(bankDetails));
            when(clientAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(clientAccount));
            when(bankAccountRepository.getNextValueAccountSeq())
                    .thenReturn(1);
            when(bankAccountRepository.save(any(BankAccount.class)))
                    .thenReturn(bankAccount);

            CreateBankAccountResponseDto dto = bankAccountService.createBankAccount(createBankAccountRequestDto);

            verify(bankAccountRepository, times(1)).save(any(BankAccount.class));
            assertEquals(createBankAccountResponseDto, dto);

        }

        @Test
        @DisplayName("Получение InvalidReferenceException при несуществующем входном codeCurrency")
        void createBankAccount_throwsInvalidReferenceException_whenCodeCurrencyIsInvalid() {
            createBankAccountRequestDto.setCodeCurrency("RUU");

            assertThrows(InvalidReferenceException.class,
                         () -> bankAccountService.createBankAccount(createBankAccountRequestDto));

            verify(currencyRepository, times(1)).findById(any());
        }

        @Test
        @DisplayName("Получение InvalidReferenceException при несуществующем входном clientAccount")
        void createBankAccount_throwsInvalidReferenceException_whenClientAccountIsInvalid() {
            createBankAccountRequestDto.setClientId(UUID.randomUUID());
            when(currencyRepository.findById(any(String.class)))
                    .thenReturn(Optional.of(currency));

            assertThrows(InvalidReferenceException.class,
                         () -> bankAccountService.createBankAccount(createBankAccountRequestDto));

            verify(clientAccountRepository, times(1)).findById(any(UUID.class));
        }

        @Test
        @DisplayName("Получение InvalidReferenceException при несуществующем входном bankDetails")
        void createBankAccount_throwsInvalidReferenceException_whenBankDetailsIsInvalid() {
            createBankAccountRequestDto.setBankDetailsId(UUID.randomUUID());
            when(currencyRepository.findById(any(String.class)))
                    .thenReturn(Optional.of(currency));
            when(clientAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(clientAccount));

            assertThrows(InvalidReferenceException.class,
                         () -> bankAccountService.createBankAccount(createBankAccountRequestDto));

            verify(bankDetailsRepository, times(1)).findById(any(UUID.class));
        }

        @ParameterizedTest
        @MethodSource("provideNullDataToEP91CreateBankAccount")
        @DisplayName("Получение IllegalArgumentException при null в необходимых полях dto")
        void createBankAccount_throwsIllegalArgumentException_whenInputParametersIsNull(CreateBankAccountRequestDto dto) {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.createBankAccount(dto));
        }

        @Test
        @DisplayName("Получение IllegalArgumentException при null вместо dto")
        void createBankAccount_throwsIllegalArgumentException_whenDTOIsNull() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.createBankAccount(null));
        }
    }

    @Nested
    @DisplayName("Тесты для метода сервиса getClientAccountInfo")
    class GetClientAccountInfo {

        static final UUID VALID_UUID = UUID.randomUUID();

        static final UUID NON_EXISTENT_UUID = UUID.randomUUID();

        static final ClientAccountInfoProjection projection = mock(ClientAccountInfoProjection.class);

        static final ClientAccountInfoResponseDto VALID_RESPONSE_DTO =
                ClientAccountInfoResponseDto.builder()
                                            .clientId(UUID.randomUUID())
                                            .bic("044525225")
                                            .swiftCode("EVGRRUMS")
                                            .build();

        @Test
        @DisplayName("Успешное получение информации по расчетному счету клиента")
        void getClientAccountInfo_ShouldReturnOk_WhenRequestIsValid() {
            when(bankAccountRepository.findClientAccountInfoByCurAccId(VALID_UUID))
                    .thenReturn(Optional.of(projection));
            when(clientAccountMapper.toClientAccountInfo(projection)).thenReturn(VALID_RESPONSE_DTO);

            ClientAccountInfoResponseDto result = bankAccountService.getClientAccountInfo(VALID_UUID);

            assertThat(result)
                    .isNotNull()
                    .usingRecursiveComparison()
                    .isEqualTo(VALID_RESPONSE_DTO);

        }

        @Test
        @DisplayName("Ошибка 404, если данные по указанному curAccId не найдены в БД")
        void getClientAccountInfo_ShouldReturnNotFound_WhenRequestNotFound() {
            when(bankAccountRepository.findClientAccountInfoByCurAccId(NON_EXISTENT_UUID))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> bankAccountService.getClientAccountInfo(NON_EXISTENT_UUID))
                    .isInstanceOf(EntityNotFoundException.class);
        }

        @Test
        @DisplayName("Получение IllegalArgumentException при null вместо UUID в параметрах")
        void getClientAccountInfo_ShouldThrowIllegalArgument_WhenRequestUUIDIsNull() {
            assertThatThrownBy(() -> bankAccountService.getClientAccountInfo(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("curAccId cannot be null");
        }

    }

    @Nested
    @DisplayName("EP 9.2 Просмотр реестра счетов с использованием фильтрации")
    class GetAccountsWithFiltering {

        @Test
        @DisplayName("Должно вернуть пустой список счетов и параметры пагинации, если аккаунты не были найдены")
        void getInfoWithFiltering_whenEmptySearchResult_returnResponseWithEmptyData() {

            BankAccountsInfoWithFilteringRequestDto filters = TestUtil.EP_9_2.paramsWithNoMatchingAccounts();
            Page<BankAccount> bankAccountsPage = TestUtil.EP_9_2.bankAccountsEmptyPage();
            doReturn(bankAccountsPage).when(bankAccountRepository).findAll(ArgumentMatchers.<Specification<BankAccount>>any(),
                                                                           any(Pageable.class));

            BankAccountsInfoPageResponseDto response = bankAccountService.getInfoWithFiltering(filters);

            verify(validator).validateFilters(any(BankAccountsInfoWithFilteringRequestDto.class));
            verify(bankAccountMapper, never()).toBankAccountInfo(any(BankAccount.class));
            assertEquals(1, response.getPagination().getCurrentPage());
            assertEquals(20, response.getPagination().getPageSize());
            assertEquals(0, response.getPagination().getTotalPages());
            assertEquals(0, response.getPagination().getTotalItems());
            assertEquals(0, response.getPagination().getItemsOnPage());
            assertEquals(0, response.getData().size());
        }

        @Test
        @DisplayName("Должно вернуть список аккаунтов и параметры пагинации, если аккаунты были найдены")
        void getInfoWithFiltering_whenNotEmptySearchResult_returnResponseWithInfoPage() {

            BankAccountsInfoWithFilteringRequestDto filters = TestUtil.EP_9_2.paramsWithMatchingAccounts();
            Page<BankAccount> bankAccountsPage = TestUtil.EP_9_2.bankAccountsPage();
            doReturn(bankAccountsPage).when(bankAccountRepository).findAll(ArgumentMatchers.<Specification<BankAccount>>any(),
                                                                           any(Pageable.class));

            BankAccountsInfoPageResponseDto response = bankAccountService.getInfoWithFiltering(filters);

            verify(validator).validateFilters(any(BankAccountsInfoWithFilteringRequestDto.class));
            verify(bankAccountMapper, times(15)).toBankAccountInfo(any(BankAccount.class));
            assertEquals(1, response.getPagination().getCurrentPage());
            assertEquals(20, response.getPagination().getPageSize());
            assertEquals(3, response.getPagination().getTotalPages());
            assertEquals(55, response.getPagination().getTotalItems());
            assertEquals(15, response.getPagination().getItemsOnPage());
            assertEquals(15, response.getData().size());
        }

        @Test
        @DisplayName("Получение IllegalArgumentException при null вместо фильтров")
        void getInfoWithFiltering_shouldThrowIllegalArgument_whenFiltersIsNull() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.getInfoWithFiltering(null));
        }
    }

    @Nested
    @DisplayName("EP 9.3.1 Удаление причины закрытия расчетного счета")
    class DeleteAccountClosureReason {

        @Test
        @DisplayName(value = "Успешное удаление информации о причине закрытия счета")
        void deleteAccountClosureReason_is_ok() {

            BankAccount mockAccount = new BankAccount();
            int closureReason = 0;
            mockAccount.setClosureReason(new ClosureReason());

            when(bankAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(mockAccount));
            when(bankAccountRepository.save(any(BankAccount.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            DeleteAccountClosureReasonResponseDto result = bankAccountService
                    .deleteAccountClosureReason(UUID.randomUUID());

            assertEquals("OK", result.getMessage());
            Assertions.assertNull(mockAccount.getClosureReason());
            verify(bankAccountRepository, times(1)).findById(any(UUID.class));
            verify(bankAccountRepository, times(1)).save(mockAccount);
        }

        @Test
        @DisplayName(value = "Попытка обновления поля closure_reason_id по несуществующему счету")
        void deleteAccountClosureReason_account_not_exist() {
            when(bankAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.empty());

            EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> bankAccountService
                    .deleteAccountClosureReason(UUID.randomUUID()));
            assertEquals("Счет клиента не найден", exception.getMessage());

            verify(bankAccountRepository, times(1)).findById(any(UUID.class));
            verify(bankAccountRepository, never()).save(any(BankAccount.class));
        }

        @Test
        @DisplayName(value = "Попытка обновления поля при null во входных параметрах")
        void deleteAccountClosureReason_currAccId_is_null() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.deleteAccountClosureReason(null));
        }
    }

    @Nested
    @DisplayName("EP 9.3.2 Отправка на согласование закрытия расчетного счета")
    class SendCloseApproval {

        @Test
        @DisplayName("Проверка отправки на согласование: счет не существует")
        void sendCloseApprovalShouldThrowWhenNotFound() {
            UUID id = UUID.randomUUID();
            when(bankAccountRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(EntityNotFoundException.class, () -> bankAccountService.sendCloseApproval(id));
        }

        @Test
        @DisplayName("Проверка отправки на согласование: счет найден и обновлён")
        void sendCloseApprovalShouldUpdateStatus() {
            UUID id = UUID.randomUUID();
            BankAccount account = new BankAccount();

            when(bankAccountRepository.findById(id)).thenReturn(Optional.of(account));

            bankAccountService.sendCloseApproval(id);

            assertThat(account.getStatus()).isEqualTo(Status.UNDER_REVIEW);
            verify(bankAccountRepository).save(account);
        }

        @Test
        @DisplayName("Проверка отправки на согласование: null в параметре id")
        void sendCloseApprovalShouldThrowOnNullId() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.sendCloseApproval(null));
        }
    }

    @Nested
    @DisplayName("EP 9.3.3 Сохранение причины закрытия расчетного счета")
    class UpdateClosureReason {

        ClosureReason closureReason = ClosureReason.builder()
                                                   .id(1)
                                                   .build();

        @Test
        @DisplayName("Изменение причины удаления: счет не существует")
        void updateClosureReasonShouldThrow() {
            UUID id = UUID.randomUUID();
            doReturn(0).when(bankAccountRepository).updateBankAccountClosureReasonId(id, closureReason);
            assertThrows(EntityNotFoundException.class, () -> bankAccountService.updateClosureReasonAtomic(id, 1));
        }

        @Test
        @DisplayName("Изменение причины удаления: счет найден")
        void updateClosureReasonShouldBeGood() {
            UUID id = UUID.randomUUID();
            UpdateClosureReasonResponseDto expected = new UpdateClosureReasonResponseDto(id, 1);
            doReturn(1).when(bankAccountRepository).updateBankAccountClosureReasonId(id, closureReason);

            UpdateClosureReasonResponseDto actual = bankAccountService.updateClosureReasonAtomic(id, 1);

            verify(bankAccountRepository, times(1)).updateBankAccountClosureReasonId(id, closureReason);
            assertEquals(expected, actual);
        }

        @Test
        @DisplayName("Изменение причины удаления: null вместо UUID")
        void updateClosureReasonNullUuid() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.updateClosureReasonAtomic(null, 1));
        }

    }

    @Nested
    @DisplayName("EP 9.3.4 Проверка наличия транзакций по расчетному счету")
    class CheckTransactionsExist {

        @Test
        @DisplayName("Должно вернуть результат проверки, при существовании расчетного счета")
        void checkTransactionsExist_whenBankAccountExists_returnCheckingResult() {
            UUID currAccId = UUID.fromString("00000001-0001-0001-0001-000000000001");
            when(bankAccountRepository.existsById(any(UUID.class))).thenReturn(true);
            when(transactionAccountRepository.existsByBankAccount_CurrAccId(any(UUID.class))).thenReturn(true);

            CheckTransactionsExistResponseDto response = bankAccountService.checkTransactionsExist(currAccId);

            verify(bankAccountRepository).existsById(any(UUID.class));
            verify(transactionAccountRepository).existsByBankAccount_CurrAccId(any(UUID.class));
            assertEquals("00000001-0001-0001-0001-000000000001", response.getCurrAccId().toString());
            assertEquals(true, response.getHasTransactions());
        }

        @Test
        @DisplayName("Должно выбрасывать EntityNotFoundException, если расчетный счет не существует")
        void checkTransactionsExist_whenBankAccountNotExists_throwsEntityNotFoundException() {
            UUID currAccId = UUID.fromString("00000001-0001-0001-0001-000000000001");
            when(bankAccountRepository.existsById(any(UUID.class))).thenReturn(false);

            assertThrows(EntityNotFoundException.class, () -> bankAccountService.checkTransactionsExist(currAccId));
            verify(bankAccountRepository).existsById(any(UUID.class));
            verify(transactionAccountRepository, never()).existsByBankAccount_CurrAccId(any(UUID.class));
        }

        @Test
        @DisplayName("Должно выбрасывать IllegalArgumentException при null на входе")
        void checkTransactionsExist_whenUuidIsNull_throwsIllegalArgumentException() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.checkTransactionsExist(null));
        }
    }

    @Nested
    @DisplayName("EP 9.5 Просмотр информации о расчетном счете")
    class GetCurrentAccountInfoTest {

        @Test
        @DisplayName("Успешное получение информации о расчетном счете")
        void getCurrentAccountInfo_returnsCurrentAccountInfoResponseDto_whenSuccess() {
            BankAccount bankAccount = TestUtil.createbankAccount();
            UUID currAccId = bankAccount.getCurrAccId();
            CurrentAccountInfoResponseDto expectedResponse = new CurrentAccountInfoResponseDto();
            ClientInfoDto client = ClientInfoDto.builder()
                    .nameClient(expectedResponse.getNameClient())
                    .innClient(expectedResponse.getInnClient())
                    .ogrnClient(expectedResponse.getOgrnClient())
                    .build();
            when(bankAccountRepository.findWithCurrencyByCurrAccId(currAccId))
                    .thenReturn(Optional.of(bankAccount));
            when(clientService.getClientInfo(currAccId))
                    .thenReturn(client);
            when(currentAccountMapper.toCurrentAccountInfoResponse(bankAccount, client))
                    .thenReturn(expectedResponse);

            CurrentAccountInfoResponseDto result = bankAccountService.getCurrentAccountInfo(currAccId);

            assertNotNull(result);
            assertEquals(expectedResponse, result);
            verify(bankAccountRepository, times(1)).findWithCurrencyByCurrAccId(currAccId);
            verify(clientService, times(1)).getClientInfo(currAccId);
            verify(currentAccountMapper, times(1)).toCurrentAccountInfoResponse(bankAccount, client);
        }

        @Test
        @DisplayName("Выброс EntityNotFoundException при несуществующем currAccId")
        void getCurrentAccountInfo_throwsEntityNotFoundException_whenAccountNotFound() {
            UUID currAccId = UUID.randomUUID();

            when(bankAccountRepository.findWithCurrencyByCurrAccId(currAccId))
                    .thenReturn(Optional.empty());
            when(messageUtils.getMessage("error.bad.request", currAccId))
                    .thenReturn("bad request");
            when(messageUtils.getMessage("error.account.not.found", currAccId))
                    .thenReturn("Счет не найден");

            EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                                                             () -> bankAccountService.getCurrentAccountInfo(currAccId));

            assertEquals("Счет не найден", exception.getMessage());
            verify(bankAccountRepository, times(1)).findWithCurrencyByCurrAccId(currAccId);
            verify(clientService, never()).getClientInfo(any());
            verify(currentAccountMapper, never()).toCurrentAccountInfoResponse(any(), any());
        }

        @Test
        @DisplayName("Выброс IllegalArgumentException при null на входе")
        void getCurrentAccountInfo_throwsIllegalArgumentException_whenUuidIsNull() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.getCurrentAccountInfo(null));
        }
    }

    @Nested
    @DisplayName("EP 9.3 Закрытие расчетного счета")
    class CloseBankAccount {

        private BankAccount bankAccount;

        @Test
        @DisplayName(value = "Успешное закрытие счёта")
        void closeBankAccount_is_ok() {
            bankAccount = BankAccount.builder()
                                     .status(Status.ACTIVE)
                                     .debt(false)
                                     .balance(BigDecimal.valueOf(0)).build();
            when(bankAccountRepository.findById(any()))
                    .thenReturn(Optional.of(bankAccount));
            assertEquals(Status.CLOSED.toString(), bankAccountService.closeBankAccount(CURR_ACC_ID).getStatus());
        }

        @Test
        @DisplayName(value = "Счёт не найден")
        void closeBankAccount_not_found() {
            when(bankAccountRepository.findById(any()))
                    .thenReturn(Optional.empty());
            assertThrows(NotFoundException.class, () -> bankAccountService.closeBankAccount(CURR_ACC_ID));
        }

        @Test
        @DisplayName(value = "Закрытие счета невозможно. Недопустимый текущий статус счета")
        void closeBankAccount_when_status_is_wrong() {
            bankAccount = BankAccount.builder()
                                     .status(Status.CLOSED)
                                     .balance(BigDecimal.valueOf(0)).build();
            when(bankAccountRepository.findById(any()))
                    .thenReturn(Optional.of(bankAccount));
            assertThrows(AccountConflictException.class, () -> bankAccountService.closeBankAccount(CURR_ACC_ID));
        }

        @Test
        @DisplayName(value = "Закрытие счета невозможно. Наличие средств на счете")
        void closeBankAccount_positive_balance() {
            bankAccount = BankAccount.builder()
                                     .status(Status.ACTIVE)
                                     .balance(BigDecimal.valueOf(1)).build();
            when(bankAccountRepository.findById(any()))
                    .thenReturn(Optional.of(bankAccount));
            assertThrows(AccountConflictException.class, () -> bankAccountService.closeBankAccount(CURR_ACC_ID));
        }

        @Test
        @DisplayName(value = "Закрытие счета невозможно. Наличие задолженности на счете")
        void closeBankAccount_with_debt() {
            bankAccount = BankAccount.builder()
                                     .status(Status.ACTIVE)
                                     .debt(true)
                                     .balance(BigDecimal.valueOf(0)).build();
            when(bankAccountRepository.findById(any()))
                    .thenReturn(Optional.of(bankAccount));
            assertThrows(AccountConflictException.class, () -> bankAccountService.closeBankAccount(CURR_ACC_ID));
        }

        @Test
        @DisplayName("Закрытие счета: null на входе")
        void closeBankAccount_UuidIsNull() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.closeBankAccount(null));
        }

    }

    @Nested
    @DisplayName("Тесты по Блокировке / Разблокировке расчётного счёта EP 9.8")
    class LockOrUnlockBankAccountTest {

        private static BankAccount bankAccount;

        @BeforeEach
        void setUp() {
            bankAccount = TestUtil.createbankAccount();
        }

        @Test
        @DisplayName("Успешная блокировка расчётного счёта")
        void lockBankAccount_returnsLockOrUnlockAccountResponseDto_whenSuccess() {
            when(bankAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(bankAccount));
            when(bankAccountMapper.bankAccountToLockOrUnlockAccountResponseDto(any(BankAccount.class)))
                    .thenReturn(TestUtil.createLockAccountResponseDto());

            LockOrUnlockAccountResponseDto dto = bankAccountService.changeStatusAccount(
                    (TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.BLOCKED,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440002"))));

            verify(bankAccountRepository, times(1)).save(any(BankAccount.class));
            assertEquals(TestUtil.createLockAccountResponseDto(), dto);
        }

        @Test
        @DisplayName("Успешная разблокировка расчётного счёта")
        void unlockBankAccount_returnsLockOrUnlockAccountResponseDto_whenSuccess() {
            bankAccount.setStatus(Status.BLOCKED);

            when(bankAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(bankAccount));
            when(bankAccountMapper.bankAccountToLockOrUnlockAccountResponseDto(any(BankAccount.class)))
                    .thenReturn(TestUtil.createUnlockAccountResponseDto());

            LockOrUnlockAccountResponseDto dto = bankAccountService.changeStatusAccount(
                    TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.ACTIVE,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440004")));

            verify(bankAccountRepository, times(1)).save(any(BankAccount.class));
            assertEquals(TestUtil.createUnlockAccountResponseDto(), dto);

        }

        @Test
        @DisplayName("Ошибка: счёт не найден")
        void changeStatusAccount_throwsBankAccountNotFoundException_whenAccountNotFound() {
            when(bankAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.empty());

            assertThrows(EntityNotFoundException.class, () ->
                    bankAccountService.changeStatusAccount(TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.ACTIVE,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440004")))
            );

            verify(bankAccountRepository, never()).save(any());
        }

        @Test
        @DisplayName("Ошибка: новый статус совпадает с текущим")
        void changeStatusAccount_throwsClientStatusConflictException_whenStatusIsSame() {
            bankAccount.setStatus(Status.BLOCKED);
            bankAccount.setCurrAccId(UUID.fromString("123e4567-e89b-12d3-a456-426655440004"));

            when(bankAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(bankAccount));

            assertThrows(ClientStatusConflictException.class, () ->
                    bankAccountService.changeStatusAccount(TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.BLOCKED,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440002"))
                    ));

            verify(bankAccountRepository, never()).save(any());
        }

        @Test
        @DisplayName("Ошибка: текущий статус не позволяет смену")
        void changeStatusAccount_throwsClientStatusConflictException_whenStatusNotAllowed() {
            bankAccount.setStatus(Status.CLOSED);
            bankAccount.setCurrAccId(UUID.fromString("123e4567-e89b-12d3-a456-426655440004"));

            when(bankAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(bankAccount));

            assertThrows(ClientStatusConflictException.class, () ->
                    bankAccountService.changeStatusAccount(TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.ACTIVE,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440004")
                    )));

            verify(bankAccountRepository, never()).save(any());
        }

        @Test
        @DisplayName("Ошибка: null вместо dto на входе")
        void changeStatusAccount_throwsIllegalArgumentException_whenDtoIsNull() {
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.changeStatusAccount(null));
        }

        @Test
        @DisplayName("Ошибка: null в полях dto")
        void changeStatusAccount_throwsIllegalArgumentException_whenDtoHasNullFields() {
            assertThrows(IllegalArgumentException.class, () ->
                    bankAccountService.changeStatusAccount(TestUtil.createLockOrUnlockAccountRequestDto(
                            null,
                            UUID.fromString("123e4567-e89b-12d3-a456-426655440004")
                    )));
            assertThrows(IllegalArgumentException.class, () ->
                    bankAccountService.changeStatusAccount(TestUtil.createLockOrUnlockAccountRequestDto(
                            LockOrUnlockAccountRequestDto.StatusEnum.ACTIVE,
                            null
                    )));
        }

    }

    @Nested
    @DisplayName("Тесты по замене даты списания комиссии с расчетного счёта EP 9.9")
    class ChangeRepaymentDateBankAccountTest {

        @Test
        @DisplayName("Успешное изменение даты комиссии")
        void changeRepaymentDate_returnsChangeRepaymentDateResponseDto_whenSuccess() {
            ChangeRepaymentDateRequestDto changeDTO =
                    TestUtil.buildRepaymentDateRequest(OffsetDateTime.now().plusWeeks(1));
            OffsetDateTime date = changeDTO.getCommissionRepaymentDate();

            when(bankAccountRepository.existsById(any(UUID.class))).thenReturn(true);
            when(bankAccountRepository.changeRepaymentDateById(
                    any(OffsetDateTime.class),
                    any(UUID.class))).thenReturn(1);

            ChangeRepaymentDateResponseDto dto =
                    bankAccountService.changeRepaymentDate(changeDTO);

            verify(bankAccountRepository, times(1)).changeRepaymentDateById(changeDTO.getCommissionRepaymentDate(),
                                                                            changeDTO.getCurrAccId());
            assertEquals(TestUtil.createChangeRepaymentDateResponseDto(date), dto);
        }

        @Test
        @DisplayName("Попытка изменить данные у несуществующего счета")
        void changeRepaymentDate_shouldThrowEntityNotFoundException_whenAccountDoesNotExist() {
            ChangeRepaymentDateRequestDto requestDto = TestUtil.buildRepaymentDateRequest(
                    OffsetDateTime.now().plusWeeks(1));

            when(bankAccountRepository.existsById(any(UUID.class))).thenReturn(false);

            assertThrows(EntityNotFoundException.class, () ->
                    bankAccountService.changeRepaymentDate(requestDto));

            verify(bankAccountRepository, never()).save(any());

        }

        @Test
        @DisplayName("Попытка изменить дату комиссии на прошедшую")
        void changeRepaymentDate_shouldThrowIllegalArgumentException_whenDateIsInPast() {
            ChangeRepaymentDateRequestDto requestDto =
                    TestUtil.buildRepaymentDateRequest(OffsetDateTime.now().minusDays(1));

            assertThrows(IllegalArgumentException.class, () ->
                    bankAccountService.changeRepaymentDate(requestDto));

            verify(bankAccountRepository, never()).changeRepaymentDateById(any(), any());
        }

        @Test
        @DisplayName("Попытка изменить дату комиссии на слишком далёкую")
        void changeRepaymentDate_shouldThrowIllegalArgumentException_whenDateIsTooFarInFuture() {
            ChangeRepaymentDateRequestDto requestDto =
                    TestUtil.buildRepaymentDateRequest(OffsetDateTime.now().plusMonths(2));

            assertThrows(IllegalArgumentException.class, () ->
                    bankAccountService.changeRepaymentDate(requestDto));

            verify(bankAccountRepository, never()).changeRepaymentDateById(any(), any());
        }

        @Test
        @DisplayName("Попытка изменить дату комиссии: null во входных параметрах")
        void changeRepaymentDate_shouldThrowIllegalArgumentException_whenDateIsNull() {
            assertThrows(IllegalArgumentException.class, () ->
                    bankAccountService.changeRepaymentDate(null));

            ChangeRepaymentDateRequestDto requestDto =
                    TestUtil.buildRepaymentDateRequest(OffsetDateTime.now().plusMonths(2));
            assertThrows(IllegalArgumentException.class, () ->
                    bankAccountService.changeRepaymentDate(requestDto));

            requestDto.setCurrAccId(UUID.randomUUID());
            requestDto.setCommissionRepaymentDate(null);
            assertThrows(IllegalArgumentException.class, () ->
                    bankAccountService.changeRepaymentDate(requestDto));
        }

    }

    @Nested
    @DisplayName("Тесты по решению начальника о закрытии счета")
    class ApproveOrRejectAccountClosingTest {

        private static final String ACCOUNT_NUMBER = "40702810684556899955";
        ApproveOrRejectAccountClosingRequest approveOrRejectAccountClosingRequest =
                new ApproveOrRejectAccountClosingRequest("40702810684556899955");

        @Test
        @DisplayName("Успешное подтверждение закрытия счёта: счёт переходит в статус CLOSED и устанавливается дата закрытия")
        void approveOrRejectAccountClosing_approve_shouldCloseAccount() {
            BankAccount bankAccount = new BankAccount();
            bankAccount.setAccountNumber(ACCOUNT_NUMBER);
            bankAccount.setStatus(Status.UNDER_REVIEW);
            bankAccount.setCloseDate(null);
            bankAccount.setClosureReason(new ClosureReason(1, "Ustal", "I hochet spatb"));

            when(bankAccountRepository.findBankAccountByAccountNumber(ACCOUNT_NUMBER))
                    .thenReturn(Optional.of(bankAccount));
            when(bankAccountRepository.save(any(BankAccount.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0)); // возвращаем сохранённый объект

            ApproveOrRejectAccountClosingDto result = bankAccountService.approveOrRejectAccountClosing(
                    ApproveOrRejectClosing.APPROVE, approveOrRejectAccountClosingRequest
            );

            assertThat(result).isNotNull();
            assertThat(result.getAccountNumber()).isEqualTo(ACCOUNT_NUMBER);
            assertThat(result.getStatus()).isEqualTo(ApproveOrRejectAccountClosingDto.StatusEnum.CLOSED);
            assertThat(result.getCloseDate()).isNotNull();
            assertThat(result.getMessage()).contains("Счет успешно закрыт");
            assertThat(bankAccount.getStatus()).isEqualTo(Status.CLOSED);
            assertThat(bankAccount.getCloseDate()).isNotNull();
            assertThat(bankAccount.getClosureReason()).isNotNull();

            verify(bankAccountRepository, times(1)).save(bankAccount);
        }

        @Test
        @DisplayName("Успешный отказ в закрытии счёта: счёт возвращается в статус ACTIVE")
        void approveOrRejectAccountClosing_reject_shouldActivateAccount() {
            // Given
            BankAccount bankAccount = new BankAccount();
            bankAccount.setAccountNumber(ACCOUNT_NUMBER);
            bankAccount.setStatus(Status.UNDER_REVIEW);
            bankAccount.setCloseDate(null);
            bankAccount.setClosureReason(new ClosureReason(1, "Ustal", "I hochet spatb"));

            when(bankAccountRepository.findBankAccountByAccountNumber(ACCOUNT_NUMBER))
                    .thenReturn(Optional.of(bankAccount));
            when(bankAccountRepository.save(any(BankAccount.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            ApproveOrRejectAccountClosingDto result = bankAccountService.approveOrRejectAccountClosing(
                    ApproveOrRejectClosing.REJECT, approveOrRejectAccountClosingRequest
            );

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(ApproveOrRejectAccountClosingDto.StatusEnum.ACTIVE);
            assertThat(result.getCloseDate()).isNotNull();
            assertThat(bankAccount.getStatus()).isEqualTo(Status.ACTIVE);
            assertThat(bankAccount.getClosureReason()).isNull();

            verify(bankAccountRepository, times(1)).save(bankAccount);
        }

        @Test
        @DisplayName("Ошибка при отсутствии счёта: выбрасывается EntityNotFoundException")
        void approveOrRejectAccountClosing_accountNotFound_shouldThrowEntityNotFoundException() {

            when(bankAccountRepository.findBankAccountByAccountNumber(ACCOUNT_NUMBER))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> bankAccountService.approveOrRejectAccountClosing(
                    ApproveOrRejectClosing.APPROVE, approveOrRejectAccountClosingRequest))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("Счет клиента не найден");

            verify(bankAccountRepository, never()).save(any());
        }

        @Test
        @DisplayName(
                "Ошибка при попытке согласования счёта, не находящегося в статусе UNDER_REVIEW: выбрасывается " +
                        "AccountNotAwaitingConfirmation")
        void approveOrRejectAccountClosing_accountNotAwaitingConfirmation_shouldThrowAccountNotAwaitingConfirmation() {

            BankAccount bankAccount = new BankAccount();
            bankAccount.setAccountNumber(ACCOUNT_NUMBER);
            bankAccount.setStatus(Status.ACTIVE);

            when(bankAccountRepository.findBankAccountByAccountNumber(ACCOUNT_NUMBER))
                    .thenReturn(Optional.of(bankAccount));

            assertThatThrownBy(() -> bankAccountService.approveOrRejectAccountClosing(
                    ApproveOrRejectClosing.APPROVE, approveOrRejectAccountClosingRequest))
                    .isInstanceOf(AccountNotAwaitingConfirmation.class)
                    .hasMessage("Account status is not UNDER_REVIEW");

            verify(bankAccountRepository, never()).save(any());
        }

        @Test
        @DisplayName("Попытка согласования счета - null на входе")
        void approveOrRejectAccountClosing_null_shouldThrowIllegalArgumentException() {
            ApproveOrRejectAccountClosingRequest emptyDto = new ApproveOrRejectAccountClosingRequest(null);
            ApproveOrRejectAccountClosingRequest dto = new ApproveOrRejectAccountClosingRequest("12345678901234567890");
            assertThrows(IllegalArgumentException.class, () -> bankAccountService.approveOrRejectAccountClosing(null, dto));
            assertThrows(IllegalArgumentException.class,
                         () -> bankAccountService.approveOrRejectAccountClosing(ApproveOrRejectClosing.APPROVE, null));
            assertThrows(IllegalArgumentException.class,
                         () -> bankAccountService.approveOrRejectAccountClosing(ApproveOrRejectClosing.APPROVE, emptyDto));
        }

    }

//    @Nested
//    @DisplayName("Тесты  метода отправки сообщения в Kafka о смене статуса аккаунта")
//    class SendStatusChangedMessage{
//
//        BankAccount bankAccount = TestUtil.createbankAccount();
//        Map<String, String> body = Map.of(
//                "currAccId", bankAccount.getCurrAccId().toString(),
//                "accountNumber", bankAccount.getAccountNumber(),
//                "status", bankAccount.getStatus().toString(),
//                "openDate", offsetDateTimeToString(bankAccount.getOpenDate()),
//                "typeAccount", bankAccount.getTypeAccount().toString()
//        );
//
//        @Test
//        @DisplayName("Успешное срабатывание метода")
//        void sendStatusChangedMessage_success(){
//            doReturn(Optional.of(bankAccount))
//                    .when(bankAccountRepository)
//                    .findById(bankAccount.getCurrAccId());
//            doReturn(body).when(kafkaMessageMapper).getBodyFrom(bankAccount);
//
//            bankAccountService.sendStatusChangedMessage(bankAccount.getCurrAccId());
//
//            verify(kafkaSenderServiceOutbox, times(1))
//                    .sendStatusChangedMessage(bankAccount, body);
//        }
//
//        @Test
//        @DisplayName("Аккаунт по указанному айди не найден")
//        void sendStatusChanged_accountNotFound_shouldThrowEntityNotFoundException(){
//            doReturn(Optional.empty())
//                    .when(bankAccountRepository)
//                    .findById(bankAccount.getCurrAccId());
//
//            assertThrows(EntityNotFoundException.class, () ->
//                    bankAccountService.sendStatusChangedMessage(bankAccount.getCurrAccId()));
//        }
//
//        @Test
//        @DisplayName("Null во входных параметрах")
//        void sendStatusChangedMessage_null_shouldThrowIllegalArgumentException(){
//            assertThrows(IllegalArgumentException.class, () -> bankAccountService.sendStatusChangedMessage(null));
//        }
//    }

    @Nested
    @DisplayName("Тесты по назначению нового счета основным EP 9.4")
    class SetMainCurrentAccountTest {

        private BankAccount bankAccount;
        private UUID clientId;
        private UUID accountId;
        private MainAccountAssignmentRequestDto mainAccountRequestDto;
        private MainAccountAssignmentResponseDto mainAccountResponseDto;

        @BeforeEach
        void setup() {
            bankAccount = TestUtil.createbankAccount();
            ClientAccount clientAccount = TestUtil.createClientAccount();
            accountId = bankAccount.getCurrAccId();
            clientId = clientAccount.getClientId();
            bankAccount.setClientAccount(clientAccount);
            bankAccount.setMainAccount(false);
            bankAccount.setStatus(Status.ACTIVE);
            mainAccountRequestDto = new MainAccountAssignmentRequestDto();
            mainAccountResponseDto = new MainAccountAssignmentResponseDto();
            mainAccountRequestDto.setAccountId(accountId);
            mainAccountRequestDto.setMainAccount(false);
        }

        @Test
        @DisplayName("Успешное назначение нового счета основным")
        void setMainStatusCurrentAccount_returnsResponseEntityOk_whenSuccess() {
            when(bankAccountRepository.findById(accountId))
                    .thenReturn(Optional.of(bankAccount));
            when(clientAccountRepository.findById(clientId))
                    .thenReturn(Optional.of(bankAccount.getClientAccount()));
            when(messageUtils.getMessage("success.account.main.assigned"))
                    .thenReturn("Новый счет успешно назначен основным");

            mainAccountResponseDto = bankAccountService.setMainStatusCurrentAccount(clientId, mainAccountRequestDto);

            assertNotNull(mainAccountResponseDto);
            assertEquals("Новый счет успешно назначен основным", mainAccountResponseDto.getMessage());
            assertTrue(mainAccountResponseDto.getMainAccount());

            verify(bankAccountRepository).setAsMainAccount(accountId, clientId);
        }

        @Test
        @DisplayName("Попытка назначения несуществующего счета основным")
        void setMainStatusCurrentAccount_throwsException_whenAccountNotFound() {
            when(bankAccountRepository.findById(accountId))
                    .thenReturn(Optional.empty());
            when(messageUtils.getMessage("error.account.not.found.by.id", accountId))
                    .thenReturn("Счет не найден");

            assertThrows(NotFoundException.class, () ->
                    bankAccountService.setMainStatusCurrentAccount(clientId, mainAccountRequestDto));

            verify(bankAccountRepository).findById(accountId);
            verify(bankAccountRepository, never()).setAsMainAccount(any(), any());
        }

        @Test
        @DisplayName("Попытка назначения неактивного счета основным")
        void setMainStatusCurrentAccount_throwsException_whenAccountNotActive() {
            bankAccount.setStatus(Status.BLOCKED);
            when(bankAccountRepository.findById(accountId))
                    .thenReturn(Optional.of(bankAccount));
            when(clientAccountRepository.findById(clientId))
                    .thenReturn(Optional.of(bankAccount.getClientAccount()));
            when(messageUtils.getMessage("error.account.status.invalid"))
                    .thenReturn("Недопустимый статус счета");

            assertThrows(BankAccountStatusException.class, () ->
                    bankAccountService.setMainStatusCurrentAccount(clientId, mainAccountRequestDto));

            verify(bankAccountRepository).findById(accountId);
            verify(bankAccountRepository, never()).setAsMainAccount(any(), any());
        }

        @Test
        @DisplayName("Попытка назначения счета основным для несуществующего клиента")
        void setMainStatusCurrentAccount_throwsException_whenAccountBelongsToAnotherClient() {
            when(bankAccountRepository.findById(accountId))
                    .thenReturn(Optional.of(bankAccount));
            when(clientAccountRepository.findById(clientId))
                    .thenReturn(Optional.empty());
            when(messageUtils.getMessage("error.client.not.found.by.id", clientId))
                    .thenReturn("Клиент не найден");

            assertThrows(InvalidReferenceException.class, () ->
                    bankAccountService.setMainStatusCurrentAccount(clientId, mainAccountRequestDto));

            verify(bankAccountRepository).findById(accountId);
            verify(clientAccountRepository).findById(clientId);
            verify(bankAccountRepository, never()).setAsMainAccount(any(), any());
        }
    }

    @Nested
    @DisplayName("Тесты по получению списка активных счетов клиента EP 9.4.2 ")
    class GetActiveAccountsTest {

        @Test
        @DisplayName("Успешное получение списка активных счетов клиента c hasActiveAccounts = true")
        void getActiveAccounts_ClientAccountResponseDtoWithHasActiveAccountsTrue_whenSuccess() {
            UUID clientId = UUID.randomUUID();
            ClientAccount clientAccount = TestUtil.createClientAccount();
            when(clientAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(clientAccount));
            when(bankAccountRepository.findActiveClientAccountInfoByClientId(any(UUID.class)))
                    .thenReturn(List.of(mock(ActiveClientAccountInfoProjection.class)));
            when(clientAccountMapper.toActiveClientAccountInfo(any(ActiveClientAccountInfoProjection.class)))
                    .thenReturn(mock(ClientAccountInfo.class));
            ClientAccountResponseDto result = bankAccountService.getActiveAccounts(clientId, "ACTIVE");

            verify(clientAccountRepository, times(1)).findById(any(UUID.class));
            verify(bankAccountRepository, times(1)).findActiveClientAccountInfoByClientId(any(UUID.class));
            verify(clientAccountMapper, times(1)).toActiveClientAccountInfo(any(ActiveClientAccountInfoProjection.class));
            assertNotNull(result);
            assertEquals(clientId, result.getClientId());
            assertEquals(true, result.getHasActiveAccounts());
            assertNotNull(result.getAccounts());
            assertEquals(1, result.getAccounts().size());
        }

        @Test
        @DisplayName("Успешное получение списка активных счетов клиента c hasActiveAccounts = false")
        void getActiveAccounts_ClientAccountResponseDtoWithHasActiveAccountsFalse_whenSuccess() {
            UUID clientId = UUID.randomUUID();
            ClientAccount clientAccount = TestUtil.createClientAccount();
            when(clientAccountRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(clientAccount));
            when(bankAccountRepository.findActiveClientAccountInfoByClientId(any(UUID.class)))
                    .thenReturn(Collections.emptyList());
            ClientAccountResponseDto result = bankAccountService.getActiveAccounts(clientId, "ACTIVE");

            verify(clientAccountRepository, times(1)).findById(any(UUID.class));
            verify(bankAccountRepository, times(1)).findActiveClientAccountInfoByClientId(any(UUID.class));
            verify(clientAccountMapper, never()).toActiveClientAccountInfo(any(ActiveClientAccountInfoProjection.class));
            assertNotNull(result);
            assertEquals(clientId, result.getClientId());
            assertEquals(false, result.getHasActiveAccounts());
            assertNotNull(result.getAccounts());
            assertEquals(0, result.getAccounts().size());
        }

        @Test
        @DisplayName("Получение InvalidReferenceException при несуществующем входном clientId")
        void createBankAccount_throwsInvalidReferenceException_whenCodeCurrencyIsInvalid() {
            assertThrows(NotFoundException.class,
                         () -> bankAccountService.getActiveAccounts(UUID.randomUUID(), "ACTIVE"));

            verify(clientAccountRepository, times(1)).findById(any());
        }
    }

}