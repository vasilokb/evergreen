package aston.lab.orchestratorserver.controller;

import aston.lab.orchestratorserver.api.ProcessingApi;
import aston.lab.orchestratorserver.dto.CreateDealDocumentsDto;
import aston.lab.orchestratorserver.dto.CreateDealDocumentsRequestDto;
import aston.lab.orchestratorserver.dto.GetRequestsFilterRequestDto;
import aston.lab.orchestratorserver.dto.GetRequestsResponseDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.dto.SubRequestAutofillDto;
import aston.lab.orchestratorserver.dto.UpdateStatusRequestDto;
import aston.lab.orchestratorserver.dto.UpdateStatusesDto;
import aston.lab.orchestratorserver.service.ProcessingService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/orchestrator")
@Slf4j
public class ProcessingController implements ProcessingApi {

    private final ProcessingService processingService;

    @Override
    public ResponseEntity<MessageResponseDto> updateStatus(
            UpdateStatusRequestDto updateStatusRequestDto) {
        return ResponseEntity.ok(processingService.updateLoanRequestStatus(updateStatusRequestDto));
    }

    @Override
    public ResponseEntity<SubRequestAutofillDto> getSubrequestAutofillData(
            @PathVariable String requestId) {
        return ResponseEntity.ok(processingService.getAutofillData(requestId));
    }

    @Override
    public ResponseEntity<Void> updateStatuses(
            @Valid @RequestBody UpdateStatusesDto updateStatusesDto) {
        log.info(
                "Получен запрос на изменение статусов для {} заявок на статус: {}",
                updateStatusesDto.getLoanRequestId().size(),
                updateStatusesDto.getStatus());

        return processingService.updateLoanRequestStatuses(updateStatusesDto);
    }

    @Override
    public ResponseEntity<CreateDealDocumentsDto> createDealDocuments(
            @RequestHeader UUID requestId,
            @RequestBody CreateDealDocumentsRequestDto createDealDocumentsRequestDto) {

        return ResponseEntity.ok(
                processingService.createDealDocuments(requestId, createDealDocumentsRequestDto));
    }

    @Override
    public ResponseEntity<GetRequestsResponseDto> getRequestsWithFilterAndPagination(
            GetRequestsFilterRequestDto getRequestsFilterRequestDto) {
        return ResponseEntity.ok(
                processingService.getRequestsWithFilterAndPagination(getRequestsFilterRequestDto));
    }
}
