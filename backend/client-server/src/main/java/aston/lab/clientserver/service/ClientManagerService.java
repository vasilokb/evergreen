package aston.lab.clientserver.service;

import aston.lab.clientserver.dto.request.ManagerIdsRequestDto;
import java.util.Map;
import java.util.UUID;

public interface ClientManagerService {

    Map<UUID, Long> getManagerClientCount(ManagerIdsRequestDto dto);

}
