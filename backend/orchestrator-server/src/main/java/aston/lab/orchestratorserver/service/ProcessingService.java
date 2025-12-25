package aston.lab.orchestratorserver.service;

import aston.lab.orchestratorserver.dto.CreateDealDocumentsDto;
import aston.lab.orchestratorserver.dto.CreateDealDocumentsRequestDto;
import aston.lab.orchestratorserver.dto.GetRequestsFilterRequestDto;
import aston.lab.orchestratorserver.dto.GetRequestsResponseDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.dto.SubRequestAutofillDto;
import aston.lab.orchestratorserver.dto.UpdateStatusRequestDto;
import aston.lab.orchestratorserver.dto.UpdateStatusesDto;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

public interface ProcessingService {

    MessageResponseDto updateLoanRequestStatus(UpdateStatusRequestDto updateStatusRequestDto);

    SubRequestAutofillDto getAutofillData(String requestId);

    ResponseEntity<Void> updateLoanRequestStatuses(UpdateStatusesDto updateStatusesDto);

    CreateDealDocumentsDto createDealDocuments(
            UUID requestId, CreateDealDocumentsRequestDto createDealDocumentsRequestDto);

    GetRequestsResponseDto getRequestsWithFilterAndPagination(
            GetRequestsFilterRequestDto getRequestsFilterRequestDto);
}
