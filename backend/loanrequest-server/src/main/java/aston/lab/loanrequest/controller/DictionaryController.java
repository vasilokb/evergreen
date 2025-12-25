package aston.lab.loanrequest.controller;

import aston.lab.loanrequest.api.DictionaryApi;
import aston.lab.loanrequest.dto.LoanStatusDto;
import aston.lab.loanrequest.dto.PledgeDto;
import aston.lab.loanrequest.dto.PurposeDto;
import aston.lab.loanrequest.service.LoanPledgeService;
import aston.lab.loanrequest.service.LoanPurposeService;
import aston.lab.loanrequest.service.LoanStatusService;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/loanrequest-service")
public class DictionaryController implements DictionaryApi {

    private final LoanStatusService loanStatusService;
    private final LoanPurposeService loanPurposeService;
    private final LoanPledgeService loanPledgeService;

    @Override
    public ResponseEntity<List<LoanStatusDto>> getStatuses(
            @RequestParam(required = false) String statusId) {
        List<LoanStatusDto> statuses = statusId != null
                ? loanStatusService
                        .getStatusById(Integer.parseInt(statusId))
                        .map(List::of)
                        .orElseGet(Collections::emptyList)
                : loanStatusService.getAllStatuses();

        return ResponseEntity.ok(statuses);
    }

    @Override
    public ResponseEntity<List<PledgeDto>> getPledge() {
        return ResponseEntity.ok(loanPledgeService.getAllPledges());
    }

    @Override
    public ResponseEntity<List<PurposeDto>> getPurposes() {
        return ResponseEntity.ok(loanPurposeService.getAllPurposes());
    }
}
