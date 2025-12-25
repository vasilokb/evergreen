package aston.lab.loanrequest.controller;

import aston.lab.loanrequest.api.LoanRequestApi;
import aston.lab.loanrequest.dto.ChangeLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.CreateLoanRequest201Response;
import aston.lab.loanrequest.dto.EditRequestDto;
import aston.lab.loanrequest.dto.EditResponseDto;
import aston.lab.loanrequest.dto.LimitStatusPreliminaryApprovedRequestDto;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.LoanRequestInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto;
import aston.lab.loanrequest.dto.LoanRequestMessageInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewRequestDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.dto.RequestStatusRejectedDto;
import aston.lab.loanrequest.dto.SubRequestDto;
import aston.lab.loanrequest.dto.SubRequestsResponseDto;
import aston.lab.loanrequest.dto.UpdateLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.UpdateStatusesRequestDto;
import aston.lab.loanrequest.integration.kafka.KafkaProducerService;
import aston.lab.loanrequest.service.LoanRequestService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/loanrequest-service")
public class LoanRequestController implements LoanRequestApi {

    private final KafkaProducerService kafkaProducerService;
    private final LoanRequestService loanRequestService;

    @Override
    public ResponseEntity<LoanRequestInfoResponseDto> getLoanRequest(@PathVariable UUID requestId) {
        return ResponseEntity.ok(loanRequestService.getLoanRequestInfoById(requestId));
    }

    @Override
    public ResponseEntity<EditResponseDto> editLoanRequest(
            @PathVariable("requestId") UUID requestId, @RequestBody EditRequestDto editRequestDto) {
        return ResponseEntity.ok(loanRequestService.editRequest(requestId, editRequestDto));
    }

    @Override
    public ResponseEntity<LoanRequestUnderReviewResponseDto> sendLoanRequestForReview(
            UUID requestId, LoanRequestUnderReviewRequestDto requestDto) {
        return ResponseEntity.ok(loanRequestService.sendRequestOnReview(requestId, requestDto));
    }

    @Override
    public ResponseEntity<List<LoanRequestLimitResponseDto>> getAllLoanRequestsWithLimits(
            UUID clientId, List<String> status) {
        return ResponseEntity.ok(loanRequestService.getStatusInfo(clientId, status));
    }

    @Override
    public ResponseEntity<CreateLoanRequest201Response> createLoanRequest(
            @Valid @RequestBody LoanRequestDto loanRequestDto) {
        loanRequestService.createLoanRequest(loanRequestDto);

        CreateLoanRequest201Response response = new CreateLoanRequest201Response();
        response.message("Заявка успешно создана");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<Void> changeStatusesForLoanRequests(
            UpdateStatusesRequestDto updateStatuses) {
        loanRequestService.changeLoanRequestStatuses(updateStatuses);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Override
    public ResponseEntity<MessageResponseDto> changeLoanRequestStatus(
            ChangeLoanRequestStatusRequestDto requestDto) {
        return ResponseEntity.ok(loanRequestService.changeLoanRequestStatus(requestDto));
    }

    @Override
    public ResponseEntity<MessageResponseDto> changeRequestStatusToDeleted(UUID requestId) {
        return ResponseEntity.ok(loanRequestService.changeRequestStatusOnDeleted(requestId));
    }

    @Override
    public ResponseEntity<Void> sendKafkaMessage(
            @Valid @RequestBody LimitStatusPreliminaryApprovedRequestDto requestDto) {
        kafkaProducerService.sendKafkaMessage(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<Void> sendRejectedMessage(RequestStatusRejectedDto requestDto) {
        kafkaProducerService.sendRejectedMessage(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<MessageResponseDto> createAndApproveSubRequest(
            SubRequestDto subRequestDto) {
        loanRequestService.createAndApproveSubRequest(subRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MessageResponseDto("Ваша заявка успешно создана"));
    }

    @Override
    public ResponseEntity<MessageResponseDto> updateLoanRequestStatusByOrchestrator(
            UpdateLoanRequestStatusRequestDto dto) {
        return ResponseEntity.ok(loanRequestService.updateStatusByOrchestrator(dto));
    }

    @Override
    public ResponseEntity<List<LoanRequestMessageInfoResponseDto>> getLoanRequestInfoByIds(
            @RequestBody List<UUID> requestIds) {
        List<LoanRequestMessageInfoResponseDto> result = requestIds.stream()
                .map(loanRequestService::getLoanRequestMessageInfoById)
                .toList();
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<SubRequestsResponseDto> getSubRequests(UUID requestId) {
        return ResponseEntity.ok(loanRequestService.getSubRequests(requestId));
    }
}
