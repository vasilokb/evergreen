package aston.lab.gatewayserver.controller.scoring;

import aston.lab.gatewayserver.dto.request.scoring.ScoringRequestDto;
import aston.lab.gatewayserver.dto.response.scoring.ScoringResponseDto;
import aston.lab.gatewayserver.service.bki.BkiGatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;

@RestController
@RequestMapping("/api/gateway/bki")
@RequiredArgsConstructor
public class ScoringGatewayController {

    private final BkiGatewayService bkiGatewayService;

    @PostMapping("/credit-history")
    public ResponseEntity<ScoringResponseDto> getCreditHistory(@RequestBody ScoringRequestDto request) throws IOException {
        ScoringResponseDto response = bkiGatewayService.getCreditHistory(request);
        return ResponseEntity.ok(response);
    }

}
