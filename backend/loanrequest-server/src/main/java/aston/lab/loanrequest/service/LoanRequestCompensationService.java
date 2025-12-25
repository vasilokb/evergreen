package aston.lab.loanrequest.service;

import aston.lab.loanrequest.dto.MessageResponseDto;
import java.util.UUID;

public interface LoanRequestCompensationService {

    MessageResponseDto cancelStatusByOrchestrator(UUID requestId, String oldStatus);

    MessageResponseDto cancelSubRequestByOrchestrator(UUID subRequestId);
}
