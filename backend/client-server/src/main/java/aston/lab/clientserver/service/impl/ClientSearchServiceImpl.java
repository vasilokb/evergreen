package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.dto.response.ClientSearchResponseDto;
import aston.lab.clientserver.mapper.ClientResponseMapper;
import aston.lab.clientserver.service.ClientSearchService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientSearchServiceImpl implements ClientSearchService {

    private final ClientRepository clientRepository;
    private final ClientResponseMapper clientResponseMapper;

    @Override
    public ClientSearchResponseDto searchClients(String name, String inn, String ogrn) {
        String namePattern = name != null ? "%" + name.trim().toLowerCase() + "%" : null;
        String innPattern = inn != null ? "%" + inn.trim().toLowerCase() + "%" : null;
        String ogrnPattern = ogrn != null ? "%" + ogrn.trim().toLowerCase() + "%" : null;

        List<Client> clients = clientRepository.searchClients(namePattern, innPattern, ogrnPattern);
        if (clients == null || clients.isEmpty())
            throw new EntityNotFoundException("Клиенты не найдены");


        return clientResponseMapper.toClientSearchResponseDto(clients);
    }

}
