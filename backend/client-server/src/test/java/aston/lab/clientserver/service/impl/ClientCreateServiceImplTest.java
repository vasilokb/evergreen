package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.BusinessVolume;
import aston.lab.clientserver.data.model.Category;
import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.model.ClientRepresentative;
import aston.lab.clientserver.data.model.FormOwnership;
import aston.lab.clientserver.data.model.Okved;
import aston.lab.clientserver.data.model.TelNumber;
import aston.lab.clientserver.data.repository.BusinessVolumeRepository;
import aston.lab.clientserver.data.repository.CategoryRepository;
import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.data.repository.ClientRepresentativeRepository;
import aston.lab.clientserver.data.repository.FormOwnershipRepository;
import aston.lab.clientserver.data.repository.OkvedRepository;
import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientResponseDto;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.mapper.ClientRequestMapper;
import aston.lab.clientserver.mapper.ClientResponseMapper;
import aston.lab.clientserver.mapper.TelNumberMapper;
import aston.lab.clientserver.messaging.MessageProducer;
import aston.lab.clientserver.service.TelNumberService;
import aston.lab.clientserver.utility.TestUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульное тестирование ClientCreateService")
public class ClientCreateServiceImplTest {

    @InjectMocks
    private ClientCreateServiceImpl clientCreateService;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private TelNumberService telNumberService;
    @Mock
    private BusinessVolumeRepository businessVolumeRepository;
    @Mock
    private ClientRepresentativeRepository clientRepresentativeRepository;
    @Mock
    private FormOwnershipRepository formOwnershipRepository;
    @Mock
    private OkvedRepository okvedRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private ClientRequestMapper clientRequestMapper;
    @Mock
    private ClientResponseMapper clientResponseMapper;
    @Mock
    private TelNumberMapper telNumberMapper;
    @Mock
    private MessageProducer messageProducer;

    @BeforeAll
    static void initTestUtils() {
        TestUtils.setUp();
    }

    @Test
    @DisplayName("Тест на успешное создание клиента")
    void saveClient_success() {
        String clientId = String.valueOf(UUID.randomUUID());
        String okvedId = String.valueOf(UUID.randomUUID());
        String businessVolId = String.valueOf(UUID.randomUUID());
        String clientRepresentativeId = String.valueOf(UUID.randomUUID());
        String formOwnershipId = String.valueOf(UUID.randomUUID());
        String categoryId = String.valueOf(UUID.randomUUID());
        String employeeId = String.valueOf(UUID.randomUUID());
        ClientRequestDto clientRequestDto = new ClientRequestDto();
        clientRequestDto.setOkvedId(okvedId);
        clientRequestDto.setBusinessVolId(businessVolId);
        clientRequestDto.setClientRepresentativeId(clientRepresentativeId);
        clientRequestDto.setFormOwnershipId(formOwnershipId);
        clientRequestDto.setTelNumber(List.of("123-456-7890"));
        clientRequestDto.setCategoryId(categoryId);

        Client client = new Client();
        client.setId(UUID.fromString(clientId));

        when(clientRequestMapper.toEntity(clientRequestDto)).thenReturn(client);
        when(okvedRepository.findById(UUID.fromString(okvedId))).thenReturn(Optional.of(new Okved()));
        when(businessVolumeRepository.findById(UUID.fromString(businessVolId))).thenReturn(Optional.of(new BusinessVolume()));
        when(clientRepresentativeRepository.findById(UUID.fromString(clientRepresentativeId))).thenReturn(Optional.of(new ClientRepresentative()));
        when(formOwnershipRepository.findById(UUID.fromString(formOwnershipId))).thenReturn(Optional.of(new FormOwnership()));
        when(categoryRepository.findById(UUID.fromString(categoryId))).thenReturn(Optional.of(new Category()));

        TelNumber telNumber = new TelNumber();
        telNumber.setId(UUID.randomUUID());
        List<TelNumber> telNumberList = List.of(telNumber);
        when(telNumberMapper.toListEntity(any(Client.class), anyList())).thenReturn(telNumberList);
        when(telNumberService.saveTelNumber(any(TelNumber.class))).thenReturn(telNumber);
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(clientResponseMapper.clientToClientResponseDto(any(Client.class))).thenReturn(new ClientResponseDto());

        ClientResponseDto result = clientCreateService.saveClient(clientRequestDto, employeeId);

        assertNotNull(result);
        verify(messageProducer).send(any());
    }

    @Test
    @DisplayName("Тест на исключение NotFoundException")
    void saveClient_notFoundException() {
        ClientRequestDto clientRequestDto = new ClientRequestDto();
        clientRequestDto.setOkvedId(String.valueOf(UUID.randomUUID()));
        when(okvedRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> clientCreateService.saveClient(clientRequestDto,
                UUID.randomUUID().toString()));
    }

}
