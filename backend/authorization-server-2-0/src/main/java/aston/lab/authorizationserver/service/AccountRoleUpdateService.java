package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.request.RoleChangeRequestDto;

import java.util.UUID;

public interface AccountRoleUpdateService {

    void changeRole(RoleChangeRequestDto requestDto, UUID employeeId);

    void updateAccountRole(Account account, AccountUpdateRequestDto requestDto);

}
