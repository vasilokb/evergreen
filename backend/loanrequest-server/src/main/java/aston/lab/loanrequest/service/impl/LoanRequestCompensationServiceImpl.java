package aston.lab.loanrequest.service.impl;

import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.service.LoanRequestCompensationService;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoanRequestCompensationServiceImpl implements LoanRequestCompensationService {

    private final LoanRequestRepository loanRequestRepository;

    private final SubRequestRepository subRequestRepository;

    @Override
    public MessageResponseDto cancelStatusByOrchestrator(UUID requestId, String oldStatus) {
        Status old = Status.valueOf(oldStatus);
        LoanRequest loanRequest =
                loanRequestRepository.findById(requestId).orElseThrow(NoSuchElementException::new);
        if (loanRequest.getStatus() == Status.REJECTED_BY_BANK_INITIATIVE
                || loanRequest.getStatus() == Status.REJECTED_BY_CLIENT_INITIATIVE) {
            loanRequest.setCloseDate(null);
        }
        loanRequest.setStatus(old);
        loanRequestRepository.save(loanRequest);

        return new MessageResponseDto("Статус заявки успешно изменен");
    }

    @Override
    public MessageResponseDto cancelSubRequestByOrchestrator(UUID subRequestId) {
        subRequestRepository.deleteById(subRequestId);

        return MessageResponseDto.builder()
                .message("Дочерняя заявка успешно отменена")
                .build();
    }
}
