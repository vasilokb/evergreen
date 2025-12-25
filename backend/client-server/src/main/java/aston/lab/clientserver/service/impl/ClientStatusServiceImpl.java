package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.dto.request.ActivationStatusRequest;
import aston.lab.clientserver.dto.response.ActivationStatusResponse;
import aston.lab.clientserver.service.ClientStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientStatusServiceImpl implements ClientStatusService {

    private final ClientRepository clientRepository;

    @Override
    public ActivationStatusResponse updateActivationStatus(ActivationStatusRequest request) {
        List<Client> clients = clientRepository.findAllById(request.getUpdatedClients());

        // Проверяем, что ВСЕ UUID найдены
        List<UUID> foundClientIds = clients.stream().map(Client::getId).toList();
        List<UUID> missingClients = request.getUpdatedClients().stream()
                .filter(id -> !foundClientIds.contains(id))
                .toList();

        if (!missingClients.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректные параметры запроса");
        }

        clients.forEach(client -> client.setIsActive(request.getIsActive()));
        clientRepository.saveAll(clients);

        List<ActivationStatusResponse.ClientStatus> updatedClients = clients.stream()
                .map(client -> new ActivationStatusResponse.ClientStatus(client.getId(), client.getIsActive()))
                .collect(Collectors.toList());

        return ActivationStatusResponse.builder().updatedClients(updatedClients).build();
    }

}
