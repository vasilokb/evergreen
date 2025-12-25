package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.BusinessVolume;
import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.model.ClientRepresentative;
import aston.lab.clientserver.data.model.FormOwnership;
import aston.lab.clientserver.data.model.Okved;
import aston.lab.clientserver.data.repository.BusinessVolumeRepository;
import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.data.repository.ClientRepresentativeRepository;
import aston.lab.clientserver.data.repository.FormOwnershipRepository;
import aston.lab.clientserver.data.repository.OkvedRepository;
import aston.lab.clientserver.dto.response.ClientFindByIdDto;
import aston.lab.clientserver.exception.CheckValidationException;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.mapper.ClientResponseMapper;
import aston.lab.clientserver.utility.ClientValidationUtil;
import aston.lab.clientserver.utility.TestUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульное тестирование ClientService")
class ClientServiceImplTest {

    @InjectMocks
    private ClientServiceImpl clientService;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private BusinessVolumeRepository businessVolumeRepository;
    @Mock
    private ClientRepresentativeRepository clientRepresentativeRepository;
    @Mock
    private FormOwnershipRepository formOwnershipRepository;
    @Mock
    private OkvedRepository okvedRepository;
    @Mock
    private ClientResponseMapper clientResponseMapper;

    @BeforeAll
    static void initTestUtils() {
        TestUtils.setUp();
    }

    @Test
    @DisplayName("Тест ClientValidationUtil — неверные параметры")
    void testValidationUtilInvalidParams() {
        String inn = "63213225258"; // некорректный
        String ogrn = "1136320021512"; // корректный

        CheckValidationException ex = assertThrows(CheckValidationException.class, () ->
                ClientValidationUtil.checkNameInnOgrnValidation(null, inn, ogrn));

        assertEquals("ИНН должен содержать 10 или 12 цифр.", ex.getMessage());
    }

    @Test
    @DisplayName("Тест успешного нахождения клиента по id")
    void testFindByIdSuccess() {
        UUID id = UUID.randomUUID();
        Client client = new Client();
        client.setId(id);
        Optional<Client> clientOptional = Optional.of(client);
        when(clientResponseMapper.clientFindByIdDto(client)).thenReturn(TestUtils.clientFindByIdDto);
        when(clientRepository.findById(id)).thenReturn(clientOptional);

        ClientFindByIdDto findClient = clientService.findClientById(id.toString());

        assertEquals(TestUtils.clientFindByIdDto, findClient);
        verify(clientRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Тест поиск по id на ошибку: Клиент не найден")
    void testNotFoundClientByIdFailure() {
        String wrongId = "f40b55ab-f9ce-488b-8d36-3615b2599487";

        assertThrows(ResourceNotFoundException.class, () -> clientService.findClientById(wrongId));
        verify(clientRepository, times(1)).findById(UUID.fromString(wrongId));
    }

    @Test
    @DisplayName("Тест успешной замены id на соответствующие значения из других таблиц")
    void test_mappingForResponseClientFindByIdDto_Success() throws InvocationTargetException,
            IllegalAccessException, NoSuchMethodException {
        String ownershipString = "Общество с ограниченной ответственностью";
        String okvedString = "62.01";
        String businessVolumeString = "Крупный бизнес";
        String clientRepresentativeString = "Кузнецова Анна Александровна";

        Optional<FormOwnership> formOwnershipOptional = Optional.of(FormOwnership.builder()
                .id(UUID.randomUUID())
                .fullName(ownershipString)
                .build());
        Optional<Okved> okvedOptional = Optional.of(Okved.builder()
                .id(UUID.randomUUID())
                .code(okvedString)
                .build());
        Optional<BusinessVolume> businessVolumeOptional = Optional.of(BusinessVolume.builder()
                .id(UUID.randomUUID())
                .category(businessVolumeString)
                .build());
        Optional<ClientRepresentative> clientRepresentativeOptional = Optional.of(ClientRepresentative.builder()
                .id(UUID.randomUUID())
                .fullName(clientRepresentativeString)
                .build());

        when(clientResponseMapper.clientFindByIdDto(any())).thenReturn(TestUtils.clientFindByIdDto2);
        when(formOwnershipRepository.findById(any())).thenReturn(formOwnershipOptional);
        when(okvedRepository.findById(any())).thenReturn(okvedOptional);
        when(businessVolumeRepository.findById(any())).thenReturn(businessVolumeOptional);
        when(clientRepresentativeRepository.findById(any())).thenReturn(clientRepresentativeOptional);

        Method privateMethod = ClientServiceImpl.class.getDeclaredMethod("mappingForResponseClientFindByIdDto", Client.class);
        privateMethod.setAccessible(true);
        ClientFindByIdDto actual = (ClientFindByIdDto) privateMethod.invoke(clientService, TestUtils.client2);

        assertEquals(ownershipString, actual.getFormOwnership());
        assertEquals(okvedString, actual.getOkved());
        assertEquals(businessVolumeString, actual.getBusinessVol());
        assertEquals(clientRepresentativeString, actual.getClientRepresentative());
    }

}
