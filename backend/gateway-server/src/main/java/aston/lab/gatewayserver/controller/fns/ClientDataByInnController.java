package aston.lab.gatewayserver.controller.fns;

import aston.lab.gatewayserver.dto.response.fns.ClientDataByInnResponseDto;
import aston.lab.gatewayserver.service.fns.ClientDataByInnService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gateway/egr")
@RequiredArgsConstructor
public class ClientDataByInnController {

    private final ClientDataByInnService  clientDataByInnService;

    @GetMapping
    public ResponseEntity<ClientDataByInnResponseDto> getClientDataByInn(@RequestParam String req) {
        return ResponseEntity.ok(clientDataByInnService.getClientDataByInn(req));
    }

}
