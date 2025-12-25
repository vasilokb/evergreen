package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientUpdateController;
import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientUpdateResponse;
import aston.lab.clientserver.service.ClientUpdateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("api/client/v1.0/")
@RequiredArgsConstructor
public class ClientUpdateControllerImpl implements ClientUpdateController {

    public static final String UPDATE_SUCCESS_MESSAGE = "Клиент успешно изменен";

    private final ClientUpdateService clientUpdateService;

    @Override
    @PatchMapping("clients/{clientId}")
    public ResponseEntity<ClientUpdateResponse> updateClient(@PathVariable UUID clientId,
                                                             @Valid @RequestBody ClientRequestDto clientRequestDto) {
        log.info("Получен запрос на обновление для client ID: {}", clientId);

        clientUpdateService.updateClient(clientId, clientRequestDto);
        log.info("Клиент успешно изменен для client ID: {}", clientId);

        return new ResponseEntity<>(new ClientUpdateResponse(UPDATE_SUCCESS_MESSAGE), HttpStatus.OK);
    }

}
