package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.dto.request.AccountChangeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.request.RoleChangeRequestDto;
import aston.lab.authorizationserver.dto.response.AccountCreateResponseDto;
import aston.lab.authorizationserver.dto.response.AccountResponseDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;

import java.util.List;
import java.util.UUID;

public interface AccountService {

    AccountCreateResponseDto createAccount(AccountCreateRequestDto accountCreateRequestDto);

    void changeEmployeePassword(UUID employeeId, ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto);

    ChangeEmployeePasswordByAdminResponseDto changeEmployeePasswordByAdmin(
            UUID employeeId,
            ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto);

    List<AccountResponseDto> getAccountByEmployeeIds(List<UUID> employeeIds);

    AccountResponseDto updateAccount(AccountUpdateRequestDto requestDto);

    void changeRole(RoleChangeRequestDto requestDto, UUID employeeId);

    void changeStatus(UUID employeeId, AccountChangeStatusRequestDto changeStatusRequestDto);

}
