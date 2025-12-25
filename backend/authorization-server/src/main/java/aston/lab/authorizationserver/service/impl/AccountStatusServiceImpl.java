package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.repository.AccountStatusRepository;
import aston.lab.authorizationserver.dto.response.AccountStatusesDto;
import aston.lab.authorizationserver.mapper.EmployeeMapper;
import aston.lab.authorizationserver.service.AccountStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountStatusServiceImpl implements AccountStatusService {

    private final AccountStatusRepository accountStatusRepository;
    private final EmployeeMapper employeeMapper;


    @Override
    public AccountStatusesDto getAllStatuses() {

        return new AccountStatusesDto(employeeMapper.toAccountStatusDtoList(
                accountStatusRepository.findAllByIsDeletedFalse()));
    }

}