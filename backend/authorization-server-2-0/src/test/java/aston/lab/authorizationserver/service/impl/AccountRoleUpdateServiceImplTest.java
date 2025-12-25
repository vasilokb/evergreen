package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.AccountRoleRepository;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.request.RoleChangeRequestDto;
import aston.lab.authorizationserver.exception.AccountNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountRoleUpdateServiceImplTest {

    @Mock
    private AccountRoleRepository accountRoleRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private AccountRoleUpdateServiceImpl accountRoleUpdateService;

    private UUID accountId;
    private UUID employeeId;
    private Account account;
    private RoleChangeRequestDto roleChangeRequestDto;
    private AccountUpdateRequestDto accountUpdateRequestDto;
    private Role role1, role2, role3;
    private AccountRole accountRole1, accountRole2, accountRole3;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        employeeId = UUID.randomUUID();

        account = Account.builder()
                .id(accountId)
                .employeeId(employeeId)
                .login("test@example.com")
                .accountRoles(new HashSet<>())
                .build();

        role1 = Role.builder().roleId(1L).name("OPERATOR").build();
        role2 = Role.builder().roleId(2L).name("ADMIN").build();
        role3 = Role.builder().roleId(3L).name("MANAGER").build();

        accountRole1 = AccountRole.builder()
                .id(new AccountRoleId(accountId, 1L))
                .account(account)
                .role(role1)
                .isDefault(true)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        accountRole2 = AccountRole.builder()
                .id(new AccountRoleId(accountId, 2L))
                .account(account)
                .role(role2)
                .isDefault(false)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        accountRole3 = AccountRole.builder()
                .id(new AccountRoleId(accountId, 3L))
                .account(account)
                .role(role3)
                .isDefault(false)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        roleChangeRequestDto = new RoleChangeRequestDto("ADMIN");
        accountUpdateRequestDto = new AccountUpdateRequestDto(employeeId, "test@example.com", 1L, List.of(2L, 3L));
    }

    @Test
    @DisplayName("Успешное изменение роли - установка новой роли по умолчанию")
    void changeRole_ShouldUpdateDefaultRoleSuccessfully() {

        List<AccountRole> existingAccountRoles = List.of(accountRole1, accountRole2, accountRole3);

        when(accountRoleRepository.existsByAccount_EmployeeIdAndRole_Name(employeeId, "ADMIN"))
                .thenReturn(true);
        when(accountRoleRepository.findByAccount_EmployeeId(employeeId))
                .thenReturn(existingAccountRoles);

        accountRoleUpdateService.changeRole(roleChangeRequestDto, employeeId);

        verify(accountRoleRepository).save(accountRole1);
        assertFalse(accountRole1.isDefault());

        verify(accountRoleRepository).save(accountRole2);
        assertTrue(accountRole2.isDefault());

        verify(accountRoleRepository).save(accountRole3);
        assertFalse(accountRole3.isDefault());

        verify(accountRoleRepository, times(3)).save(any(AccountRole.class));
    }

    @Test
    @DisplayName("Изменение роли - роль не найдена, должно бросить исключение")
    void changeRole_WhenRoleNotFound_ShouldThrowException() {

        when(accountRoleRepository.existsByAccount_EmployeeIdAndRole_Name(employeeId, "ADMIN"))
                .thenReturn(false);

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> accountRoleUpdateService.changeRole(roleChangeRequestDto, employeeId));

        assertEquals("Отсутствует роль для изменения", exception.getMessage());
        verify(accountRoleRepository, never()).findByAccount_EmployeeId(any());
        verify(accountRoleRepository, never()).save(any(AccountRole.class));
    }

    @Test
    @DisplayName("Изменение роли с null DTO - должно бросить исключение")
    void changeRole_WithNullDto_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> accountRoleUpdateService.changeRole(null, employeeId));
    }

    @Test
    @DisplayName("Успешное обновление ролей аккаунта - создание новых ролей")
    void updateAccountRole_ShouldCreateNewRolesSuccessfully() {

        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 1L))
                .thenReturn(Optional.empty());
        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 2L))
                .thenReturn(Optional.empty());
        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 3L))
                .thenReturn(Optional.empty());

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role1));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role2));
        when(roleRepository.findById(3L)).thenReturn(Optional.of(role3));

        account.getAccountRoles().add(accountRole1);
        account.getAccountRoles().add(accountRole2);

        accountRoleUpdateService.updateAccountRole(account, accountUpdateRequestDto);

        assertEquals(3, account.getAccountRoles().size());

        Optional<AccountRole> mainRole = account.getAccountRoles().stream()
                .filter(AccountRole::isDefault)
                .findFirst();
        assertTrue(mainRole.isPresent());
        assertEquals(1L, mainRole.get().getId().getRoleId());

        verify(accountRoleRepository, times(3)).findById_AccountIdAndId_RoleId(any(), anyLong());
        verify(roleRepository, times(3)).findById(anyLong());
    }

    @Test
    @DisplayName("Обновление ролей аккаунта - обновление существующих ролей")
    void updateAccountRole_ShouldUpdateExistingRolesSuccessfully() {

        AccountRole existingRole1 = AccountRole.builder()
                .id(new AccountRoleId(accountId, 1L))
                .account(account)
                .role(role1)
                .isDefault(false)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        AccountRole existingRole2 = AccountRole.builder()
                .id(new AccountRoleId(accountId, 2L))
                .account(account)
                .role(role2)
                .isDefault(true)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 1L))
                .thenReturn(Optional.of(existingRole1));
        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 2L))
                .thenReturn(Optional.of(existingRole2));
        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 3L))
                .thenReturn(Optional.empty());

        when(roleRepository.findById(3L)).thenReturn(Optional.of(role3));

        accountRoleUpdateService.updateAccountRole(account, accountUpdateRequestDto);

        assertTrue(existingRole1.isDefault());
        assertFalse(existingRole2.isDefault());

        assertEquals(3, account.getAccountRoles().size());

        verify(accountRoleRepository, times(3)).findById_AccountIdAndId_RoleId(any(), anyLong());
        verify(roleRepository, times(1)).findById(3L);
    }
    
    @Test
    @DisplayName("Обновление ролей аккаунта - пустой список дополнительных ролей")
    void updateAccountRole_WithEmptyAdditionalRoles_ShouldWorkCorrectly() {

        AccountUpdateRequestDto requestWithEmptyAdditionalRoles = new AccountUpdateRequestDto(
                employeeId, "test@example.com", 1L, List.of()
        );

        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 1L))
                .thenReturn(Optional.empty());
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role1));

        accountRoleUpdateService.updateAccountRole(account, requestWithEmptyAdditionalRoles);

        assertEquals(1, account.getAccountRoles().size());

        AccountRole mainRole = account.getAccountRoles().iterator().next();
        assertTrue(mainRole.isDefault());
        assertEquals(1L, mainRole.getId().getRoleId());

        verify(accountRoleRepository).findById_AccountIdAndId_RoleId(accountId, 1L);
        verify(roleRepository).findById(1L);
        verify(accountRoleRepository, never()).findById_AccountIdAndId_RoleId(accountId, 2L);
        verify(accountRoleRepository, never()).findById_AccountIdAndId_RoleId(accountId, 3L);
    }

    @Test
    @DisplayName("Обновление ролей аккаунта с null аккаунтом - должно бросить исключение")
    void updateAccountRole_WithNullAccount_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> accountRoleUpdateService.updateAccountRole(null, accountUpdateRequestDto));
    }

    @Test
    @DisplayName("Обновление ролей аккаунта с null DTO - должно бросить исключение")
    void updateAccountRole_WithNullDto_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> accountRoleUpdateService.updateAccountRole(account, null));
    }

    @Test
    @DisplayName("Обновление ролей аккаунта - проверка очистки старых ролей")
    void updateAccountRole_ShouldClearOldRolesAndAddNewOnes() {

        AccountRole oldRole = AccountRole.builder()
                .id(new AccountRoleId(accountId, 99L))
                .account(account)
                .role(Role.builder().roleId(99L).name("OLD_ROLE").build())
                .isDefault(true)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        account.getAccountRoles().add(oldRole);

        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 1L))
                .thenReturn(Optional.empty());
        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 2L))
                .thenReturn(Optional.empty());
        when(accountRoleRepository.findById_AccountIdAndId_RoleId(accountId, 3L))
                .thenReturn(Optional.empty());

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role1));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role2));
        when(roleRepository.findById(3L)).thenReturn(Optional.of(role3));

        accountRoleUpdateService.updateAccountRole(account, accountUpdateRequestDto);

        assertEquals(3, account.getAccountRoles().size());
        boolean oldRoleExists = account.getAccountRoles().stream()
                .anyMatch(role -> role.getId().getRoleId() == 99L);
        assertFalse(oldRoleExists);

        Set<Long> roleIds = account.getAccountRoles().stream()
                .map(role -> role.getId().getRoleId())
                .collect(Collectors.toSet());
        assertTrue(roleIds.contains(1L));
        assertTrue(roleIds.contains(2L));
        assertTrue(roleIds.contains(3L));
        assertFalse(roleIds.contains(99L));
    }

}