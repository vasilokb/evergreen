package aston.lab.loanrequest.service.impl;

import aston.lab.loanrequest.data.repository.LoanStatusRepository;
import aston.lab.loanrequest.dto.LoanStatusDto;
import aston.lab.loanrequest.service.LoanStatusService;
import aston.lab.loanrequest.service.mapper.LoanStatusDtoMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanStatusServiceImpl implements LoanStatusService {

    private final LoanStatusRepository loanStatusRepository;
    private final LoanStatusDtoMapper loanStatusDtoMapper;

    @Override
    public List<LoanStatusDto> getAllStatuses() {
        return loanStatusRepository.findAll().stream()
                .map(loanStatusDtoMapper::toDto)
                .toList();
    }

    @Override
    public Optional<LoanStatusDto> getStatusById(Integer statusId) {
        return loanStatusRepository.findById(statusId).map(loanStatusDtoMapper::toDto);
    }
}
