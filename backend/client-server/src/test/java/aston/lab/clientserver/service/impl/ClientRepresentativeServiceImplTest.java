package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.ClientRepresentative;
import aston.lab.clientserver.data.repository.ClientRepresentativeRepository;
import aston.lab.clientserver.dto.response.ClientRepresentativeDto;
import aston.lab.clientserver.mapper.ClientMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.atLeast;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульные тестирование ClientRepresentativeService")
public class ClientRepresentativeServiceImplTest {

    @InjectMocks
    private ClientRepresentativeServiceImpl clientRepresentativeService;

    @Mock
    private ClientRepresentativeRepository clientRepresentativeRepository;

    @Mock
    private ClientMapper clientMapper;

    @Test
    @DisplayName("Получение всех представителей")
    public void getAllClientRepresentativesTest() {
        var entities = List.of(new ClientRepresentative(), new ClientRepresentative());

        when(clientRepresentativeRepository.findAll()).thenReturn(entities);
        when(clientMapper.clientRepresentativeToDto(any(ClientRepresentative.class)))
                .thenReturn(new ClientRepresentativeDto());

        var actualClientRepresentatives = clientRepresentativeService.getAllClientRepresentatives();

        verify(clientRepresentativeRepository).findAll();
        verify(clientMapper, atLeast(2)).clientRepresentativeToDto(any(ClientRepresentative.class));
        assertThat(actualClientRepresentatives.size()).isEqualTo(2);
    }

}
