package aston.lab.loanrequest.service;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.dto.ChangeLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.ClientIdDto;
import aston.lab.loanrequest.dto.ClientLimitResponseDto;
import aston.lab.loanrequest.dto.ClientResponseDto;
import aston.lab.loanrequest.dto.EditRequestDto;
import aston.lab.loanrequest.dto.EditResponseDto;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.LoanRequestInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto;
import aston.lab.loanrequest.dto.LoanRequestMessageInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewRequestDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.dto.SubRequestDto;
import aston.lab.loanrequest.dto.SubRequestIdDto;
import aston.lab.loanrequest.dto.SubRequestsResponseDto;
import aston.lab.loanrequest.dto.UpdateLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.UpdateStatusesRequestDto;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface LoanRequestService {

    LoanRequestInfoResponseDto getLoanRequestInfoById(UUID requestId);

    ClientResponseDto getClientById(UUID clientId);

    LoanRequest findLoanRequest(UUID requestId);

    EditResponseDto editRequest(UUID requestId, EditRequestDto editRequestDto);

    LoanRequestUnderReviewResponseDto sendRequestOnReview(
            UUID requestId, LoanRequestUnderReviewRequestDto dto);

    List<LoanRequestLimitResponseDto> getStatusInfo(UUID clientId, List<String> statuses);

    ClientLimitResponseDto getClientAndLimitById(UUID requestId);

    LoanRequest createLoanRequest(LoanRequestDto loanRequestDto);

    void changeLoanRequestStatuses(UpdateStatusesRequestDto updateStatusesRequestDto);

    MessageResponseDto changeLoanRequestStatus(ChangeLoanRequestStatusRequestDto dto);

    byte[] getDocument(UUID requestId) throws IOException;

    MessageResponseDto changeRequestStatusOnDeleted(UUID requestId);

    void createAndApproveSubRequest(SubRequestDto subRequestDto);

    MessageResponseDto updateStatusByOrchestrator(UpdateLoanRequestStatusRequestDto dto);

    LoanRequestMessageInfoResponseDto getLoanRequestMessageInfoById(UUID requestId);

    ClientIdDto getClientIdBySubRequestId(SubRequestIdDto subRequestIdDto);

    SubRequestsResponseDto getSubRequests(UUID requestId);
}
