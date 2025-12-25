package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class AccountMapperTest {

    @Spy
    @InjectMocks
    private AccountMapperImpl accountMapper;


    @Test
    void toAccount_WithNullRequest_ShouldReturnNull() {

        assertNull(accountMapper.toAccount(null));
    }

    @Test
    void toAccountResponseDto_WithNullAccount_ShouldReturnNull() {

        assertNull(accountMapper.toAccountResponseDto(null));
    }

    @Test
    void getMainRole_WithDefaultRole_ShouldReturnMainRoleId() {

        Role mainRole = new Role();
        mainRole.setRoleId(1L);

        AccountRole defaultAccountRole = new AccountRole();
        defaultAccountRole.setDefault(true);
        defaultAccountRole.setRole(mainRole);

        Set<AccountRole> accountRoles = Set.of(defaultAccountRole);

        Long result = accountMapper.getMainRole(accountRoles);
        assertEquals(1L, result);
    }

    @Test
    void getAdditionalRoles_WithEmptyRoles_ShouldReturnEmptyList() {

        var result = accountMapper.getAdditionalRoles(Collections.emptySet());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void updateAccount_WithAllFields_ShouldUpdateAllFields() {

        Account account = Account.builder()
                .login("old@example.com")
                .employeeId(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"))
                .build();

        AccountUpdateRequestDto request = new AccountUpdateRequestDto(
                UUID.fromString("123e4567-e89b-12d3-a456-426614174001"),
                "new@example.com",
                2L,
                List.of(3L, 4L)
        );

        accountMapper.updateAccount(account, request);

        assertEquals("new@example.com", account.getLogin());
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426614174001"), account.getEmployeeId());
    }

}