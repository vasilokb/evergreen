package aston.lab.loanrequest.integration.limit.service.impl;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import aston.lab.loanrequest.exception.LimitBadRequestException;
import aston.lab.loanrequest.exception.LimitFeignServerException;
import aston.lab.loanrequest.exception.LimitServiceError;
import aston.lab.loanrequest.integration.limit.dto.request.LimitIdRequestDto;
import aston.lab.loanrequest.integration.limit.dto.request.LimitRequestLoanRequestIds;
import aston.lab.loanrequest.integration.limit.dto.response.LimitAutofillResponseDto;
import aston.lab.loanrequest.integration.limit.dto.response.LimitFilteredResponseDto;
import aston.lab.loanrequest.integration.limit.feign.LimitFeignClient;
import feign.FeignException;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class LimitServiceImplTest {

    @Mock
    private LimitFeignClient limitFeignClient;

    @InjectMocks
    private LimitServiceImpl limitService;

    private static final LimitRequestLoanRequestIds LOAN_REQUEST_ID =
            LimitRequestLoanRequestIds.builder()
                    .loanRequestId(List.of(UUID.randomUUID()))
                    .build();

    private static final UUID REQUEST_ID = UUID.randomUUID();

    private static final LimitIdRequestDto LIMIT_ID_REQUEST_DTO =
            new LimitIdRequestDto(List.of(REQUEST_ID));

    @Nested
    @DisplayName("Тесты для метода getLimit")
    class GetLimit {

        @Test
        @DisplayName("Выброс LimitServiceError при ошибке сервера (5xx)")
        void getLimit_ShouldThrowLimitServiceError_WhenServerError() {
            doReturn(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build())
                    .when(limitFeignClient)
                    .getLimitInfo(LOAN_REQUEST_ID);

            LimitServiceError exception = assertThrows(
                    LimitServiceError.class, () -> limitService.getLimit(LOAN_REQUEST_ID));

            assertThat("Сервис Limit недоступен.").isEqualTo(exception.getMessage());
            verify(limitFeignClient, times(1)).getLimitInfo(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Выброс LimitBadRequestException при ошибке клиента (4xx)")
        void getLimit_ShouldThrowLimitBadRequestException_WhenClientError() {
            doReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST).build())
                    .when(limitFeignClient)
                    .getLimitInfo(LOAN_REQUEST_ID);

            LimitBadRequestException exception = assertThrows(
                    LimitBadRequestException.class, () -> limitService.getLimit(LOAN_REQUEST_ID));

            assertThat("Некорректный запрос сервис Limit").isEqualTo(exception.getMessage());
            verify(limitFeignClient, times(1)).getLimitInfo(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("ResponseOk")
        void getLimit_shouldReturnResponseOk_whenResponseIsSuccessful() {
            List<LimitFilteredResponseDto> expectedResponse =
                    List.of(new LimitFilteredResponseDto());
            ResponseEntity<List<LimitFilteredResponseDto>> responseEntity =
                    new ResponseEntity<>(expectedResponse, HttpStatus.OK);

            doReturn(responseEntity).when(limitFeignClient).getLimitInfo(LOAN_REQUEST_ID);

            List<LimitFilteredResponseDto> result = limitService.getLimit(LOAN_REQUEST_ID);

            assertThat(result).isEqualTo(expectedResponse);
            verify(limitFeignClient, times(1)).getLimitInfo(LOAN_REQUEST_ID);
        }
    }

    @Nested
    @DisplayName("Тесты для метода getLimitById")
    class GetLimitById {

        @Test
        @DisplayName("Успешный запрос возвращает LimitAutofillResponseDto")
        void returnsLimit_whenFeignClientReturnsData() {
            LimitAutofillResponseDto autofillResponseDto = new LimitAutofillResponseDto();

            doReturn(List.of(autofillResponseDto))
                    .when(limitFeignClient)
                    .getLimitListById(LIMIT_ID_REQUEST_DTO);

            LimitAutofillResponseDto limitById = limitService.getLimitById(REQUEST_ID);

            Assertions.assertThat(limitById).isNotNull();
            Assertions.assertThat(autofillResponseDto).isEqualTo(limitById);
            verify(limitFeignClient).getLimitListById(LIMIT_ID_REQUEST_DTO);
        }

        @Test
        @DisplayName("Проверка выброса исключения при пустом запросе ")
        void returnsThrowLimitBadRequestException_whenResponseIsEmpty() {
            doReturn(List.of()).when(limitFeignClient).getLimitListById(LIMIT_ID_REQUEST_DTO);

            assertThrows(
                    LimitBadRequestException.class, () -> limitService.getLimitById(REQUEST_ID));
        }

        @Test
        @DisplayName("Проверка выброса LimitBadRequestException когда FeignException с кодом 400")
        void returnsThrowLimitBadRequest_whenResponseBadRequest() {
            FeignException feignException = mock(FeignException.class);

            doReturn(HttpStatus.BAD_REQUEST.value()).when(feignException).status();
            doThrow(feignException).when(limitFeignClient).getLimitListById(LIMIT_ID_REQUEST_DTO);

            assertThrows(
                    LimitBadRequestException.class, () -> limitService.getLimitById(REQUEST_ID));
        }

        @Test
        @DisplayName("Проверка выброса LimitFeignServerException когда FeignException с кодом 500")
        void returnsThrowLimitFeignServerException_whenResponseServerError() {
            FeignException feignException = mock(FeignException.class);

            doReturn(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .when(feignException)
                    .status();
            doThrow(feignException).when(limitFeignClient).getLimitListById(LIMIT_ID_REQUEST_DTO);

            assertThrows(
                    LimitFeignServerException.class, () -> limitService.getLimitById(REQUEST_ID));
        }
    }
}
