package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.dto.response.ClientSearchResponseDto;
import aston.lab.clientserver.mapper.ClientResponseMapper;
import aston.lab.clientserver.utility.TestUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульное тестирование ClientSearchService")
public class ClientSearchServiceImplTest {

    @InjectMocks
    private ClientSearchServiceImpl clientSearchService;

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private ClientResponseMapper clientResponseMapper;

    @BeforeAll
    static void initTestUtils() {
        TestUtils.setUp();
    }

    @Test
    @DisplayName("Тест успешного поиска клиентов по имени, ИНН или ОГРН")
    void testSearchClientsSuccess() {

        String name = "ООО";
        String inn = null;
        String ogrn = null;
        List<Client> clients = List.of(TestUtils.client, TestUtils.client2);

        when(clientRepository.searchClients("%ооо%", null, null)).thenReturn(clients);
        when(clientResponseMapper.toClientSearchResponseDto(clients)).thenReturn(TestUtils.clientSearchResponseDto);

        ClientSearchResponseDto result = clientSearchService.searchClients(name, inn, ogrn);

        assertNotNull(result);
        assertEquals(TestUtils.clientSearchResponseDto, result);
        assertEquals(2, result.getClients().size());
        assertEquals("ООО 'ИТекстиль'", result.getClients().get(0).getClientName());
        assertEquals("ООО 'Рога и копыта'", result.getClients().get(1).getClientName());
        verify(clientRepository, times(1)).searchClients("%ооо%", null, null);
        verify(clientResponseMapper, times(1)).toClientSearchResponseDto(clients);
    }

    @Test
    @DisplayName("Тест успешного поиска клиентов по ИНН")
    void testSearchClientsByInnSuccess() {

        String name = null;
        String inn = "6321322525";
        String ogrn = null;
        List<Client> clients = List.of(TestUtils.client, TestUtils.client2);

        when(clientRepository.searchClients(null, "%6321322525%", null)).thenReturn(clients);
        when(clientResponseMapper.toClientSearchResponseDto(clients)).thenReturn(TestUtils.clientSearchResponseDto);

        ClientSearchResponseDto result = clientSearchService.searchClients(name, inn, ogrn);

        assertNotNull(result);
        assertEquals(TestUtils.clientSearchResponseDto, result);
        assertEquals(2, result.getClients().size());
        assertEquals("ООО 'ИТекстиль'", result.getClients().get(0).getClientName());
        assertEquals("ООО 'Рога и копыта'", result.getClients().get(1).getClientName());

        verify(clientRepository, times(1)).searchClients(null,
                "%6321322525%", null);
        verify(clientResponseMapper, times(1)).toClientSearchResponseDto(clients);
    }

    @Test
    @DisplayName("Тест поиска клиентов с пустым результатом")
    void testSearchClientsEmptyResult_WithThrow() {
        assertThrows(EntityNotFoundException.class, () -> clientSearchService.searchClients(null, null, null));
    }

    @Test
    @DisplayName("Тест успешного поиска клиентов по ОГРН")
    void testSearchClientsByOgrnSuccess() {

        String name = null;
        String inn = null;
        String ogrn = "1136320021512";
        List<Client> clients = List.of(TestUtils.client, TestUtils.client2);

        when(clientRepository.searchClients(null, null, "%1136320021512%")).thenReturn(clients);
        when(clientResponseMapper.toClientSearchResponseDto(clients)).thenReturn(TestUtils.clientSearchResponseDto);

        ClientSearchResponseDto result = clientSearchService.searchClients(name, inn, ogrn);

        assertNotNull(result);
        assertEquals(TestUtils.clientSearchResponseDto, result);
        assertEquals(2, result.getClients().size());
        assertEquals("ООО 'ИТекстиль'", result.getClients().get(0).getClientName());
        assertEquals("ООО 'Рога и копыта'", result.getClients().get(1).getClientName());

        verify(clientRepository, times(1)).searchClients(null, null,
                "%1136320021512%");
        verify(clientResponseMapper, times(1)).toClientSearchResponseDto(clients);
    }

}
