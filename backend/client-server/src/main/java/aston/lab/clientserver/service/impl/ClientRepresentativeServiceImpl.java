package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.ClientRepresentative;
import aston.lab.clientserver.data.repository.ClientRepresentativeRepository;
import aston.lab.clientserver.dto.response.ClientRepresentativeDto;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.mapper.ClientMapper;
import aston.lab.clientserver.service.ClientRepresentativeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientRepresentativeServiceImpl implements ClientRepresentativeService {

    private final ClientRepresentativeRepository clientRepresentativeRepository;
    private final ClientMapper clientMapper;

    @Override
    public List<ClientRepresentativeDto> getAllClientRepresentatives() {
        List<ClientRepresentative> representatives = clientRepresentativeRepository.findAll();

        if (representatives.isEmpty()) {
            throw new ResourceNotFoundException("Представители клиентов не найдены");
        }

        return representatives.stream()
                .map(clientMapper::clientRepresentativeToDto)
                .collect(Collectors.toList());
    }

}