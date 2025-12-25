package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientRepresentativesController;
import aston.lab.clientserver.dto.response.ClientRepresentativeDto;
import aston.lab.clientserver.service.ClientRepresentativeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("api/client/v1.0/")
@RequiredArgsConstructor
public class ClientRepresentativesControllerImpl implements ClientRepresentativesController {

    private final ClientRepresentativeService clientRepresentativeService;

    @Override
    @GetMapping("clients/representative")
    public ResponseEntity<List<ClientRepresentativeDto>> getAllClientRepresentatives() {
        List<ClientRepresentativeDto> representatives = clientRepresentativeService.getAllClientRepresentatives();

        if (representatives.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(List.of());
        }

        return ResponseEntity.ok(representatives);
    }

}
