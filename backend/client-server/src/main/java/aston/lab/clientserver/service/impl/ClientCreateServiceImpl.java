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
import aston.lab.clientserver.exception.ClientExistsException;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.kafka.MessagePayload;
import aston.lab.clientserver.kafka.WelcomeNotificationBody;
import aston.lab.clientserver.mapper.ClientRequestMapper;
import aston.lab.clientserver.mapper.ClientResponseMapper;
import aston.lab.clientserver.mapper.TelNumberMapper;
import aston.lab.clientserver.service.ClientCreateService;
import aston.lab.clientserver.messaging.MessageProducer;
import aston.lab.clientserver.service.TelNumberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientCreateServiceImpl implements ClientCreateService {

    private final ClientRepository clientRepository;
    private final TelNumberService telNumberService;
    private final BusinessVolumeRepository businessVolumeRepository;
    private final ClientRepresentativeRepository clientRepresentativeRepository;
    private final FormOwnershipRepository formOwnershipRepository;
    private final OkvedRepository okvedRepository;
    private final CategoryRepository categoryRepository;
    private final ClientRequestMapper clientRequestMapper;
    private final ClientResponseMapper clientResponseMapper;
    private final TelNumberMapper telNumberMapper;
    private final MessageProducer messageProducer;

    @Override
    @Transactional
    public ClientResponseDto saveClient(ClientRequestDto clientRequestDto, String requestEmployeeId) {
        validateClientUniqueness(clientRequestDto.getInn(), clientRequestDto.getOgrn());

        Okved okved = okvedRepository.findById(UUID.fromString(clientRequestDto.getOkvedId()))
                .orElseThrow(() -> new ResourceNotFoundException("Okved not found"));
        BusinessVolume businessVolume = businessVolumeRepository.findById(UUID.fromString(clientRequestDto.getBusinessVolId()))
                .orElseThrow(() -> new ResourceNotFoundException("BusinessVolume not found"));
        ClientRepresentative clientRepresentative = clientRepresentativeRepository.findById(UUID.fromString(clientRequestDto.getClientRepresentativeId()))
                .orElseThrow(() -> new ResourceNotFoundException("ClientRepresentative not found"));
        FormOwnership formOwnership = formOwnershipRepository.findById(UUID.fromString(clientRequestDto.getFormOwnershipId()))
                .orElseThrow(() -> new ResourceNotFoundException("FormOwnership not found"));
        Category category = categoryRepository.findById(UUID.fromString(clientRequestDto.getCategoryId()))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Client savedClient = createAndSaveClient(clientRequestDto, okved, businessVolume, clientRepresentative, formOwnership, category, requestEmployeeId);

        List<TelNumber> telNumbers = addAndGet(savedClient, clientRequestDto.getTelNumber());

        sendWelcomeNotification(savedClient, clientRepresentative);

        return buildClientResponse(savedClient, clientRequestDto);
    }

    private void validateClientUniqueness(String inn, String ogrn) {
        clientRepository.findByInn(inn)
                .ifPresent(c -> {
                    throw new ClientExistsException("Клиент с таким ИНН уже есть в базе.");
                });
        clientRepository.findByOgrn(ogrn)
                .ifPresent(c -> {
                    throw new ClientExistsException("Клиент с таким ОГРН уже есть в базе.");
                });
    }

    private Client createAndSaveClient(ClientRequestDto clientRequestDto, Okved okved, BusinessVolume businessVolume,
                                       ClientRepresentative clientRepresentative, FormOwnership formOwnership,
                                       Category category, String requestEmployeeId) {
        Client client = clientRequestMapper.toEntity(clientRequestDto);
        Client newClient = client.toBuilder()
                .formOwnershipId(formOwnership)
                .clientRepresentativeId(clientRepresentative)
                .okvedId(okved)
                .businessVolId(businessVolume)
                .category(category)
                .employeeId(UUID.fromString(requestEmployeeId))
                .isActive(true)
                .build();
        return clientRepository.save(newClient);
    }

    private void sendWelcomeNotification(Client savedClient, ClientRepresentative clientRepresentative) {
        var body = WelcomeNotificationBody.builder()
                .nameClient(savedClient.getNameClient())
                .fullName(savedClient.getFullNameClient())
                .inn(savedClient.getInn())
                .ogrn(savedClient.getOgrn())
                .build();
        var welcomeNotification = new MessagePayload("email", clientRepresentative.getEmail(), body);
        messageProducer.send(welcomeNotification);
    }

    private ClientResponseDto buildClientResponse(Client savedClient, ClientRequestDto clientRequestDto) {
        ClientResponseDto clientResponseDto = clientResponseMapper.clientToClientResponseDto(savedClient);
        clientResponseDto.setTelNumber(clientRequestDto.getTelNumber());
        clientResponseDto.setMessage("Клиент успешно создан");
        return clientResponseDto;
    }

    private List<TelNumber> addAndGet(Client client, List<String> telNumbers) {
        List<TelNumber> telNumberList = telNumberMapper.toListEntity(client, telNumbers);
        log.info("telNumberList: {}", telNumberList.get(0));
        return telNumberList.stream().map(telNumberService::saveTelNumber).toList();
    }

}
