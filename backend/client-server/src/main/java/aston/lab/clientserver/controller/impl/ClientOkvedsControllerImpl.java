package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientOkvedsController;
import aston.lab.clientserver.dto.response.ClientOkvedDTO;
import aston.lab.clientserver.service.ClientOkvedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("api/client/v1.0/clients/okveds")
@RequiredArgsConstructor
public class ClientOkvedsControllerImpl implements ClientOkvedsController {

    private final ClientOkvedService clientOkvedService;

    @Override
    @GetMapping
    public ResponseEntity<List<ClientOkvedDTO>> findAll() {
        List<ClientOkvedDTO> list = clientOkvedService.getAllClientOkveds();
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

}
