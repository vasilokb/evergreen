package aston.lab.currentaccount.integration.client.service.impl;

import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;
import aston.lab.currentaccount.integration.client.feign.ClientServiceClient;
import aston.lab.currentaccount.integration.client.service.ClientService;
import aston.lab.currentaccount.service.validator.ValidationService;
import aston.lab.currentaccount.util.MessageUtils;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientServiceClient clientServiceClient;
    private final ValidationService validator;
    private final MessageUtils messageUtils;

    @Override
    @CircuitBreaker(name = "clientServer", fallbackMethod = "fallbackGetClientById")
    public ClientInfoDto getClientInfo(UUID clientId) {
        validator.requireNotNullIllegalArgument(clientId, messageUtils.getMessage("error.bad.request", clientId));
            return clientServiceClient.getClientById(clientId);
    }

    // TODO: удалить после реализации client-server EP 3.6
    ClientInfoDto fallbackGetClientById(UUID clientId, Throwable t) {
        return ClientInfoDto.builder()
                .nameClient("Заглушка TODO удалить после реализации EP 3.6")
                .innClient("234567890")
                .ogrnClient("1234567890")
                .build();
    }
}
