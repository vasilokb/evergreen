package aston.lab.loanrequest.service.impl;

import aston.lab.loanrequest.data.repository.LoanPledgeRepository;
import aston.lab.loanrequest.dto.PledgeDto;
import aston.lab.loanrequest.service.LoanPledgeService;
import aston.lab.loanrequest.service.mapper.LoanPledgeDtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PledgeServiceImpl implements LoanPledgeService {

    private final LoanPledgeRepository loanPledgeRepository;
    private final LoanPledgeDtoMapper loanpledgeDtoMapper;

    @Override
    public List<PledgeDto> getAllPledges() {
        return loanPledgeRepository.findAll().stream()
                .map(loanpledgeDtoMapper::toDto)
                .toList();
    }
}
