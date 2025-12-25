package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.dto.projection.ManagerClientCount;
import aston.lab.clientserver.dto.request.ManagerIdsRequestDto;
import aston.lab.clientserver.utility.TestUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульное тестирование ClientManagerService")
public class ClientManagerServiceImplTest {

    @InjectMocks
    private ClientManagerServiceImpl clientManagerService;
    @Mock
    private ClientRepository clientRepository;

    @BeforeAll
    static void initTestUtils() {
        TestUtils.setUp();
    }

    @Test
    @DisplayName("Тест проверяет корректное формирование Map<UUID, Long> для менеджеров с клиентами и с 0 для отсутствующих")
    void testGetManagerClientCount() {

        UUID MANAGER_ID_1 = UUID.fromString("587e6233-e21b-45c9-b678-123456789abc");
        UUID MANAGER_ID_2 = UUID.fromString("717e6543-e21b-45c9-b678-123456789abc");
        UUID MANAGER_ID_3 = UUID.fromString("937e6783-e21b-45c9-b678-123456789abc");

        ManagerClientCount m1 = mock(ManagerClientCount.class);
        when(m1.getManager()).thenReturn(MANAGER_ID_1);
        when(m1.getClients()).thenReturn(3L);

        ManagerClientCount m2 = mock(ManagerClientCount.class);
        when(m2.getManager()).thenReturn(MANAGER_ID_2);
        when(m2.getClients()).thenReturn(5L);

        List<ManagerClientCount> repoResult = List.of(m1, m2);

        when(clientRepository.findByManagerIdInAndIsActiveTrue(List.of(MANAGER_ID_1, MANAGER_ID_2, MANAGER_ID_3)))
                .thenReturn(repoResult);

        ManagerIdsRequestDto dto = new ManagerIdsRequestDto(List.of(MANAGER_ID_1, MANAGER_ID_2, MANAGER_ID_3));
        Map<UUID, Long> result = clientManagerService.getManagerClientCount(dto);

        assertEquals(3, result.size());
        assertEquals(3L, result.get(MANAGER_ID_1));
        assertEquals(5L, result.get(MANAGER_ID_2));
        assertEquals(0L, result.get(MANAGER_ID_3));

        verify(clientRepository, times(1)).findByManagerIdInAndIsActiveTrue(anyList());
    }

}
