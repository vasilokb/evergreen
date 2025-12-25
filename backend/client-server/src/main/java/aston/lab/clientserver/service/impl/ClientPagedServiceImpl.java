package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.dto.request.ClientPageRequestDto;
import aston.lab.clientserver.dto.response.ClientPagedResponseDto;
import aston.lab.clientserver.mapper.ClientMapper;
import aston.lab.clientserver.service.ClientPagedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientPagedServiceImpl implements ClientPagedService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    public ClientPagedResponseDto getClients(ClientPageRequestDto requestDto) {
        String sortFieldName = "nameClient";
        String order = requestDto.getSortClientName();
        boolean isActive = Boolean.parseBoolean(requestDto.getIsActive());

        int page = requestDto.getPage();
        int size = requestDto.getSize();
        Sort sorting = "ASC".equalsIgnoreCase(order) ? Sort.by(sortFieldName).ascending() :
                Sort.by(sortFieldName).descending();
        PageRequest pageRequest = PageRequest.of(page - 1, size, sorting);

        log.info("Получение страницы клиентов с параметрами: page={}, size={}, order={}, isActive={}",
                page, size, order, isActive);

        Page<Client> clientPage = clientRepository.findAllByIsActive(isActive, pageRequest);

        return clientMapper.pageClientToClientPagedResponseDto(clientPage);
    }

}

