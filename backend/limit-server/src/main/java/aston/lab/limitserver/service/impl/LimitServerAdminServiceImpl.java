package aston.lab.limitserver.service.impl;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.LimitResponseDto;
import aston.lab.limitserver.exception.LimitNotFoundException;
import aston.lab.limitserver.service.LimitServerAdminService;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@AllArgsConstructor
public class LimitServerAdminServiceImpl implements LimitServerAdminService {

    private final LoanLimitRepository loanLimitRepository;
    private final LoanLimitDtoMapper loanLimitDtoMapper;

    @Override
    @Transactional(readOnly = true)
    public LimitResponseDto getLimitInfoById(UUID id) {
        return loanLimitDtoMapper.toLimitResponseDto(loanLimitRepository
                .findByLoanRequestId(id)
                .orElseThrow(() -> new LimitNotFoundException("Лимит не найден")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LimitResponseDto> getAllLimitInfo() {
        List<LimitResponseDto> list = new ArrayList<>();
        for (LoanLimit loanLimit : loanLimitRepository.findAll()) {
            list.add(loanLimitDtoMapper.toLimitResponseDto(loanLimit));
        }
        return list;
    }

    @Override
    public LimitResponseDto deleteLimitInfoById(UUID id) {
        LoanLimit loanLimit = loanLimitRepository
                .findByLoanRequestId(id)
                .orElseThrow(() -> new LimitNotFoundException("Лимит не найден"));
        loanLimitRepository.delete(loanLimit);
        return loanLimitDtoMapper.toLimitResponseDto(loanLimit);
    }
}
