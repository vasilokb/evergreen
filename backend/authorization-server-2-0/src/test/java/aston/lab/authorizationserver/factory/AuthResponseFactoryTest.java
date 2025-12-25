package aston.lab.authorizationserver.factory;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.provider.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthResponseFactoryTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthResponseFactory authResponseFactory;

    private UUID employeeId;
    private UUID jti;
    private Account account;
    private Set<AccountRole> accountRoles;

    @BeforeEach
    void setUp() {
        employeeId = UUID.randomUUID();
        jti = UUID.randomUUID();

        Role userRole = Role.builder()
                .roleId(1L)
                .name("ROLE_USER")
                .build();

        Role adminRole = Role.builder()
                .roleId(2L)
                .name("ROLE_ADMIN")
                .build();

        AccountRole userAccountRole = AccountRole.builder()
                .role(userRole)
                .isDefault(true)
                .build();

        AccountRole adminAccountRole = AccountRole.builder()
                .role(adminRole)
                .isDefault(false)
                .build();

        accountRoles = new HashSet<>();
        accountRoles.add(userAccountRole);
        accountRoles.add(adminAccountRole);

        account = Account.builder()
                .id(UUID.randomUUID())
                .employeeId(employeeId)
                .login("test@example.com")
                .accountRoles(accountRoles)
                .build();
    }

    @Test
    @DisplayName("Создание AuthResponseWithTokens с null аккаунтом - должно бросить исключение")
    void generateAuthResponse_WithNullAccount_ShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> authResponseFactory.generateAuthResponse(null, jti));

        verify(jwtTokenProvider, never()).generateAccessToken(anyString(), anyString(), anyString());
        verify(jwtTokenProvider, never()).generateRefreshToken(anyString(), anyString());
    }

    @Test
    @DisplayName("Создание AuthResponseWithTokens с null JTI - должно бросить исключение")
    void generateAuthResponse_WithNullJti_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> authResponseFactory.generateAuthResponse(account, null));

        verify(jwtTokenProvider, never()).generateAccessToken(anyString(), anyString(), anyString());
        verify(jwtTokenProvider, never()).generateRefreshToken(anyString(), anyString());
    }

}
