package aston.lab.loanrequest.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.loanrequest.data.model.LoanPurpose;
import aston.lab.loanrequest.data.repository.LoanPurposeRepository;
import aston.lab.loanrequest.dto.PurposeDto;
import aston.lab.loanrequest.service.mapper.LoanPurposeDtoMapper;
import jakarta.persistence.QueryTimeoutException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class LoanPurposeServiceImplTest {

    @Mock
    private LoanPurposeRepository loanPurposeRepository;

    @Mock
    private LoanPurposeDtoMapper loanPurposeDtoMapper;

    @InjectMocks
    private LoanPurposeServiceImpl loanPurposeService;

    @Test
    @DisplayName("Успешное получение списка всех целей финансирования")
    void getAllPurposes_shouldReturnAllPurposes_whenResponseOk() {
        LoanPurpose purpose1 =
                new LoanPurpose(1, "WORKING_CAPITAL", "Пополнение оборотных средств");
        LoanPurpose purpose2 = new LoanPurpose(2, "BUSINESS_EXPANSION", "Расширение бизнеса");
        LoanPurpose purpose3 = new LoanPurpose(3, "REFINANCING", "Рефинансирование");
        List<LoanPurpose> purposesFromRepository = List.of(purpose1, purpose2, purpose3);

        PurposeDto dto1 = new PurposeDto(1, "WORKING_CAPITAL", "Пополнение оборотных средств");
        PurposeDto dto2 = new PurposeDto(2, "BUSINESS_EXPANSION", "Расширение бизнеса");
        PurposeDto dto3 = new PurposeDto(3, "REFINANCING", "Рефинансирование");
        List<PurposeDto> expectedDtos = List.of(dto1, dto2, dto3);

        when(loanPurposeRepository.findAll()).thenReturn(purposesFromRepository);
        when(loanPurposeDtoMapper.toDto(purpose1)).thenReturn(dto1);
        when(loanPurposeDtoMapper.toDto(purpose2)).thenReturn(dto2);
        when(loanPurposeDtoMapper.toDto(purpose3)).thenReturn(dto3);

        List<PurposeDto> result = loanPurposeService.getAllPurposes();

        assertEquals(3, result.size());
        assertEquals(expectedDtos, result);
        verify(loanPurposeRepository, times(1)).findAll();
        verify(loanPurposeDtoMapper, times(1)).toDto(purpose1);
        verify(loanPurposeDtoMapper, times(1)).toDto(purpose2);
        verify(loanPurposeDtoMapper, times(1)).toDto(purpose3);
    }

    @Test
    @DisplayName("Тест ServerError")
    void whenRepositoryThrowsException() {
        when(loanPurposeRepository.findAll())
                .thenThrow(new QueryTimeoutException(
                        "Ошибка сервера. Повторите попытку запроса позже."));
        assertThrows(RuntimeException.class, () -> loanPurposeService.getAllPurposes());
        verify(loanPurposeRepository, times(1)).findAll();
    }
}
