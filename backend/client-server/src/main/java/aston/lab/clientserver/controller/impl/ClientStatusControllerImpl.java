package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientStatusController;
import aston.lab.clientserver.dto.request.ActivationStatusRequest;
import aston.lab.clientserver.dto.response.ActivationStatusResponse;
import aston.lab.clientserver.service.ClientStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/client/v1.0/")
@RequiredArgsConstructor
public class ClientStatusControllerImpl implements ClientStatusController {

    private final ClientStatusService clientStatusService;

    @Override
    @PatchMapping("clients/activation-status")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ActivationStatusResponse> updateActivationStatus(
            @Valid @RequestBody ActivationStatusRequest request) {
        ActivationStatusResponse response = clientStatusService.updateActivationStatus(request);
        return ResponseEntity.ok(response);
    }

}
