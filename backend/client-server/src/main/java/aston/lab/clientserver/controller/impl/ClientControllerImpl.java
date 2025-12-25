package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientController;
import aston.lab.clientserver.dto.response.ClientFindByIdDto;
import aston.lab.clientserver.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/client/v1.0/")
@RequiredArgsConstructor
public class ClientControllerImpl implements ClientController {

    private final ClientService clientService;

    @Override
    @GetMapping("clients/{id}")
    public ResponseEntity<?> findClientById(@PathVariable String id) {
        ClientFindByIdDto client = clientService.findClientById(id);
        return ResponseEntity.status(HttpStatus.OK).body(client);
    }

}