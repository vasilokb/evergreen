package aston.lab.currentaccount.controller;

import aston.lab.currentaccount.api.CurrentAccountStatementApi;
import aston.lab.currentaccount.service.statement.StatementResponse;
import aston.lab.currentaccount.service.statement.StatementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/currentaccount-service")
public class CurrentAccountStatementController implements CurrentAccountStatementApi {

    private final StatementService statementService;

    @Override
    public ResponseEntity<Resource> getAccountStatement(
            @PathVariable("account_number") String accountNumber,
            @RequestParam LocalDate dateFrom,
            @RequestParam LocalDate dateTo,
            @RequestHeader(value = "Accept", required = false) String acceptHeader) {

        StatementResponse response = statementService.generateStatement(
                accountNumber,
                dateFrom,
                dateTo,
                acceptHeader);

        return ResponseEntity.ok()
                .contentType(response.getContentType())
                .header("Content-Disposition", response.getContentDisposition())
                .body(response.getResource());
    }

}
