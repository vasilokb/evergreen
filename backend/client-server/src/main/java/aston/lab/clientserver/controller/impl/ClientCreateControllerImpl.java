package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientCreateController;
import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientResponseDto;
import aston.lab.clientserver.service.ClientCreateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("api/client/v1.0/")
@RequiredArgsConstructor
public class ClientCreateControllerImpl implements ClientCreateController {

    private final ClientCreateService clientCreateService;

    @Override
    @PostMapping("clients")
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponseDto createClient(@RequestBody @Valid ClientRequestDto clientRequestDto,
                                          @RequestHeader("X-User-Id") @UUID String requestEmployeeId) {
        log.info("Создание клиента {}", clientRequestDto);
        return clientCreateService.saveClient(clientRequestDto, requestEmployeeId);
    }

}
