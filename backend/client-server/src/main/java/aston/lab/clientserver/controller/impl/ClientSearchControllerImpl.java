package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientSearchController;
import aston.lab.clientserver.dto.response.ClientSearchResponseDto;
import aston.lab.clientserver.service.ClientSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/client/v1.0/")
@RequiredArgsConstructor
public class ClientSearchControllerImpl implements ClientSearchController {

    private final ClientSearchService clientSearchService;

    @Override
    @GetMapping("clients/search")
    public ResponseEntity<ClientSearchResponseDto> searchClients(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "inn", required = false) String inn,
            @RequestParam(name = "ogrn", required = false) String ogrn
    ) {
        ClientSearchResponseDto response = clientSearchService.searchClients(name, inn, ogrn);
        return ResponseEntity.ok(response);
    }

}
