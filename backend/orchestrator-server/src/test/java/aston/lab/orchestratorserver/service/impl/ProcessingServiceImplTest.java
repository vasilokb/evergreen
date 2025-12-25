package aston.lab.orchestratorserver.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.orchestratorserver.data.dto.LimitInfoResponseDto;
import aston.lab.orchestratorserver.data.dto.LoanRequestIdsDto;
import aston.lab.orchestratorserver.dto.GetRequestsFilterRequestDto;
import aston.lab.orchestratorserver.dto.GetRequestsResponseDto;
import aston.lab.orchestratorserver.dto.GetRequestsResponseItem;
import aston.lab.orchestratorserver.dto.LoanRequestInfoItem;
import aston.lab.orchestratorserver.dto.LoanRequestInfoResponseDto;
import aston.lab.orchestratorserver.dto.UpdateStatusesDto;
import aston.lab.orchestratorserver.exception.FilteredDataNotFoundException;
import aston.lab.orchestratorserver.integration.limit.feign.LimitFeignClient;
import aston.lab.orchestratorserver.integration.loanrequest.feign.LoanRequestFeignClient;
import aston.lab.orchestratorserver.service.mapper.LoanRequestInfoMapper;
import feign.FeignException;
import java.math.BigDecimal;
import java.time.LocalDate;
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
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class ProcessingServiceImplTest {

    @Mock
    private LoanRequestFeignClient loanRequestFeignClient;

    @Mock
    private LimitFeignClient limitFeignClient;

    @Mock
    private LoanRequestInfoMapper loanRequestInfoMapper;

    @InjectMocks
    private ProcessingServiceImpl processingService;

    @Nested
    @DisplayName("Тесты для метода сервиса updateLoanRequestStatuses")
    class UpdateLoanRequestStatuses {

        static final UpdateStatusesDto VALID_UPDATE_STATUSES_DTO = UpdateStatusesDto.builder()
                .loanRequestId(List.of(UUID.randomUUID(), UUID.randomUUID()))
                .status("REJECTED_BY_BANK_INITIATIVE")
                .build();

        @Test
        @DisplayName("Успешный запрос 200 по изменению статусов заявок в LoanRequest")
        void updateLoanRequestStatuses_ShouldReturnOk_WhenRequestIsValid() throws Exception {
            when(loanRequestFeignClient.setRejectedStatuses(VALID_UPDATE_STATUSES_DTO))
                    .thenReturn(ResponseEntity.ok().build());
            HttpStatusCode resultStatusCode = loanRequestFeignClient
                    .setRejectedStatuses(VALID_UPDATE_STATUSES_DTO)
                    .getStatusCode();
            HttpStatusCode expectedStatusCode = HttpStatusCode.valueOf(200);
            assertEquals(expectedStatusCode, resultStatusCode);
            verify(loanRequestFeignClient, times(1)).setRejectedStatuses(VALID_UPDATE_STATUSES_DTO);
        }

        @Test
        @DisplayName("Ошибка 404, если одна или несколько заявок не найдены в LoanRequest")
        void updateLoanRequestStatuses_ShouldReturnNotFound_WhenRequestNotFound() throws Exception {
            when(loanRequestFeignClient.setRejectedStatuses(VALID_UPDATE_STATUSES_DTO))
                    .thenThrow(FeignException.NotFound.class);
            assertThrows(
                    FeignException.NotFound.class,
                    () -> loanRequestFeignClient.setRejectedStatuses(VALID_UPDATE_STATUSES_DTO));
            verify(loanRequestFeignClient, times(1)).setRejectedStatuses(VALID_UPDATE_STATUSES_DTO);
        }

        @Test
        @DisplayName("Ошибка 500, если произошла ошибка сервера в LoanRequest")
        void updateLoanRequestStatuses_ShouldReturnInternalServerError_WhenInternalServerError()
                throws Exception {
            when(loanRequestFeignClient.setRejectedStatuses(VALID_UPDATE_STATUSES_DTO))
                    .thenThrow(FeignException.InternalServerError.class);
            assertThrows(
                    FeignException.InternalServerError.class,
                    () -> loanRequestFeignClient.setRejectedStatuses(VALID_UPDATE_STATUSES_DTO));
            verify(loanRequestFeignClient, times(1)).setRejectedStatuses(VALID_UPDATE_STATUSES_DTO);
        }
    }

    @Nested
    @DisplayName("Тесты для метода сервиса getRequestsWithFilterAndPagination")
    class GetRequestsWithFilterAndPagination {

        private final UUID loanRequestUUID =
                UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");

        private final LoanRequestInfoItem loanRequestInfoItem = LoanRequestInfoItem.builder()
                .requestId("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1")
                .mainRequestId("111000001000")
                .nameClient("ООО 'ИТехнологии'")
                .innClient("1234567890")
                .amount(BigDecimal.valueOf(50000000))
                .termMonths(24)
                .purposeId(1)
                .createDate(LocalDate.parse("2004-10-19"))
                .statusId(1)
                .build();

        private final LoanRequestInfoResponseDto loanRequestInfoResponseDto =
                LoanRequestInfoResponseDto.builder()
                        .data(Collections.singletonList(loanRequestInfoItem))
                        .totalItems(1)
                        .totalPages(1)
                        .page(1)
                        .pageSize(20)
                        .build();

        private final LoanRequestIdsDto loanRequestIdsDto =
                new LoanRequestIdsDto(Collections.singletonList(loanRequestUUID));

        private final List<LimitInfoResponseDto> limitInfoResponseDto =
                Collections.singletonList(new LimitInfoResponseDto(
                        UUID.fromString("6a53bc08-27c8-4a8e-afd1-aea7af1a5fc6"),
                        UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1"),
                        11000000,
                        12,
                        11000000,
                        12.00));

        private final GetRequestsResponseItem getRequestsResponseItem =
                GetRequestsResponseItem.builder()
                        .requestId(loanRequestInfoItem.getRequestId())
                        .mainRequestId(loanRequestInfoItem.getMainRequestId())
                        .nameClient(loanRequestInfoItem.getNameClient())
                        .innClient(loanRequestInfoItem.getInnClient())
                        .amount(loanRequestInfoItem.getAmount())
                        .termMonths(loanRequestInfoItem.getTermMonths())
                        .purposeId(loanRequestInfoItem.getPurposeId())
                        .createDate(loanRequestInfoItem.getCreateDate())
                        .statusId(loanRequestInfoItem.getStatusId())
                        .build();

        private final GetRequestsResponseDto getRequestsResponseDto =
                GetRequestsResponseDto.builder()
                        .loanRequestData(List.of(getRequestsResponseItem))
                        .totalItems(loanRequestInfoResponseDto.getTotalItems())
                        .totalPages(loanRequestInfoResponseDto.getTotalPages())
                        .page(loanRequestInfoResponseDto.getPage())
                        .pageSize(loanRequestInfoResponseDto.getPageSize())
                        .build();

        private final GetRequestsFilterRequestDto requestParamsDto =
                GetRequestsFilterRequestDto.builder()
                        .nameClient("ООО 'ИТехнологии'")
                        .purposeId(1)
                        .pageSize(20)
                        .page(1)
                        .build();

        @Test
        @DisplayName("Успешное выполнение запроса с отсутствующими данными в MS Limit")
        void getRequestsWithFilterAndPagination_ShouldReturnOk_WhenNoDataFromLimit()
                throws Exception {
            when(loanRequestFeignClient.getFilteredLoanRequestInfo(requestParamsDto))
                    .thenReturn(loanRequestInfoResponseDto);
            when(loanRequestInfoMapper.toGetRequestsResponseDto(loanRequestInfoResponseDto))
                    .thenReturn(getRequestsResponseDto);
            when(limitFeignClient.getLimitInfo(loanRequestIdsDto))
                    .thenReturn(Collections.emptyList());

            GetRequestsResponseDto result =
                    processingService.getRequestsWithFilterAndPagination(requestParamsDto);

            assertThat(result).isNotNull();

            GetRequestsResponseItem resultItem = result.getLoanRequestData().get(0);

            assertThat(resultItem.getLoanRequestId()).isNull();
            assertThat(resultItem.getApprovedAmount()).isNull();
            assertThat(resultItem.getApprovedTermMonths()).isNull();
        }

        @Test
        @DisplayName(
                "Успешное получение и агрегация фильтрованых данных из MS LoanRequest и MS Limit")
        void getRequestsWithFilterAndPagination_ShouldReturnOk_WhenRequestIsValid()
                throws Exception {
            when(loanRequestFeignClient.getFilteredLoanRequestInfo(requestParamsDto))
                    .thenReturn(loanRequestInfoResponseDto);
            when(loanRequestInfoMapper.toGetRequestsResponseDto(loanRequestInfoResponseDto))
                    .thenReturn(getRequestsResponseDto);
            when(limitFeignClient.getLimitInfo(loanRequestIdsDto)).thenReturn(limitInfoResponseDto);

            GetRequestsResponseDto result =
                    processingService.getRequestsWithFilterAndPagination(requestParamsDto);

            assertThat(result).isNotNull();
            assertThat(result.getLoanRequestData()).hasSize(1);

            GetRequestsResponseItem resultItem = result.getLoanRequestData().get(0);
            LimitInfoResponseDto limitItem = limitInfoResponseDto.get(0);

            assertThat(resultItem.getLoanRequestId()).isEqualTo(limitItem.loanRequestId());
            assertThat(resultItem.getApprovedAmount()).isEqualTo(limitItem.approvedAmount());
            assertThat(resultItem.getApprovedTermMonths())
                    .isEqualTo(limitItem.approvedTermMonths());

            verify(loanRequestFeignClient).getFilteredLoanRequestInfo(requestParamsDto);
            verify(loanRequestInfoMapper).toGetRequestsResponseDto(loanRequestInfoResponseDto);
            verify(limitFeignClient).getLimitInfo(loanRequestIdsDto);
        }

        @Test
        @DisplayName(
                "Проверка исключения FilteredDataNotFoundException, если не нашлось данных по фильтрам")
        void
                getRequestsWithFilterAndPagination_ShouldThrowFilteredDataNotFoundException_WhenNoContent() {
            LoanRequestInfoResponseDto emptyLoanRequestInfo = LoanRequestInfoResponseDto.builder()
                    .data(Collections.emptyList())
                    .page(1)
                    .totalPages(1)
                    .pageSize(20)
                    .totalItems(0)
                    .build();

            when(loanRequestFeignClient.getFilteredLoanRequestInfo(requestParamsDto))
                    .thenReturn(emptyLoanRequestInfo);

            FilteredDataNotFoundException exception = assertThrows(
                    FilteredDataNotFoundException.class,
                    () -> processingService.getRequestsWithFilterAndPagination(requestParamsDto));

            assertEquals("Нет данных, соответствующих запросу", exception.getMessage());
            verify(loanRequestFeignClient).getFilteredLoanRequestInfo(requestParamsDto);
            verify(loanRequestInfoMapper, never()).toGetRequestsResponseDto(any());
            verify(limitFeignClient, never()).getLimitInfo(any());
        }
    }
}
