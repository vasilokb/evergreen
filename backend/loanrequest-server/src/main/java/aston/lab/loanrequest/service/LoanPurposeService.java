package aston.lab.loanrequest.service;

import aston.lab.loanrequest.dto.PurposeDto;
import java.util.List;

public interface LoanPurposeService {

    List<PurposeDto> getAllPurposes();
}
