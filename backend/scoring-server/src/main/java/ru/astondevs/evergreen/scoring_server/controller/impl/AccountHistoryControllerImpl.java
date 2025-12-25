package ru.astondevs.evergreen.scoring_server.controller.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.AccountHistoryController;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.service.AccountHistoryService;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/scoring/v1.0")
public class AccountHistoryControllerImpl implements AccountHistoryController {

    private final AccountHistoryService accountHistoryService;

    @Override
    @GetMapping("accountHistory/{clientId}")
    public ResponseEntity<AccountHistoryResponseDto> getAccountHistory(@PathVariable UUID clientId) {

        return ResponseEntity.ok(accountHistoryService.getAccountHistory(clientId));
    }

}
