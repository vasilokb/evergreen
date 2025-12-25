package aston.lab.orchestratorserver.service.processing;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.orchestratorserver.data.dto.LimitDataDto;
import aston.lab.orchestratorserver.data.dto.LoanRequestDataDto;
import aston.lab.orchestratorserver.data.dto.LoanRequestIdsDto;
import aston.lab.orchestratorserver.dto.CreateDealDocumentsDto;
import aston.lab.orchestratorserver.dto.CreateDealDocumentsRequestDto;
import aston.lab.orchestratorserver.dto.CurrentAccountInfoResponseDto;
import aston.lab.orchestratorserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.orchestratorserver.dto.LoanDealInfoResponseDto;
import aston.lab.orchestratorserver.dto.SubRequestAutofillDto;
import aston.lab.orchestratorserver.dto.SubRequestInfoResponseDto;
import aston.lab.orchestratorserver.exception.DataNotFoundException;
import aston.lab.orchestratorserver.integration.currentaccount.feign.CurrentAccountFeignClient;
import aston.lab.orchestratorserver.integration.limit.feign.LimitFeignClient;
import aston.lab.orchestratorserver.integration.loandeal.feign.LoanDealFeignClient;
import aston.lab.orchestratorserver.integration.loanrequest.feign.LoanRequestFeignClient;
import aston.lab.orchestratorserver.service.impl.ProcessingServiceImpl;
import feign.FeignException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ProcessingServiceImplTest {

    @InjectMocks
    private ProcessingServiceImpl processingService;

    @Mock
    private LoanRequestFeignClient loanRequestFeignClient;

    @Mock
    private LimitFeignClient limitFeignClient;

    @Mock
    private CurrentAccountFeignClient currentAccountFeignClient;

    @Mock
    LoanDealFeignClient loanDealFeignClient;

    private static final UUID REQUEST_ID = UUID.randomUUID();
    private static final UUID DEAL_ID = UUID.randomUUID();
    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();

    @Nested
    @DisplayName("Получение данных для создания дочерней заявки")
    class GetAutofillSubRequest {

        private final String requestId = "9742ca91-590d-4e92-8a9e-5ff523102ed9";
        private final UUID uuid = UUID.fromString(requestId);

        @Test
        @DisplayName("Успешное получение данных для создания дочерней заявки")
        void getAutofillData_whenDataExists() {
            LoanRequestDataDto loanRequestData = LoanRequestDataDto.builder()
                    .nameClient("Test Client")
                    .innClient("1234567890")
                    .ogrnClient("0987654321")
                    .formOwnership("OOO")
                    .okvedClient("62.01")
                    .build();

            LimitDataDto limitData = LimitDataDto.builder()
                    .approvedAmount(new BigDecimal("1000000.00"))
                    .remainingAmount(new BigDecimal("500000.00"))
                    .approvedRate(new BigDecimal("5.50"))
                    .build();

            when(loanRequestFeignClient.getLoanRequestData(uuid))
                    .thenReturn(Optional.of(loanRequestData));
            when(limitFeignClient.getLimitData(any(LoanRequestIdsDto.class)))
                    .thenReturn(Collections.singletonList(limitData));
            SubRequestAutofillDto expected = SubRequestAutofillDto.builder()
                    .nameClient("Test Client")
                    .innClient("1234567890")
                    .ogrnClient("0987654321")
                    .formOwnership("OOO")
                    .okvedClient("62.01")
                    .approvedAmount(new BigDecimal("1000000.00"))
                    .remainingAmount(new BigDecimal("500000.00"))
                    .approvedRate(new BigDecimal("5.50"))
                    .build();

            SubRequestAutofillDto result = processingService.getAutofillData(requestId);

            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Заявка на кредит не найдена")
        void getAutofillData_whenLoanRequestNotFound() {
            when(loanRequestFeignClient.getLoanRequestData(uuid)).thenReturn(Optional.empty());

            assertThrows(
                    DataNotFoundException.class,
                    () -> processingService.getAutofillData(requestId));
        }

        @Test
        @DisplayName("Id Заявки неправильного формата")
        void getAutofillData_whenInvalidUuid() {
            assertThrows(
                    IllegalArgumentException.class, () -> processingService.getAutofillData("123"));
        }

        @Test
        @DisplayName("Лимит заявки не найден")
        void getAutofillData_whenLimitDataNotFound() {
            LoanRequestDataDto loanRequestData = LoanRequestDataDto.builder().build();

            when(loanRequestFeignClient.getLoanRequestData(uuid))
                    .thenReturn(Optional.of(loanRequestData));
            when(limitFeignClient.getLimitData(any(LoanRequestIdsDto.class)))
                    .thenReturn(Collections.emptyList());

            assertThrows(
                    DataNotFoundException.class,
                    () -> processingService.getAutofillData(requestId));
        }
    }

    @Nested
    @DisplayName("Тесты формирования и просмотра документов о сделке")
    class CreateDealDocumentsTest {

        private final CreateDealDocumentsRequestDto createDealDocumentsRequestDto =
                new CreateDealDocumentsRequestDto();

        private final List<String> documentTemplates = List.of(
                "Банк EVERGREEN, именуемый в дальнейшем «Банк»...",
                "Содержимое вторго шаблона...",
                "Содержимое третьего шаблона...");

        LoanDealInfoResponseDto loanDealInfoResponseDto = LoanDealInfoResponseDto.builder()
                .content(documentTemplates)
                .createDate(OffsetDateTime.now())
                .creditNumber("EVG-0101-0001-001")
                .termTranche(12)
                .limitId(UUID.randomUUID())
                .curAccountId(UUID.randomUUID())
                .managerId(UUID.randomUUID())
                .subRequestId("1110000010003")
                .curAccId("40702810700035964668")
                .build();

        @BeforeEach
        void setUp() {
            createDealDocumentsRequestDto.setDealId(DEAL_ID);
        }

        @Test
        @DisplayName("Успешное создание документов сделки")
        void shouldCreateDealDocumentsSuccessfully() {
            CurrentAccountInfoResponseDto currentAccountResponse =
                    new CurrentAccountInfoResponseDto();
            currentAccountResponse.setClientId(CLIENT_ID);
            currentAccountResponse.setBic("044525225");
            currentAccountResponse.setSwiftCode("EVGRRUMS");

            LimitSpecificInfoResponseDto limitResponse = new LimitSpecificInfoResponseDto();
            limitResponse.setLoanRequestId(LOAN_REQUEST_ID);
            limitResponse.setApprovedAmount(10000000.00);
            limitResponse.setApprovedTermMonths(12);
            limitResponse.setApprovedRate(13.00);

            SubRequestInfoResponseDto subRequestInfoResponseDto =
                    SubRequestInfoResponseDto.builder()
                            .takenAmount(BigDecimal.valueOf(10000000.00))
                            .description("Пополнение оборотных средств")
                            .build();

            when(loanDealFeignClient.getLoanDealInfo(any(UUID.class)))
                    .thenReturn(loanDealInfoResponseDto);
            when(currentAccountFeignClient.getCurrentAccountInfo(eq(REQUEST_ID), any(UUID.class)))
                    .thenReturn(currentAccountResponse);
            when(limitFeignClient.getLimitDocumentInfo(any(UUID.class), eq(REQUEST_ID)))
                    .thenReturn(limitResponse);
            when(loanRequestFeignClient.getSubRequestInfo(
                            loanDealInfoResponseDto.getSubRequestId()))
                    .thenReturn(subRequestInfoResponseDto);

            CreateDealDocumentsDto result = processingService.createDealDocuments(
                    REQUEST_ID, createDealDocumentsRequestDto);

            CreateDealDocumentsDto expected = CreateDealDocumentsDto.builder()
                    .content(loanDealInfoResponseDto.getContent())
                    .createDate(loanDealInfoResponseDto.getCreateDate())
                    .creditNumber(loanDealInfoResponseDto.getCreditNumber())
                    .termTranche(loanDealInfoResponseDto.getTermTranche())
                    .curAccId(loanDealInfoResponseDto.getCurAccId())
                    .clientId(currentAccountResponse.getClientId())
                    .bic(currentAccountResponse.getBic())
                    .swiftCode(currentAccountResponse.getSwiftCode())
                    .loanRequestId(limitResponse.getLoanRequestId())
                    .approvedAmount(limitResponse.getApprovedAmount())
                    .approvedTermMonths(limitResponse.getApprovedTermMonths())
                    .approvedRate(limitResponse.getApprovedRate())
                    .takenAmount(subRequestInfoResponseDto.getTakenAmount())
                    .description(subRequestInfoResponseDto.getDescription())
                    .build();

            assertThat(result).isNotNull().usingRecursiveComparison().isEqualTo(expected);

            verify(loanDealFeignClient).getLoanDealInfo(any(UUID.class));
            verify(currentAccountFeignClient)
                    .getCurrentAccountInfo(eq(REQUEST_ID), any(UUID.class));
            verify(limitFeignClient).getLimitDocumentInfo(any(UUID.class), eq(REQUEST_ID));
            verify(loanRequestFeignClient)
                    .getSubRequestInfo(loanDealInfoResponseDto.getSubRequestId());
        }

        @Test
        @DisplayName("Ошибка от LoanDeal")
        void shouldThrowException_whenLoanDealServiceFails() {
            when(loanDealFeignClient.getLoanDealInfo(any(UUID.class)))
                    .thenThrow(FeignException.NotFound.class);

            assertThatThrownBy(() -> processingService.createDealDocuments(
                            REQUEST_ID, createDealDocumentsRequestDto))
                    .isInstanceOf(FeignException.NotFound.class);
        }

        @Test
        @DisplayName("Ошибка от CurrentAccount")
        void shouldThrowException_whenCurrentAccountServiceFails() {
            when(loanDealFeignClient.getLoanDealInfo(any(UUID.class)))
                    .thenReturn(loanDealInfoResponseDto);
            when(currentAccountFeignClient.getCurrentAccountInfo(any(UUID.class), any(UUID.class)))
                    .thenThrow(FeignException.NotFound.class);

            assertThatThrownBy(() -> processingService.createDealDocuments(
                            REQUEST_ID, createDealDocumentsRequestDto))
                    .isInstanceOf(FeignException.NotFound.class);
        }

        @Test
        @DisplayName("Ошибка от Limit")
        void shouldThrowException_whenLimitServiceFails() {
            when(loanDealFeignClient.getLoanDealInfo(any(UUID.class)))
                    .thenReturn(loanDealInfoResponseDto);
            when(limitFeignClient.getLimitDocumentInfo(any(UUID.class), any(UUID.class)))
                    .thenThrow(FeignException.NotFound.class);

            assertThatThrownBy(() -> processingService.createDealDocuments(
                            REQUEST_ID, createDealDocumentsRequestDto))
                    .isInstanceOf(FeignException.NotFound.class);
        }

        @Test
        @DisplayName("Ошибка от LoanRequest")
        void shouldThrowException_whenLoanRequestServiceFails() {
            String subRequestId = "1110000010003";

            when(loanDealFeignClient.getLoanDealInfo(any(UUID.class)))
                    .thenReturn(loanDealInfoResponseDto);
            when(loanRequestFeignClient.getSubRequestInfo(subRequestId))
                    .thenThrow(FeignException.NotFound.class);

            assertThatThrownBy(() -> processingService.createDealDocuments(
                            REQUEST_ID, createDealDocumentsRequestDto))
                    .isInstanceOf(FeignException.NotFound.class);
        }

        @Test
        @DisplayName("Ошибка при null dealId")
        void shouldThrowException_whenDealIdIsNull() {
            createDealDocumentsRequestDto.setDealId(null);
            assertThatThrownBy(() -> processingService.createDealDocuments(
                            REQUEST_ID, createDealDocumentsRequestDto))
                    .isInstanceOf(NullPointerException.class);
        }
    }
}
