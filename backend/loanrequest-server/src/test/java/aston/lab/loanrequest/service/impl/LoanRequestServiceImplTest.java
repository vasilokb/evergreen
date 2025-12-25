package aston.lab.loanrequest.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import aston.lab.loanrequest.data.constant.FormOwnership;
import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.model.SubRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import aston.lab.loanrequest.dto.ChangeLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.ClientResponseDto;
import aston.lab.loanrequest.dto.EditRequestDto;
import aston.lab.loanrequest.dto.EditResponseDto;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.LoanRequestInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto;
import aston.lab.loanrequest.dto.LoanRequestMessageInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewRequestDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.dto.SubRequestIdDto;
import aston.lab.loanrequest.dto.SubRequestItemResponseDto;
import aston.lab.loanrequest.dto.SubRequestsResponseDto;
import aston.lab.loanrequest.dto.UpdateLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.UpdateStatusesRequestDto;
import aston.lab.loanrequest.dto.UpdatedLoanRequestResponseDto;
import aston.lab.loanrequest.exception.LoanRequestStatusChangeException;
import aston.lab.loanrequest.exception.RequestNotFoundException;
import aston.lab.loanrequest.integration.client.dto.response.ClientFindByIdDto;
import aston.lab.loanrequest.integration.limit.dto.request.LimitRequestLoanRequestIds;
import aston.lab.loanrequest.integration.limit.dto.response.LimitFilteredResponseDto;
import aston.lab.loanrequest.integration.limit.service.impl.LimitServiceImpl;
import aston.lab.loanrequest.integration.orchestrator.service.OrchestratorService;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import aston.lab.loanrequest.service.mapper.ClientInfoDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestDtoMapperImpl;
import aston.lab.loanrequest.service.mapper.LoanRequestInfoDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestInfoDtoMapperImpl;
import aston.lab.loanrequest.service.mapper.LoanRequestLimitResponseDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestMessageInfoDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestToClientDtoMapper;
import aston.lab.loanrequest.service.mapper.SubRequestDtoMapper;
import aston.lab.loanrequest.service.mapper.UpdatedDataDtoMapper;
import jakarta.persistence.QueryTimeoutException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.Assert;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

@ExtendWith(MockitoExtension.class)
class LoanRequestServiceImplTest {

    @Spy
    private final LoanRequestInfoDtoMapper loanRequestInfoDtoMapper =
            new LoanRequestInfoDtoMapperImpl();

    @Spy
    private LoanRequestLimitResponseDtoMapper loanRequestLimitResponseDTOMapper;

    @Spy
    private UpdatedDataDtoMapper updatedDataDtoMapper;

    @Mock
    private LoanRequestRepository loanRequestRepository;

    @Mock
    private LimitServiceImpl limitService;

    @Mock
    private LoanRequestDtoMapperImpl loanRequestDtoMapper;

    @Mock
    private ClientInfoDtoMapper clientInfoDtoMapper;

    @Mock
    private LoanRequestToClientDtoMapper loanRequestToClientDtoMapper;

    @Mock
    private LoanRequestMessageInfoDtoMapper loanRequestMessageInfoDtoMapper;

    @Mock
    private OrchestratorService orchestratorService;

    @Mock
    private SubRequestRepository subRequestRepository;

    @Mock
    private SubRequestDtoMapper subRequestDtoMapper;

    @InjectMocks
    private LoanRequestServiceImpl loanRequestService;

    private final UUID clientId = UUID.randomUUID();

    private static final UUID REQUEST_ID = UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");

    private static final UUID CLIENT_ID = UUID.randomUUID();

