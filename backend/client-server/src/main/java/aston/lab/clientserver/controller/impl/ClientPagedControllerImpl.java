package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientPagedController;
import aston.lab.clientserver.dto.request.ClientPageRequestDto;
import aston.lab.clientserver.dto.response.ClientPagedResponseDto;
import aston.lab.clientserver.service.ClientPagedService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("api/client/v1.0")
@RequiredArgsConstructor
@Validated
public class ClientPagedControllerImpl implements ClientPagedController {

    private final ClientPagedService clientPagedService;

    @Override
    @GetMapping("/clients/list")
    public ResponseEntity<ClientPagedResponseDto> getClientsData(@Valid ClientPageRequestDto requestDto) {
        log.info("Получен запрос на получение списка клиентов: {}", requestDto);
        return ResponseEntity.ok(clientPagedService.getClients(requestDto));
    }

}
