package aston.lab.loanrequest.service.impl;

import aston.lab.loanrequest.data.repository.LoanPurposeRepository;
import aston.lab.loanrequest.dto.PurposeDto;
import aston.lab.loanrequest.service.LoanPurposeService;
import aston.lab.loanrequest.service.mapper.LoanPurposeDtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class LoanPurposeServiceImpl implements LoanPurposeService {

    private final LoanPurposeRepository loanPurposeRepository;
    private final LoanPurposeDtoMapper loanPurposeDtoMapper;

    @Override
    public List<PurposeDto> getAllPurposes() {
        return loanPurposeRepository.findAll().stream()
                .map(loanPurposeDtoMapper::toDto)
                .toList();
    }
}