    private static final LoanRequest LOAN_REQUEST = LoanRequest.builder()
            .requestId(REQUEST_ID)
            .mainRequestId(111000001000L)
            .createDate(OffsetDateTime.now())
            .amount(BigDecimal.valueOf(5000000))
            .termMonths((short) 24)
            .purpose(Purpose.fromValue("Пополнение оборотных средств"))
            .closeDate(OffsetDateTime.now().plusMonths(24))
            .status(Status.APPROVED)
            .pledge("поручительство учредителей с общей долей 100% УК")
            .comment("готовность предоставления залогового обеспечения")
            .clientId(UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d3"))
            .nameClient("ООО 'ИТехнологии'")
            .formOwnership(FormOwnership.OOO)
            .innClient("1234567890")
            .ogrnClient("1234567890123")
            .okvedClient("62.01")
            .managerId(UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d9"))
            .build();

    private static final LoanRequestDto LOAN_REQUEST_DTO = LoanRequestDto.builder()
            .clientId(REQUEST_ID)
            .nameClient("ООО 'ИТехнологии'")
            .formOwnership("Общество с ограниченной ответственностью")
            .innClient("1234567890")
            .ogrnClient("1234567890123")
            .okvedClient("62.01")
            .termMonths(24)
            .amount(5000000)
            .purpose("Пополнение оборотных средств")
            .pledge("поручительство учредителей с общей долей 100% УК")
            .managerId(UUID.randomUUID())
            .build();

    private static final LoanRequestInfoResponseDto LOAN_REQUEST_INFO_RESPONSE_DTO =
            LoanRequestInfoResponseDto.builder()
                    .requestId(REQUEST_ID)
                    .amount(BigDecimal.valueOf(5000000))
                    .termMonths(24)
                    .purpose("Пополнение оборотных средств")
                    .pledge("поручительство учредителей с общей долей 100% УК")
                    .comment("готовность предоставления залогового обеспечения")
                    .nameClient("ООО 'ИТехнологии'")
                    .formOwnership(FormOwnership.OOO.getName())
                    .innClient("1234567890")
                    .ogrnClient("1234567890123")
                    .okvedClient("62.01")
                    .build();

    private static final LimitFilteredResponseDto LIMIT_FILTERED_REQUEST_DTO =
            LimitFilteredResponseDto.builder()
                    .loanRequestId(UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1"))
                    .approvedAmount(BigDecimal.valueOf(10_000_000))
                    .approvedTermMonths(12)
                    .build();

    private static final LoanRequestLimitResponseDto LOAN_REQUEST_LIMIT_RESPONSE_DTO =
            LoanRequestLimitResponseDto.builder()
                    .loanRequestId(REQUEST_ID)
                    .mainRequestId(111000001000L)
                    .nameClient("ООО 'ИТехнологии'")
                    .innClient("1234567890")
                    .amount(BigDecimal.valueOf(5000000))
                    .termMonths(24)
                    .purpose("Пополнение оборотных средств")
                    .createDate(LOAN_REQUEST.getCreateDate())
                    .closeDate(LOAN_REQUEST.getCreateDate())
                    .status(LoanRequestLimitResponseDto.StatusEnum.APPROVED)
                    .approvedAmount(BigDecimal.valueOf(10_000_000))
                    .approvedTermMonths(32)
                    .build();

    private static final LoanRequestUnderReviewRequestDto ON_REVIEW_REQUEST_DTO =
            LoanRequestUnderReviewRequestDto.builder()
                    .status(Status.UNDER_REVIEW.name())
                    .build();

    private static final LoanRequestUnderReviewResponseDto ON_REVIEW_RESPONSE_DTO =
            LoanRequestUnderReviewResponseDto.builder()
                    .requestId(REQUEST_ID)
                    .status(Status.UNDER_REVIEW.name())
                    .build();

    private static final ChangeLoanRequestStatusRequestDto CHANGE_STATUS_REQUEST_DTO =
            ChangeLoanRequestStatusRequestDto.builder()
                    .requestId(REQUEST_ID)
                    .status(Status.REJECTED_BY_BANK_INITIATIVE.name())
                    .build();

    private static final MessageResponseDto RESPONSE_DTO =
            new MessageResponseDto("Статус заявки успешно изменен");

    private static final UpdateLoanRequestStatusRequestDto
            UPDATE_LOAN_REQUEST_STATUS_BY_ORCHESTRATOR = UpdateLoanRequestStatusRequestDto.builder()
                    .loanRequestId(REQUEST_ID)
                    .decisionStatus(
                            UpdateLoanRequestStatusRequestDto.DecisionStatusEnum
                                    .REJECTED_BY_BANK_INITIATIVE)
                    .build();

    @AfterEach
    void tearDown() {
        verifyNoMoreInteractions(loanRequestRepository);
    }

    @Nested
    @DisplayName("Интеграционные тесты для метода getLoanRequestInfoById")
    class GetLoanRequestInfoById extends AbstractIntegrationTest {

        @Autowired
        private LoanRequestRepository loanRequestRepository;

        @Autowired
        private LoanRequestServiceImpl loanRequestService;

        @Test
        @DisplayName("Успешное получение информации о заявке на кредит по ID")
        void getLoanRequestInfoById_ShouldReturnLoanRequestInfoResponseDto_WhenRequestIsValid() {

            loanRequestRepository.save(LOAN_REQUEST);

            LoanRequestInfoResponseDto result =
                    loanRequestService.getLoanRequestInfoById(REQUEST_ID);

            assertNotNull(result, "Результат не должен быть null");
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getRequestId(), result.getRequestId());
            assertEquals(
                    LOAN_REQUEST_INFO_RESPONSE_DTO.getAmount().stripTrailingZeros(),
                    result.getAmount().stripTrailingZeros());
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getTermMonths(), result.getTermMonths());
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getPurpose(), result.getPurpose());
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getPledge(), result.getPledge());
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getComment(), result.getComment());
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getNameClient(), result.getNameClient());
            assertEquals(
                    LOAN_REQUEST_INFO_RESPONSE_DTO.getFormOwnership(), result.getFormOwnership());
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getInnClient(), result.getInnClient());
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getOgrnClient(), result.getOgrnClient());
            assertEquals(LOAN_REQUEST_INFO_RESPONSE_DTO.getOkvedClient(), result.getOkvedClient());
        }

        @Test
        @DisplayName("Исключение NoSuchElementException, если заявка не найдена в репозитории")
        void getLoanRequestInfoById_ShouldThrowNoSuchElementException_WhenRequestNotFound() {

            final UUID nonExistentId = UUID.randomUUID();

            NoSuchElementException exception = assertThrows(
                    NoSuchElementException.class,
                    () -> loanRequestService.getLoanRequestInfoById(nonExistentId),
                    "Ожидалось исключение NoSuchElementException, но исключение выброшено не было");

            assertEquals("LoanRequest not found with ID: " + nonExistentId, exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Тесты для метода getClientById")
    class GetClientById {

        @Test
        @DisplayName("Клиент не был найден")
        void testNotFoundClient() {
            when(loanRequestRepository.findByClientId(clientId))
                    .thenReturn(Collections.emptyList());
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> loanRequestService.getClientById(clientId));

            assertEquals("Client not found", exception.getMessage());
            verify(loanRequestRepository).findByClientId(clientId);
            verify(loanRequestToClientDtoMapper, never())
                    .toClientFindByIdDto(any(LoanRequest.class));
            verify(clientInfoDtoMapper, never()).toDto(any(ClientFindByIdDto.class));
        }

        @Test
        @DisplayName("Успешное получение клиента")
        void testGetClientSuccessfully() {
            LoanRequest mockLoanRequest = new LoanRequest();
            ClientFindByIdDto intermediateClientDto = new ClientFindByIdDto(
                    "ООО Ромашка",
                    "1234561256",
                    "1234565236485",
                    "ООО Ромашка",
                    "Общество с ограниченной ответственностью",
                    "62.01",
                    "businessVol",
                    "addressLegal",
                    "clientRepresentative",
                    12.03F,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    "+74564564455",
                    "currentAccount",
                    true);

            ClientResponseDto expectedResponse = new ClientResponseDto(
                    "ООО Ромашка",
                    "1234561256",
                    "1234565236485",
                    "Общество с ограниченной ответственностью",
                    "62.01");

            when(loanRequestRepository.findByClientId(clientId))
                    .thenReturn(List.of(mockLoanRequest));
            when(loanRequestToClientDtoMapper.toClientFindByIdDto(mockLoanRequest))
                    .thenReturn(intermediateClientDto);
            when(clientInfoDtoMapper.toDto(intermediateClientDto)).thenReturn(expectedResponse);

            ClientResponseDto actualResponse = loanRequestService.getClientById(clientId);
            assertSame(expectedResponse, actualResponse);

            verify(loanRequestRepository).findByClientId(clientId);
            verify(loanRequestToClientDtoMapper).toClientFindByIdDto(mockLoanRequest);
            verify(clientInfoDtoMapper).toDto(intermediateClientDto);
        }
    }

    @Nested
    @DisplayName("Тесты для метода getStatusInfo")
    class GetLoanRequestsStatusMonitoring {

        @Test
        @DisplayName("Мониторинг состояния заявки без фильтрации по статусам")
        void returnsLoanRequestStatusMonitoringWithoutStatusFilter() {

            when(loanRequestRepository.findByClientId(CLIENT_ID)).thenReturn(List.of(LOAN_REQUEST));
            when(loanRequestLimitResponseDTOMapper.loanRequestWithLimit(
                            LOAN_REQUEST, LIMIT_FILTERED_REQUEST_DTO))
                    .thenReturn(LOAN_REQUEST_LIMIT_RESPONSE_DTO);
            when(limitService.getLimit(LimitRequestLoanRequestIds.builder()
                            .loanRequestId(List.of(LOAN_REQUEST.getRequestId()))
                            .build()))
                    .thenReturn(List.of(LIMIT_FILTERED_REQUEST_DTO));

            List<LoanRequestLimitResponseDto> result =
                    loanRequestService.getStatusInfo(CLIENT_ID, null);

            assertNotNull(result, "Значение не должно быть null");
            assertEquals(List.of(LOAN_REQUEST_LIMIT_RESPONSE_DTO), result);
        }

        @Test
        @DisplayName("Заявки не найдены")
        void throwNoSuchElementException_whenGetLoanRequestStatusMonitoringNotFound() {
            List<String> statusStrings = List.of("APPROVED");
            List<Status> expectedStatuses =
                    statusStrings.stream().map(Status::valueOf).toList();

            when(loanRequestRepository.findByClientIdAndStatusIn(CLIENT_ID, expectedStatuses))
                    .thenReturn(Collections.emptyList());
            assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestService.getStatusInfo(CLIENT_ID, statusStrings));
        }
    }

    @Nested
    @DisplayName("Тесты для метода sendRequestOnReview")
    class SendLoanRequestOnReview {

        @Test
        @DisplayName("Отправка заявки на рассмотрение")
        void sendLoanRequestOnReview_Completed_Successfully() {
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(LOAN_REQUEST));
            when(loanRequestRepository.save(LOAN_REQUEST)).thenReturn(LOAN_REQUEST);
            when(updatedDataDtoMapper.mapToResponseDto(LOAN_REQUEST))
                    .thenReturn(ON_REVIEW_RESPONSE_DTO);

            LoanRequestUnderReviewResponseDto dto =
                    loanRequestService.sendRequestOnReview(REQUEST_ID, ON_REVIEW_REQUEST_DTO);

            assertEquals(ON_REVIEW_RESPONSE_DTO, dto);
            verify(updatedDataDtoMapper).mapToResponseDto(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Заявка не найдена")
        void sendLoanRequestOnReview_LoanRequestNotFound() {
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.empty());

            assertThrows(
                    NoSuchElementException.class,
                    () -> loanRequestService.sendRequestOnReview(
                            REQUEST_ID, ON_REVIEW_REQUEST_DTO));
            verify(loanRequestRepository).findById(REQUEST_ID);
        }
    }

    @Nested
    @DisplayName("Тесты для метода createLoanRequest")
    class CreateLoanRequest {

        @Test
        @DisplayName("Тест для успешного создания заявки")
        void createLoanRequest_ShouldSaveAndReturnEntity() {
            when(loanRequestDtoMapper.toEntity(LOAN_REQUEST_DTO)).thenReturn(LOAN_REQUEST);
            when(loanRequestRepository.save(LOAN_REQUEST)).thenReturn(LOAN_REQUEST);

            LoanRequest result = loanRequestService.createLoanRequest(LOAN_REQUEST_DTO);

            assertNotNull(result);
            assertEquals(REQUEST_ID, result.getRequestId());
            assertEquals(BigDecimal.valueOf(5000000), result.getAmount());

            verify(loanRequestDtoMapper).toEntity(LOAN_REQUEST_DTO);
            verify(loanRequestRepository).save(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Тест преобразования DTO в Entity")
        void createLoanRequest_ShouldCorrectlyMapDtoToEntity() {
            when(loanRequestDtoMapper.toEntity(LOAN_REQUEST_DTO)).thenReturn(LOAN_REQUEST);
            when(loanRequestRepository.save(any())).thenReturn(LOAN_REQUEST);

            LoanRequest result = loanRequestService.createLoanRequest(LOAN_REQUEST_DTO);

            assertEquals(LOAN_REQUEST, result);
            verify(loanRequestDtoMapper).toEntity(LOAN_REQUEST_DTO);
        }

        @Test
        @DisplayName("Тест обработки ошибок при сохранении")
        void createLoanRequest_ShouldThrowExceptionWhenSaveFails() {
            when(loanRequestDtoMapper.toEntity(LOAN_REQUEST_DTO)).thenReturn(LOAN_REQUEST);
            when(loanRequestRepository.save(LOAN_REQUEST))
                    .thenThrow(new DataAccessException("Ошибка БД") {});

            assertThrows(
                    DataAccessException.class,
                    () -> loanRequestService.createLoanRequest(LOAN_REQUEST_DTO));
        }
    }

    @Nested
    @DisplayName("Тесты для метода findLoanRequest")
    class FindLoanRequest {

        @Test
        @DisplayName("Успешный поиск существующей заявки")
        void findLoanRequest_WhenExists_ShouldReturnRequest() {

            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(LOAN_REQUEST));

            LoanRequest result = loanRequestService.findLoanRequest(REQUEST_ID);

            assertNotNull(result);
            assertEquals(REQUEST_ID, result.getRequestId());
            assertEquals(Status.APPROVED, result.getStatus());
            verify(loanRequestRepository).findById(REQUEST_ID);
        }

        @Test
        @DisplayName("Поиск несуществующей заявки должен выбрасывать исключение")
        void findLoanRequest_WhenNotExists_ShouldThrowException() {
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.empty());

            NoSuchElementException exception = assertThrows(
                    NoSuchElementException.class,
                    () -> loanRequestService.findLoanRequest(REQUEST_ID));

            assertEquals("Документ не найден.", exception.getMessage());
            verify(loanRequestRepository).findById(REQUEST_ID);
        }
    }

    @Nested
    @DisplayName("Тесты для метода changeLoanRequestStatus")
    class ChangeLoanRequestStatus {

        @Test
        @DisplayName("Изменение статуса заявки на 'Отказ по инициативе банка'")
        void changeLoanRequestStatus_toRejectedByBankInitiative_CompletedSuccessfully() {
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(LOAN_REQUEST));
            when(loanRequestRepository.save(LOAN_REQUEST)).thenReturn(LOAN_REQUEST);
            MessageResponseDto dto =
                    loanRequestService.changeLoanRequestStatus(CHANGE_STATUS_REQUEST_DTO);
            assertEquals(RESPONSE_DTO, dto);
            verify(loanRequestRepository, times(1)).save(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Изменение статуса заявки на 'Отказ по инициативе клиента'")
        void changeLoanRequestStatus_toRejectedByClientInitiative_CompletedSuccessfully() {
            CHANGE_STATUS_REQUEST_DTO.setStatus(Status.REJECTED_BY_CLIENT_INITIATIVE.name());
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(LOAN_REQUEST));
            when(loanRequestRepository.save(LOAN_REQUEST)).thenReturn(LOAN_REQUEST);
            MessageResponseDto dto =
                    loanRequestService.changeLoanRequestStatus(CHANGE_STATUS_REQUEST_DTO);
            assertEquals(RESPONSE_DTO, dto);
            verify(loanRequestRepository, times(1)).save(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Изменение статуса заявки на 'Одобрено'")
        void changeLoanRequestStatus_toApproved_CompletedSuccessfully() {
            CHANGE_STATUS_REQUEST_DTO.setStatus(Status.APPROVED.name());
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(LOAN_REQUEST));
            when(loanRequestRepository.save(LOAN_REQUEST)).thenReturn(LOAN_REQUEST);
            MessageResponseDto dto =
                    loanRequestService.changeLoanRequestStatus(CHANGE_STATUS_REQUEST_DTO);
            assertEquals(RESPONSE_DTO, dto);
            verify(loanRequestRepository, times(1)).save(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Заявка с переданным id не найдена")
        void changeLoanRequestStatus_Failed_LoanRequestNotFound() {
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.empty());
            assertThrows(
                    NoSuchElementException.class,
                    () -> loanRequestService.changeLoanRequestStatus(CHANGE_STATUS_REQUEST_DTO));
            verify(loanRequestRepository, never()).save(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Изменение статуса заявки на невалидное значение")
        void changeLoanRequestStatus_InvalidStatus() {
            CHANGE_STATUS_REQUEST_DTO.setStatus("invalid");
            assertThrows(
                    IllegalArgumentException.class,
                    () -> loanRequestService.changeLoanRequestStatus(CHANGE_STATUS_REQUEST_DTO));
            verify(loanRequestRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Тесты для проверки метода getDocument")
    class GetDocument {

        @Test
        @DisplayName("Проверка содержимого документа")
        void getDocument() throws IOException {
            LoanRequest loanRequest = new LoanRequest();
            when(loanRequestRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(loanRequest));
            byte[] pdfBytes = loanRequestService.getDocument(REQUEST_ID);
            assertNotNull(pdfBytes);
            try (InputStream is = new ByteArrayInputStream(pdfBytes);
                    PDDocument document = Loader.loadPDF(pdfBytes)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);
                assertTrue(text.contains("Очень важный документ из базы для заявки " + REQUEST_ID));
            }
        }
    }

    @Nested
    @DisplayName("Тесты для проверки editRequest")
    class EditRequest {

        static final UUID REQUEST_ID = UUID.randomUUID();

        static final UUID MANAGED_ID = UUID.randomUUID();

        static final OffsetDateTime CREATED_DATE = OffsetDateTime.now();

        LoanRequest getLoanRequest() {
            return LoanRequest.builder()
                    .mainRequestId(1L)
                    .requestId(REQUEST_ID)
                    .amount(new BigDecimal(10000))
                    .clientId(MANAGED_ID)
                    .innClient("100000L")
                    .nameClient("NAMECLIENT")
                    .ogrnClient("1234567890123")
                    .okvedClient("ОКВЕД")
                    .createDate(CREATED_DATE)
                    .formOwnership(FormOwnership.OOO)
                    .managerId(MANAGED_ID)
                    .pledge("поручители")
                    .purpose(Purpose.fromValue("Расширение бизнеса"))
                    .status(Status.APPROVED)
                    .termMonths((short) 12)
                    .comment("old comment")
                    .build();
        }

        EditRequestDto getEditRequestDto() {
            EditRequestDto editRequestDto = new EditRequestDto();
            editRequestDto.setComment("comment");
            editRequestDto.setAmount(new BigDecimal(88000));
            editRequestDto.setPledge("pledge");
            editRequestDto.setPurpose("Рефинансирование");
            editRequestDto.setTermMonths(36);
            return editRequestDto;
        }

        LoanRequest getEditLoanRequest() {
            return LoanRequest.builder()
                    .mainRequestId(1L)
                    .requestId(REQUEST_ID)
                    .amount(new BigDecimal(88000))
                    .clientId(MANAGED_ID)
                    .innClient("100000L")
                    .nameClient("NAMECLIENT")
                    .ogrnClient("1234567890123")
                    .okvedClient("ОКВЕД")
                    .createDate(CREATED_DATE)
                    .formOwnership(FormOwnership.OOO)
                    .managerId(MANAGED_ID)
                    .pledge("pledge")
                    .purpose(Purpose.fromValue("Рефинансирование"))
                    .status(Status.APPROVED)
                    .termMonths((short) 36)
                    .comment("comment")
                    .build();
        }

        @Test
        @DisplayName("изменение заявки проходит успешно")
        void editRequestOk() {
            LoanRequest loanRequest = getLoanRequest();
            EditRequestDto editRequestDto = getEditRequestDto();
            LoanRequest editLoanRequest = getEditLoanRequest();

            UpdatedLoanRequestResponseDto updatedDto = new UpdatedLoanRequestResponseDto();
            updatedDto.setRequestId(loanRequest.getRequestId());
            updatedDto.setAmount(editRequestDto.getAmount());
            updatedDto.setComment(editRequestDto.getComment());
            updatedDto.setPledge(editRequestDto.getPledge());
            updatedDto.setPurpose(editRequestDto.getPurpose());
            updatedDto.setTermMonths(editRequestDto.getTermMonths());

            when(loanRequestRepository.findById(loanRequest.getRequestId()))
                    .thenReturn(Optional.of(loanRequest));
            when(updatedDataDtoMapper.toDto(getEditLoanRequest())).thenReturn(updatedDto);
            when(loanRequestRepository.save(editLoanRequest)).thenReturn(editLoanRequest);

            EditResponseDto result =
                    loanRequestService.editRequest(loanRequest.getRequestId(), editRequestDto);

            assertEquals(updatedDto, result.getUpdatedData());
            assertEquals("Loan request updated successfully.", result.getMessage());
        }

        @Test
        @DisplayName("Некорректные данные запроса, ошибка IllegalArgumentException")
        void shouldThrowException_400() {
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.empty());

            assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestService.editRequest(REQUEST_ID, getEditRequestDto()));
            verify(loanRequestRepository, times(1)).findById(REQUEST_ID);
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера")
        void shouldThrowServerError_WhenDatabaseFails() {
            when(loanRequestRepository.findById(REQUEST_ID))
                    .thenThrow(
                            new QueryTimeoutException("Ошибка сервера. Повторите попытку позже."));

            assertThrows(
                    QueryTimeoutException.class,
                    () -> loanRequestService.editRequest(REQUEST_ID, getEditRequestDto()));
            verify(loanRequestRepository, times(1)).findById(REQUEST_ID);
        }
    }

    @Nested
    @DisplayName("Тесты для метода changeLoanRequestStatuses")
    class ChangeLoanRequestStatuses {

        @Captor
        ArgumentCaptor<List<LoanRequest>> loanRequestListCaptor;

        @Test
        @DisplayName("Проверка редактирования статуса заявки")
        void testChangeLoanRequestStatuses_Success() {
            UpdateStatusesRequestDto request = UpdateStatusesRequestDto.builder()
                    .loanRequestId(List.of(LOAN_REQUEST.getRequestId()))
                    .status("REJECTED_BY_BANK_INITIATIVE")
                    .build();
            when(loanRequestRepository.findAllById(request.getLoanRequestId()))
                    .thenReturn(List.of(LOAN_REQUEST));

            loanRequestService.changeLoanRequestStatuses(request);
            verify(loanRequestRepository).saveAll(loanRequestListCaptor.capture());
            assertEquals(loanRequestListCaptor.getValue().size(), 1);
            assertEquals(loanRequestListCaptor.getValue(), List.of(LOAN_REQUEST));
            assertEquals(
                    loanRequestListCaptor.getValue().get(0).getStatus().getValue(),
                    "Rejected by bank initiative");
            verify(loanRequestRepository, times(1)).saveAll(anyList());
        }

        @Test
        @DisplayName("Проверка выброса исключения при отсутствии заявок")
        void testChangeLoanRequestStatuses_RequestNotFound() {
            UpdateStatusesRequestDto request = UpdateStatusesRequestDto.builder()
                    .loanRequestId(List.of(LOAN_REQUEST.getRequestId()))
                    .status("REJECTED_BY_BANK_INITIATIVE")
                    .build();
            when(loanRequestRepository.findAllById(request.getLoanRequestId()))
                    .thenReturn(Collections.emptyList());

            Assert.assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestService.changeLoanRequestStatuses(request));
        }
    }

    @Nested
    class ChangeRequestStatusToDeleted {

        private static final LoanRequest LOAN_REQUEST_DRAFT =
                LoanRequest.builder().status(Status.DRAFT).build();

        private static final LoanRequest LOAN_REQUEST_APPROVED =
                LoanRequest.builder().status(Status.APPROVED).build();

        @Test
        void changeStatusToDeleted_whenRequestIsDraft_changesStatusAndSaves() {
            when(loanRequestRepository.findById(REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_REQUEST_DRAFT));
            when(loanRequestRepository.save(LOAN_REQUEST_DRAFT)).thenReturn(LOAN_REQUEST_DRAFT);

            MessageResponseDto response =
                    loanRequestService.changeRequestStatusOnDeleted(REQUEST_ID);

            assertEquals("Статус заявки успешно изменен", response.getMessage());
            assertEquals(Status.DELETED, LOAN_REQUEST_DRAFT.getStatus());
            verify(loanRequestRepository, times(1)).save(LOAN_REQUEST_DRAFT);
        }

        @Test
        void changeStatusToDeleted_whenRequestNotFound_throwsRequestNotFoundException() {
            when(loanRequestRepository.findById(REQUEST_ID))
                    .thenThrow(RequestNotFoundException.class);

            assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestService.changeRequestStatusOnDeleted(REQUEST_ID));
            verify(loanRequestRepository, never()).save(LOAN_REQUEST_APPROVED);
        }

        @Test
        void changeStatusToDeleted_whenRequestNotInDraft_throwsBadRequest() {
            when(loanRequestRepository.findById(REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_REQUEST_APPROVED));

            assertThrows(
                    LoanRequestStatusChangeException.class,
                    () -> loanRequestService.changeRequestStatusOnDeleted(REQUEST_ID));
            verify(loanRequestRepository, never()).save(LOAN_REQUEST_APPROVED);
        }
    }

    @Nested
    @DisplayName("Тесты для метода updateStatusByOrchestrator")
    class UpdateLoanRequestStatusByOrchestrator {

        private final MessageResponseDto RESPONSE = MessageResponseDto.builder()
                .message("Статус заявки успешно изменен")
                .build();

        @Test
        @DisplayName("Изменение статуса заявки на 'Отказ по инициативе банка'")
        void
                updateLoanRequestStatusByOrchestrator_toRejectedByBankInitiative_CompletedSuccessfully() {
            UPDATE_LOAN_REQUEST_STATUS_BY_ORCHESTRATOR.setDecisionStatus(
                    UpdateLoanRequestStatusRequestDto.DecisionStatusEnum
                            .REJECTED_BY_BANK_INITIATIVE);
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(LOAN_REQUEST));
            when(loanRequestRepository.save(LOAN_REQUEST)).thenReturn(LOAN_REQUEST);
            MessageResponseDto dto = loanRequestService.updateStatusByOrchestrator(
                    UPDATE_LOAN_REQUEST_STATUS_BY_ORCHESTRATOR);
            assertEquals(RESPONSE, dto);
            verify(loanRequestRepository, times(1)).save(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Изменение статуса заявки на 'Предварительно одобрена'")
        void
                updateLoanRequestStatusByOrchestrator_toRejectedByClientInitiative_CompletedSuccessfully() {
            UPDATE_LOAN_REQUEST_STATUS_BY_ORCHESTRATOR.setDecisionStatus(
                    UpdateLoanRequestStatusRequestDto.DecisionStatusEnum.PRELIMINARY_APPROVED);
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(LOAN_REQUEST));
            when(loanRequestRepository.save(LOAN_REQUEST)).thenReturn(LOAN_REQUEST);
            MessageResponseDto dto = loanRequestService.updateStatusByOrchestrator(
                    UPDATE_LOAN_REQUEST_STATUS_BY_ORCHESTRATOR);
            assertEquals(RESPONSE, dto);
            verify(loanRequestRepository, times(1)).save(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Изменение статуса заявки на 'Одобрено'")
        void updateLoanRequestStatusByOrchestrator_toApproved_CompletedSuccessfully() {
            UPDATE_LOAN_REQUEST_STATUS_BY_ORCHESTRATOR.setDecisionStatus(
                    UpdateLoanRequestStatusRequestDto.DecisionStatusEnum.APPROVED);
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(LOAN_REQUEST));
            when(loanRequestRepository.save(LOAN_REQUEST)).thenReturn(LOAN_REQUEST);
            MessageResponseDto dto = loanRequestService.updateStatusByOrchestrator(
                    UPDATE_LOAN_REQUEST_STATUS_BY_ORCHESTRATOR);
            assertEquals(RESPONSE, dto);
            verify(loanRequestRepository, times(1)).save(LOAN_REQUEST);
        }

        @Test
        @DisplayName("Заявка с переданным id не найдена")
        void updateLoanRequestStatusByOrchestrator_Failed_LoanRequestNotFound() {
            when(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.empty());
            assertThrows(
                    NoSuchElementException.class,
                    () -> loanRequestService.updateStatusByOrchestrator(
                            UPDATE_LOAN_REQUEST_STATUS_BY_ORCHESTRATOR));
            verify(loanRequestRepository, never()).save(LOAN_REQUEST);
        }
    }

    @Nested
    @DisplayName("проверка метода getLoanRequestMessageInfo по сбору информации для кафки")
    class getLoanRequestMessageInfo {

        @Test
        @DisplayName("Успешный вывод информации")
        void shouldReturnLoanRequestMessageInfoDtoWhenLoanRequestExists() {
            UUID loanRequestId = UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");
            UUID clientId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

            LoanRequest loanRequest = new LoanRequest();
            loanRequest.setRequestId(loanRequestId);
            loanRequest.setClientId(clientId);
            loanRequest.setNameClient("ООО 'ИТехнологии'");
            loanRequest.setStatus(Status.APPROVED);
            loanRequest.setMainRequestId(111000001000L);

            LoanRequestMessageInfoResponseDto expectedDto = new LoanRequestMessageInfoResponseDto();
            expectedDto.setRequestId(loanRequestId);
            expectedDto.setClientId(clientId);
            expectedDto.setNameClient("ООО 'ИТехнологии'");
            expectedDto.setStatus(LoanRequestMessageInfoResponseDto.StatusEnum.APPROVED);
            expectedDto.setMainRequestId(111000001000L);

            when(loanRequestRepository.findById(loanRequestId))
                    .thenReturn(Optional.of(loanRequest));

            when(loanRequestMessageInfoDtoMapper.toDto(loanRequest)).thenReturn(expectedDto);
            LoanRequestMessageInfoResponseDto result =
                    loanRequestService.getLoanRequestMessageInfoById(loanRequestId);

            assertNotNull(result);
            assertEquals(loanRequestId, result.getRequestId());
            assertEquals(clientId, result.getClientId());
            assertEquals("ООО 'ИТехнологии'", result.getNameClient());
            assertEquals(LoanRequestMessageInfoResponseDto.StatusEnum.APPROVED, result.getStatus());
            assertEquals(111000001000L, result.getMainRequestId());
        }

        @Test
        @DisplayName("Заявка не найдена")
        void shouldThrowRequestNotFoundExceptionWhenLoanRequestNotFound() {
            UUID loanRequestId = UUID.randomUUID();
            when(loanRequestRepository.findById(loanRequestId)).thenReturn(Optional.empty());

            assertThrows(RequestNotFoundException.class, () -> {
                loanRequestService.getLoanRequestMessageInfoById(loanRequestId);
            });
        }
    }

    @Nested
    @DisplayName("Тесты метода getClientIdBySubRequestId")
    class GetClientIdBySubRequestId {

        private final String SUB_REQUEST_ID = "1759498936356-1";

        private final SubRequestIdDto subRequestIdDto = new SubRequestIdDto(SUB_REQUEST_ID);

        private final UUID CLIENT_ID = UUID.randomUUID();

        @Test
        @DisplayName("Успешное получение clientId")
        void getClientIdBySubRequestId_success() {
            when(loanRequestRepository.findClientIdBySubRequestId(SUB_REQUEST_ID))
                    .thenReturn(Optional.of(CLIENT_ID));
            var request = loanRequestService.getClientIdBySubRequestId(subRequestIdDto);
            assertEquals(CLIENT_ID, request.getClientId());
        }

        @Test
        @DisplayName("Дочерняя заявка не найдена")
        void getClientIdBySubRequestId_notFound() {
            when(loanRequestRepository.findClientIdBySubRequestId(SUB_REQUEST_ID))
                    .thenReturn(Optional.empty());
            assertThrows(
                    NoSuchElementException.class,
                    () -> loanRequestService.getClientIdBySubRequestId(subRequestIdDto));
        }
    }

    @Nested
    @DisplayName("Тесты для метода getSubRequests (отображение дочерних заявок)")
    class GetSubRequests {

        @Test
        @DisplayName("Должен успешно вернуть список дочерних заявок при их наличии")
        void getSubRequests_ShouldReturnSubRequests_WhenTheyExist() {
            UUID requestId = UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");

            SubRequest subRequest1 = new SubRequest();
            subRequest1.setSubRequestId("111580011-1");

            SubRequest subRequest2 = new SubRequest();
            subRequest2.setSubRequestId("111580011-2");

            List<SubRequest> subRequests = Arrays.asList(subRequest1, subRequest2);

            SubRequestItemResponseDto dto1 = SubRequestItemResponseDto.builder()
                    .subRequestId("111580011-1")
                    .nameClient("ООО 'ИТехнологии'")
                    .innClient("1234567890")
                    .takenAmount(new BigDecimal("1000000.00"))
                    .createDate(OffsetDateTime.now())
                    .subRequestStatus("Approved")
                    .build();

            SubRequestItemResponseDto dto2 = SubRequestItemResponseDto.builder()
                    .subRequestId("111580011-2")
                    .nameClient("ООО 'ТехноИнновации'")
                    .innClient("0987654321")
                    .takenAmount(new BigDecimal("500000.00"))
                    .createDate(OffsetDateTime.now())
                    .subRequestStatus("Approved")
                    .build();

            when(subRequestRepository.findByMainRequestRequestId(requestId))
                    .thenReturn(subRequests);
            when(subRequestDtoMapper.toSubRequestItemResponseDto(subRequest1)).thenReturn(dto1);
            when(subRequestDtoMapper.toSubRequestItemResponseDto(subRequest2)).thenReturn(dto2);

            SubRequestsResponseDto result = loanRequestService.getSubRequests(requestId);

            assertNotNull(result);
            assertEquals(requestId.toString(), result.getRequestId());
            assertEquals(2, result.getSubRequests().size());

            List<SubRequestItemResponseDto> resultSubRequests = result.getSubRequests();
            assertEquals("111580011-1", resultSubRequests.get(0).getSubRequestId());
            assertEquals("111580011-2", resultSubRequests.get(1).getSubRequestId());

            verify(subRequestRepository, times(1)).findByMainRequestRequestId(requestId);
            verify(subRequestDtoMapper, times(1)).toSubRequestItemResponseDto(subRequest1);
            verify(subRequestDtoMapper, times(1)).toSubRequestItemResponseDto(subRequest2);
        }

        @Test
        @DisplayName("Должен выбросить RequestNotFoundException при отсутствии дочерних заявок")
        void getSubRequests_ShouldThrowRequestNotFoundException_WhenNoSubRequestsExist() {
            UUID requestId = UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");
            List<SubRequest> emptySubRequests = Collections.emptyList();
            when(subRequestRepository.findByMainRequestRequestId(requestId))
                    .thenReturn(emptySubRequests);

            RequestNotFoundException exception = assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestService.getSubRequests(requestId));

            assertEquals("Ошибка. Заявка не найдена", exception.getMessage());
            verify(subRequestRepository, times(1)).findByMainRequestRequestId(requestId);
            verify(subRequestDtoMapper, never()).toSubRequestItemResponseDto(any(SubRequest.class));
        }

        @Test
        @DisplayName("Должен корректно обработать null requestId")
        void getSubRequests_ShouldHandleNullRequestId() {
            UUID nullRequestId = null;
            when(subRequestRepository.findByMainRequestRequestId(nullRequestId))
                    .thenReturn(Collections.emptyList());

            RequestNotFoundException exception = assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestService.getSubRequests(nullRequestId));

            assertEquals("Ошибка. Заявка не найдена", exception.getMessage());
            verify(subRequestRepository, times(1)).findByMainRequestRequestId(nullRequestId);
        }

        @Test
        @DisplayName("Должен корректно маппить все поля SubRequestItemResponseDto")
        void getSubRequests_ShouldCorrectlyMapAllFields() {
            UUID requestId = UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");
            SubRequest subRequest = new SubRequest();
            subRequest.setSubRequestId("111580011-1");

            List<SubRequest> subRequests = Collections.singletonList(subRequest);

            SubRequestItemResponseDto expectedDto = SubRequestItemResponseDto.builder()
                    .subRequestId("111580011-1")
                    .nameClient("ООО 'ИТехнологии'")
                    .innClient("1234567890")
                    .takenAmount(new BigDecimal("1000000.00"))
                    .createDate(OffsetDateTime.now())
                    .closeDate(OffsetDateTime.now().plusMonths(12))
                    .subRequestStatus("Approved")
                    .build();

            when(subRequestRepository.findByMainRequestRequestId(requestId))
                    .thenReturn(subRequests);
            when(subRequestDtoMapper.toSubRequestItemResponseDto(subRequest))
                    .thenReturn(expectedDto);

            SubRequestsResponseDto result = loanRequestService.getSubRequests(requestId);
            SubRequestItemResponseDto resultDto = result.getSubRequests().get(0);

            assertEquals(expectedDto.getSubRequestId(), resultDto.getSubRequestId());
            assertEquals(expectedDto.getNameClient(), resultDto.getNameClient());
            assertEquals(expectedDto.getInnClient(), resultDto.getInnClient());
            assertEquals(expectedDto.getTakenAmount(), resultDto.getTakenAmount());
            assertEquals(expectedDto.getCreateDate(), resultDto.getCreateDate());
            assertEquals(expectedDto.getCloseDate(), resultDto.getCloseDate());
            assertEquals(expectedDto.getSubRequestStatus(), resultDto.getSubRequestStatus());
        }
    }
}
