package aston.lab.limitserver.controller;

import aston.lab.limitserver.api.LimitAdminApi;
import aston.lab.limitserver.dto.LimitResponseDto;
import aston.lab.limitserver.service.LimitServerAdminService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LimitServerAdminController implements LimitAdminApi {

    private final LimitServerAdminService limitServerService;

    @Override
    public ResponseEntity<LimitResponseDto> getLimitByLoanRequestId(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(limitServerService.getLimitInfoById(id));
    }

    @Override
    public ResponseEntity<List<LimitResponseDto>> getAllLimitInfo() {
        return ResponseEntity.ok(limitServerService.getAllLimitInfo());
    }

    @Override
    public ResponseEntity<LimitResponseDto> deleteLimitByLoanRequestId(
            @PathVariable("id") UUID id) {
        return ResponseEntity.ok(limitServerService.deleteLimitInfoById(id));
    }
}
