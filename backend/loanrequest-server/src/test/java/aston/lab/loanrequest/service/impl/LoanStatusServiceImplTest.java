package aston.lab.loanrequest.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.loanrequest.data.model.LoanStatus;
import aston.lab.loanrequest.data.repository.LoanStatusRepository;
import aston.lab.loanrequest.dto.LoanStatusDto;
import aston.lab.loanrequest.service.mapper.LoanStatusDtoMapper;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.QueryTimeoutException;

@ExtendWith(MockitoExtension.class)
class LoanStatusServiceImplTest {

    @Mock
    private LoanStatusRepository loanStatusRepository;

    @Mock
    private LoanStatusDtoMapper loanStatusDtoMapper;

    @InjectMocks
    private LoanStatusServiceImpl loanStatusService;

    @Nested
    @DisplayName("Тесты для метода getAllStatuses")
    class GetAllStatusesTest {

        @Test
        @DisplayName("Успешное получение списка LoanStatusDto")
        void getAllStatuses_returnListLoanStatusDto_whenResponseOk() {
            LoanStatus loanStatus1 = new LoanStatus(1, "DRAFT", "Черновик");
            LoanStatus loanStatus2 = new LoanStatus(2, "APPROVED", "Одобрено");
            List<LoanStatus> expectedStatuses = List.of(loanStatus1, loanStatus2);

            LoanStatusDto loanStatusDto1 = new LoanStatusDto(1, "DRAFT", "Черновик");
            LoanStatusDto loanStatusDto2 = new LoanStatusDto(2, "APPROVED", "Одобрено");
            List<LoanStatusDto> expectedDtoList = List.of(loanStatusDto1, loanStatusDto2);

            when(loanStatusRepository.findAll()).thenReturn(expectedStatuses);
            when(loanStatusDtoMapper.toDto(loanStatus1)).thenReturn(loanStatusDto1);
            when(loanStatusDtoMapper.toDto(loanStatus2)).thenReturn(loanStatusDto2);

            List<LoanStatusDto> actualList = loanStatusService.getAllStatuses();

            assertEquals(expectedDtoList, actualList);
            verify(loanStatusRepository, times(1)).findAll();
            verify(loanStatusDtoMapper, times(1)).toDto(loanStatus1);
            verify(loanStatusDtoMapper, times(1)).toDto(loanStatus2);
        }

        @Test
        @DisplayName("Тест ServerError")
        void whenRepositoryThrowsException() {
            when(loanStatusRepository.findAll())
                    .thenThrow(new QueryTimeoutException(
                            "Ошибка сервера. Повторите попытку запроса позже."));

            assertThrows(RuntimeException.class, () -> loanStatusService.getAllStatuses());
            verify(loanStatusRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Тесты для метода getStatusById")
    class GetStatusByIdTest {

        @Test
        @DisplayName("Успешное получение LoanStatusDto")
        void getStatusById_returnLoanStatusDto_whenResponseOk() {
            Integer id = 1;
            LoanStatus loanStatus = new LoanStatus(1, "DRAFT", "Черновик");
            LoanStatusDto expectedStatusDto = new LoanStatusDto(1, "DRAFT", "Черновик");

            when(loanStatusRepository.findById(id)).thenReturn(Optional.of(loanStatus));
            when(loanStatusDtoMapper.toDto(loanStatus)).thenReturn(expectedStatusDto);

            Optional<LoanStatusDto> actualLoanStatusById = loanStatusService.getStatusById(id);

            assertEquals(actualLoanStatusById.get(), expectedStatusDto);
            verify(loanStatusRepository, times(1)).findById(id);
            verify(loanStatusDtoMapper, times(1)).toDto(loanStatus);
        }

        @Test
        @DisplayName("NotFound LoanStatusById")
        void getStatusById_returnEmptyLoanStatusDto_whenNotFound() {
            Integer id = 999;
            when(loanStatusRepository.findById(any())).thenReturn(Optional.empty());

            Optional<LoanStatusDto> result = loanStatusService.getStatusById(id);

            assertTrue(result.isEmpty());
            verify(loanStatusRepository, times(1)).findById(id);
        }
    }
}
