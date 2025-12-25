package aston.lab.loanrequest.service;

import aston.lab.loanrequest.dto.LoanStatusDto;
import java.util.List;
import java.util.Optional;

public interface LoanStatusService {

    List<LoanStatusDto> getAllStatuses();

    Optional<LoanStatusDto> getStatusById(Integer statusId);
}
