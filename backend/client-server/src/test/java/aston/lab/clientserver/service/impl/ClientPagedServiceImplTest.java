package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.model.Meta;
import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.dto.request.ClientPageRequestDto;
import aston.lab.clientserver.dto.response.ClientPageResponseDto;
import aston.lab.clientserver.dto.response.ClientPagedResponseDto;
import aston.lab.clientserver.mapper.ClientMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientPagedServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientPagedServiceImpl clientPagedService;

    private ClientPageRequestDto createRequestDto(String order, int page, int size,
                                                  String isActive) {
        return ClientPageRequestDto.builder()
                .sortClientName(order)
                .page(page)
                .size(size)
                .isActive(isActive)
                .build();
    }

    @Test
    void getClients_ReturnsClientPagedResponseDto() {
        ClientPageRequestDto requestDto = createRequestDto("ASC", 1, 5,
                "true");
        PageRequest pageRequest = PageRequest.of(0, 5, Sort.by("nameClient").ascending());

        Client client = createClient();
        Page<Client> clientPage = new PageImpl<>(List.of(client), pageRequest, 1);
        ClientPagedResponseDto expectedResponse = createClientPagedResponseDto(1, 1, "ASC",
                List.of(createClientDto()));

        when(clientRepository.findAllByIsActive(true, pageRequest)).thenReturn(clientPage);
        when(clientMapper.pageClientToClientPagedResponseDto(clientPage)).thenReturn(expectedResponse);

        ClientPagedResponseDto actualResponse = clientPagedService.getClients(requestDto);

        assertThat(actualResponse).usingRecursiveComparison().isEqualTo(expectedResponse);
        verify(clientRepository).findAllByIsActive(true, pageRequest);
        verify(clientMapper).pageClientToClientPagedResponseDto(clientPage);
    }

    @Test
    void getClients_HandlesMultipleClients() {
        ClientPageRequestDto requestDto = createRequestDto("ASC", 1, 5, "true");
        PageRequest pageRequest = PageRequest.of(0, 5, Sort.by("nameClient").ascending());

        Client client1 = createClient();
        Client client2 = createSecondClient();
        Page<Client> clientPage = new PageImpl<>(List.of(client1, client2), pageRequest, 2);

        ClientPagedResponseDto expectedResponse = createClientPagedResponseDto(
                2, 1, "ASC", List.of(createClientDto(), createSecondClientDto())
        );

        when(clientRepository.findAllByIsActive(true, pageRequest)).thenReturn(clientPage);
        when(clientMapper.pageClientToClientPagedResponseDto(clientPage)).thenReturn(expectedResponse);

        ClientPagedResponseDto actualResponse = clientPagedService.getClients(requestDto);

        assertThat(actualResponse).usingRecursiveComparison().isEqualTo(expectedResponse);
        verify(clientRepository).findAllByIsActive(true, pageRequest);
        verify(clientMapper).pageClientToClientPagedResponseDto(clientPage);
    }


    // Вспомогательные методы для создания тестовых данных
    private Client createClient() {
        Client client = new Client();
        client.setInn("6321323773");
        client.setOgrn("1136320021200");
        client.setNameClient("ООО ИТекстиль");
        client.setIsActive(true);
        return client;
    }

    private Client createSecondClient() {
        Client client = new Client();
        client.setInn("7321323773");
        client.setOgrn("2136320021200");
        client.setNameClient("ПАО Газпром");
        client.setIsActive(true);
        return client;
    }

    private ClientPageResponseDto createClientDto() {
        return ClientPageResponseDto.builder()
                .inn("6321323773")
                .ogrn("1136320021200")
                .nameClient("ООО ИТекстиль")
                .isActive(true)
                .build();
    }

    private ClientPageResponseDto createSecondClientDto() {
        return ClientPageResponseDto.builder()
                .inn("7321323773")
                .ogrn("2136320021200")
                .nameClient("ПАО Газпром")
                .isActive(true)
                .build();
    }

    private ClientPagedResponseDto createClientPagedResponseDto(int totalPages, int page, String sortClientName,
                                                                List<ClientPageResponseDto> totalItems) {
        return ClientPagedResponseDto.builder()
                .meta(Meta.builder()
                        .page(page)
                        .totalPages(totalPages)
                        .sortClientName(sortClientName)
                        .build())
                .totalItems(totalItems)
                .build();
    }

}
