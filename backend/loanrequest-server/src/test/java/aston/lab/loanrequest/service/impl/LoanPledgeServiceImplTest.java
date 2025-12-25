package aston.lab.loanrequest.service.impl;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.loanrequest.data.model.LoanPledge;
import aston.lab.loanrequest.data.repository.LoanPledgeRepository;
import aston.lab.loanrequest.dto.PledgeDto;
import aston.lab.loanrequest.service.mapper.LoanPledgeDtoMapper;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.QueryTimeoutException;

@ExtendWith(MockitoExtension.class)
public class LoanPledgeServiceImplTest {

    @Mock
    private LoanPledgeRepository loanPledgeRepository;

    @Mock
    private LoanPledgeDtoMapper loanPledgeDtoMapper;

    @InjectMocks
    private PledgeServiceImpl loanPledgeService;

    private final LoanPledgeDtoMapper mapper = Mappers.getMapper(LoanPledgeDtoMapper.class);

    @Test
    @DisplayName("Успешное получение списка всех видов обеспечения")
    void getAllPledges_shouldReturnAllPledges_whenResponseOk() {
        LoanPledge pledge1 =
                new LoanPledge(1, "guarantee_of_founders", "Поручительство учредителей");
        LoanPledge pledge2 =
                new LoanPledge(2, "guarantee_of_third_parties", "Поручительство третьих лиц");
        LoanPledge pledge3 = new LoanPledge(3, "real_estate_collateral", "Залог недвижимости");
        List<LoanPledge> pledgesFromRepository = List.of(pledge1, pledge2, pledge3);

        PledgeDto dto1 = new PledgeDto(1, "guarantee_of_founders", "Поручительство учредителей");
        PledgeDto dto2 =
                new PledgeDto(2, "guarantee_of_third_parties", "Поручительство третьих лиц");
        PledgeDto dto3 = new PledgeDto(3, "real_estate_collateral", "Залог недвижимости");
        List<PledgeDto> expectedDtos = List.of(dto1, dto2, dto3);

        when(loanPledgeRepository.findAll()).thenReturn(pledgesFromRepository);
        when(loanPledgeDtoMapper.toDto(pledge1)).thenReturn(dto1);
        when(loanPledgeDtoMapper.toDto(pledge2)).thenReturn(dto2);
        when(loanPledgeDtoMapper.toDto(pledge3)).thenReturn(dto3);

        List<PledgeDto> result = loanPledgeService.getAllPledges();
        assertThat(result).hasSize(3).containsExactlyElementsOf(expectedDtos);

        verify(loanPledgeRepository, times(1)).findAll();
        verify(loanPledgeDtoMapper, times(1)).toDto(pledge1);
        verify(loanPledgeDtoMapper, times(1)).toDto(pledge2);
        verify(loanPledgeDtoMapper, times(1)).toDto(pledge3);
    }

    @Test
    @DisplayName("Тест ServerError")
    void whenRepositoryThrowsException() {
        when(loanPledgeRepository.findAll())
                .thenThrow(new QueryTimeoutException(
                        "Ошибка сервера. Повторите попытку запроса позже."));

        assertThrows(RuntimeException.class, () -> loanPledgeService.getAllPledges());
        verify(loanPledgeRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Тест Маппера")
    void shouldMapLoanPledgeToPledgeDtoCorrectly() {
        LoanPledge loanPledge = new LoanPledge(1, "real_estate_collateral", "Залог недвижимости");

        PledgeDto dto = mapper.toDto(loanPledge);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(loanPledge.getId());
        assertThat(dto.getName()).isEqualTo(loanPledge.getName());
        assertThat(dto.getDescription()).isEqualTo(loanPledge.getDescription());
    }

    @Test
    @DisplayName("Преобразование null в null")
    void shouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }
}
