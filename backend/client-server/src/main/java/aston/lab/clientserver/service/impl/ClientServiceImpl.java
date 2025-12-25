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
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.mapper.ClientResponseMapper;
import aston.lab.clientserver.service.ClientService;
import aston.lab.clientserver.utility.ClientValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final BusinessVolumeRepository businessVolumeRepository;
    private final ClientRepresentativeRepository clientRepresentativeRepository;
    private final FormOwnershipRepository formOwnershipRepository;
    private final OkvedRepository okvedRepository;
    private final ClientResponseMapper clientResponseMapper;

    @Override
    public ClientFindByIdDto findClientById(String id) {
        if (!ClientValidationUtil.isValidId(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректные параметры запроса");
        }
        Client client = clientRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResourceNotFoundException("Клиент не найден"));

        return mappingForResponseClientFindByIdDto(client);
    }

    /**
     * Метод для преобразования выводимых данных - замена id на значения полей
     *
     * @param client исходный класс, содержащий id вместо значений
     * @return замененный DTO уже со значениями, вместо id
     */
    private ClientFindByIdDto mappingForResponseClientFindByIdDto(Client client) {
        ClientFindByIdDto clientFindByIdDto = clientResponseMapper.clientFindByIdDto(client);

        Optional<FormOwnership> formOwnershipOptional
                = formOwnershipRepository.findById(UUID.fromString(clientFindByIdDto.getFormOwnership()));
        Optional<Okved> okvedOptional
                = okvedRepository.findById(UUID.fromString(clientFindByIdDto.getOkved()));
        Optional<BusinessVolume> businessVolumeOptional
                = businessVolumeRepository.findById(UUID.fromString(clientFindByIdDto.getBusinessVol()));
        Optional<ClientRepresentative> clientRepresentativeOptional
                = clientRepresentativeRepository.findById(UUID.fromString(clientFindByIdDto.getClientRepresentative()));

        String formOwnershipFullName = formOwnershipOptional
                .map(FormOwnership::getFullName)
                .orElse("Данные не найдены");
        String formOwnershipAbbName = formOwnershipOptional
                .map(FormOwnership::getName)
                .orElse("Данные не найдены");
        String okvedName = okvedOptional
                .map(Okved::getCode)
                .orElse("Данные не найдены");
        String businessVolumeCategory = businessVolumeOptional
                .map(BusinessVolume::getCategory)
                .orElse("Данные не найдены");
        String clientRepresentativeFullName = clientRepresentativeOptional
                .map(ClientRepresentative::getFullName)
                .orElse("Данные не найдены");
        String clientRepresentativeJob = clientRepresentativeOptional
                .map(ClientRepresentative::getJobTitle)
                .orElse("Данные не найдены");
        String clientRepresentativeEMail = clientRepresentativeOptional
                .map(ClientRepresentative::getEmail)
                .orElse("Данные не найдены");

        clientFindByIdDto.setFormOwnership(formOwnershipFullName);
        clientFindByIdDto.setFormOwnershipAbb(formOwnershipAbbName);
        clientFindByIdDto.setOkved(okvedName);
        clientFindByIdDto.setBusinessVol(businessVolumeCategory);
        clientFindByIdDto.setClientRepresentative(clientRepresentativeFullName);
        clientFindByIdDto.setJob(clientRepresentativeJob);
        clientFindByIdDto.setEmail(clientRepresentativeEMail);

        return clientFindByIdDto;
    }

}