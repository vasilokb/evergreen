package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.dto.response.AccountResponseDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;

public class AccountMapperTest {

    private final AccountMapper accountMapper = new AccountMapperImpl();

    @Test
    void toAccountResponseDtoTest() {
        UUID accountId = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();
        AccountDto accountDto = AccountDto.builder().accountId(accountId).additionalRoles(List.of(2L, 1L))
                .email("ivan@example.ru").status(AccountStatus.ACTIVE).roleId(3L).build();

        AccountResponseDto accountResponseDto = accountMapper.toAccountResponseDto(accountDto, employeeId);

        Assertions.assertEquals(employeeId, accountResponseDto.getEmployeeId());
        Assertions.assertEquals(AccountStatus.ACTIVE, accountResponseDto.getStatus());
    }

    @Test
    void updateAccountResponseDto() {
        UUID employeeId = UUID.randomUUID();
        AccountResponseDto accountResponseDto = AccountResponseDto.builder().employeeId(employeeId).additionalRoles(List.of(2L, 1L))
                .email("ivan@example.ru").status(AccountStatus.ACTIVE).roleId(3L).build();
        EmployeeUpdateRequestDto.RoleData roleData = EmployeeUpdateRequestDto.RoleData.builder().mainRole(2L)
                .email("alex@example.ru").build();

        accountMapper.updateAccountResponseDto(accountResponseDto, roleData, employeeId, AccountStatus.ACTIVE);

        Assertions.assertEquals(roleData.getEmail(), accountResponseDto.getEmail());
        Assertions.assertEquals(roleData.getMainRole(), accountResponseDto.getRoleId());
    }

}
