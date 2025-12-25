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
import aston.lab.clientserver.mapper.ClientRequestMapper;
import aston.lab.clientserver.mapper.ClientResponseMapper;
import aston.lab.clientserver.service.ClientUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientUpdateServiceImpl implements ClientUpdateService {

    private final ClientRepository clientRepository;
    private final ClientRequestMapper clientRequestMapper;
    private final ClientResponseMapper clientResponseMapper;

    private final FormOwnershipRepository formOwnershipRepository;
    private final OkvedRepository okvedRepository;
    private final BusinessVolumeRepository businessVolumeRepository;
    private final ClientRepresentativeRepository clientRepresentativeRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public Optional<Client> findById(UUID clientId) {
        return clientRepository.findById(clientId);
    }

    @Override
    public Client save(Client client) {
        return clientRepository.save(client);
    }

    @Override
    @Transactional
    public ClientResponseDto updateClient(UUID  clientId, ClientRequestDto clientRequestDto) {
        Client existingClient = clientRepository.findById(clientId)
                .orElseThrow(() -> new NoSuchElementException("Client не найден: " + clientId));

        clientRequestMapper.updateClientFromDto(clientRequestDto, existingClient);

        if (clientRequestDto.getFormOwnershipId() != null) {
            FormOwnership fo = formOwnershipRepository.findById(uuidFrom(clientRequestDto.getFormOwnershipId()))
                    .orElseThrow(() -> new NoSuchElementException("FormOwnership не найден: " + clientRequestDto.getFormOwnershipId()));
            existingClient.setFormOwnershipId(fo);
        }

        if (clientRequestDto.getOkvedId() != null) {
            Okved okved = okvedRepository.findById(uuidFrom(clientRequestDto.getOkvedId()))
                    .orElseThrow(() -> new NoSuchElementException("Okved не найден: " + clientRequestDto.getOkvedId()));
            existingClient.setOkvedId(okved);
        }

        if (clientRequestDto.getBusinessVolId() != null) {
            BusinessVolume bv = businessVolumeRepository.findById(uuidFrom(clientRequestDto.getBusinessVolId()))
                    .orElseThrow(() -> new NoSuchElementException("BusinessVolume не найден: " + clientRequestDto.getBusinessVolId()));
            existingClient.setBusinessVolId(bv);
        }

        if (clientRequestDto.getClientRepresentativeId() != null) {
            ClientRepresentative rep = clientRepresentativeRepository.findById(uuidFrom(clientRequestDto.getClientRepresentativeId()))
                    .orElseThrow(() -> new NoSuchElementException("ClientRepresentative не найден: " + clientRequestDto.getClientRepresentativeId()));
            existingClient.setClientRepresentativeId(rep);
        }

        if (clientRequestDto.getCategoryId() != null) {
            Category category = categoryRepository.findById(uuidFrom(clientRequestDto.getCategoryId()))
                    .orElseThrow(() -> new NoSuchElementException("Category не найден: " + clientRequestDto.getCategoryId()));
            existingClient.setCategory(category);
        }

        updateTelNumbers(existingClient, clientRequestDto.getTelNumber());

        return clientResponseMapper.clientToClientResponseDto(existingClient);
    }

    private void updateTelNumbers(Client client, List<String> telNumbers) {
        if (telNumbers != null && !telNumbers.isEmpty()) {
            client.getTelNumbers().clear();
            for (String telNumberString : telNumbers) {
                TelNumber telNumber = new TelNumber();
                telNumber.setNumber(telNumberString);
                telNumber.setClient(client);
                client.getTelNumbers().add(telNumber);
            }
        }
    }

    private UUID uuidFrom(String s) {
        if (s == null) return null;
        return UUID.fromString(s);
    }
}
