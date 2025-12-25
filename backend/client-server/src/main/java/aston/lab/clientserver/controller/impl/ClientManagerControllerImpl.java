package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.ClientManagerController;
import aston.lab.clientserver.dto.request.ManagerIdsRequestDto;
import aston.lab.clientserver.service.ClientManagerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("api/client/v1.0/")
@RequiredArgsConstructor
public class ClientManagerControllerImpl implements ClientManagerController {

    private final ClientManagerService clientService;

    @Override
    @GetMapping("assignManager")
    public ResponseEntity<Map<UUID, Long>> getManagersId(@RequestParam List<UUID> idList) {
        ManagerIdsRequestDto dto = new ManagerIdsRequestDto(idList);
        var result = clientService.getManagerClientCount(dto);
        return ResponseEntity.ok(result);
    }

}
