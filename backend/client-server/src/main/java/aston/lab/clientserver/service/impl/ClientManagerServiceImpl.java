package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.repository.ClientRepository;
import aston.lab.clientserver.dto.projection.ManagerClientCount;
import aston.lab.clientserver.dto.request.ManagerIdsRequestDto;
import aston.lab.clientserver.service.ClientManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientManagerServiceImpl implements ClientManagerService {

    private final ClientRepository clientRepository;

    @Override
    public Map<UUID, Long> getManagerClientCount(ManagerIdsRequestDto dto) {
        List<ManagerClientCount> managerClient = clientRepository.findByManagerIdInAndIsActiveTrue(dto.getIdList());
        Map<UUID, Long> result = managerClient.stream()
                .collect(Collectors.toMap(ManagerClientCount::getManager, ManagerClientCount::getClients));
        dto.getIdList().stream()
                .filter(id -> !result.containsKey(id))
                .forEach(id -> result.put(id, 0L));
        return result;
    }

}
