package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.AccountRoleRepository;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.request.AccountChangeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.request.RoleChangeRequestDto;
import aston.lab.authorizationserver.dto.response.AccountCreateResponseDto;
import aston.lab.authorizationserver.dto.response.AccountResponseDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;
import aston.lab.authorizationserver.exception.ConflictException;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.generator.PasswordGenerator;
import aston.lab.authorizationserver.mapper.AccountMapper;
import aston.lab.authorizationserver.service.AccountRoleBuilderService;
import aston.lab.authorizationserver.service.AccountRoleUpdateService;
import aston.lab.authorizationserver.service.AuthSourceService;
import aston.lab.authorizationserver.service.PasswordChangeService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {

    @InjectMocks
    private AccountServiceImpl accountService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private AccountRoleRepository accountRoleRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private AuthSourceService authSourceService;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private AccountRoleBuilderService accountRoleBuilderService;

    @Mock
    private PasswordChangeService passwordChangeService;

    @Mock
    private AccountRoleUpdateService accountRoleUpdateService;

    @Mock
    private RevokedTokenServiceImpl tokenRevocationService;

    @Mock
    private HashPasswordGenerator hashPasswordGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    private UUID accountId = UUID.randomUUID();
    private UUID employeeId = UUID.randomUUID();
    private String login = "test@example.com";
    private Account account;
    private AccountUpdateRequestDto accountUpdateRequestDto;
    private AccountResponseDto accountResponseDto;
    private Role role1L, role2L, role3L;
    private List<AccountRole> accountRoles;
    private RoleChangeRequestDto roleChangeRequestDto;
    private AccountChangeStatusRequestDto changeStatusRequestDto;

    @BeforeEach
    public void setUp() {
        accountUpdateRequestDto = new AccountUpdateRequestDto(employeeId, login, 1L,
                List.of(2L));

        role1L = Role.builder().roleId(1L).name("Оператор").isDeleted(false).build();
        role2L = Role.builder().roleId(2L).name("Администратор").isDeleted(false).build();
        role3L = Role.builder().roleId(3L).name("Менеджер").isDeleted(false).build();

        accountRoles = new ArrayList<>() {{
            add(AccountRole.builder().role(role2L)
                    .isDefault(true).build());
            add(AccountRole.builder().role(role3L)
                    .isDefault(false).build());
        }};

        account = Account.builder().id(accountId).status(AccountStatus.ACTIVE).employeeId(employeeId).login(login)
                .accountRoles(new HashSet<>(accountRoles)).build();
        accountResponseDto = new AccountResponseDto(accountId, login, 1L, List.of(2L, 3L), AccountStatus.ACTIVE);
        roleChangeRequestDto = new RoleChangeRequestDto("OPERATOR");
        changeStatusRequestDto = new AccountChangeStatusRequestDto(AccountStatus.INACTIVE);
    }

    @Test
    @DisplayName("Успешное обновление сотрудника")
    public void updateAccount_Successful() {
        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.ofNullable(account));
        when(accountRepository.save(account)).thenReturn(account);
        when(accountMapper.toAccountResponseDto(account)).thenReturn(accountResponseDto);

        AccountResponseDto answer = accountService.updateAccount(accountUpdateRequestDto);

        assertNotNull(answer);
        verify(accountRepository, times(1)).findByEmployeeId(any());
        verify(accountRoleUpdateService, times(1)).updateAccountRole(account, accountUpdateRequestDto);
        verify(accountRepository, times(1)).save(account);
        verify(accountMapper, times(1)).toAccountResponseDto(account);
    }

    @Test
    @DisplayName("Обновление сотрудника ошибка EntityNotFound")
    public void updateAccount_WithException_EntityNotFound() {
        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> accountService.updateAccount(accountUpdateRequestDto));
        verify(accountRepository, times(1)).findByEmployeeId(any());
    }

    @Test
    @DisplayName("Успешное изменение роли")
    public void changeRole_Successful() {
        String role = roleChangeRequestDto.role();

        doNothing().when(accountRoleUpdateService).changeRole(roleChangeRequestDto, employeeId);
        doNothing().when(tokenRevocationService).revokeToken(employeeId);

        accountService.changeRole(roleChangeRequestDto, employeeId);

        verify(accountRoleUpdateService, times(1)).changeRole(roleChangeRequestDto, employeeId);
        verify(tokenRevocationService, times(1)).revokeToken(employeeId);
    }

    @Test
    @DisplayName("Изменение роли с ошибкой")
    public void changeRole_WithThrow() {
        String role = roleChangeRequestDto.role();

        doThrow(new EntityNotFoundException("Отсутствует роль для изменения"))
                .when(accountRoleUpdateService).changeRole(roleChangeRequestDto, employeeId);

        assertThrows(EntityNotFoundException.class, () -> accountService.changeRole(roleChangeRequestDto, employeeId));

        verify(accountRoleUpdateService, times(1)).changeRole(roleChangeRequestDto, employeeId);
        verify(tokenRevocationService, never()).revokeToken(employeeId);
    }

    @Test
    @DisplayName("Успешное изменение статуса")
    void changeStatus_Successful() {
        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(account));

        accountService.changeStatus(employeeId, changeStatusRequestDto);

        verify(accountRepository, times(1)).findByEmployeeId(employeeId);
        verify(accountRepository, times(1)).save(account);
    }

    @Test
    @DisplayName("Изменение статуса с ошибкой аккаунт не найден")
    void changeStatus_With_Exception() {
        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
                accountService.changeStatus(employeeId, changeStatusRequestDto));

        verify(accountRepository, times(1)).findByEmployeeId(employeeId);
        verify(accountRepository, never()).save(account);
    }

    @Test
    @DisplayName("Успешное создание аккаунта только с основной ролью")
    void createAccount_WithOnlyMainRole_Successful() {

        AccountCreateRequestDto requestDto = new AccountCreateRequestDto(
                employeeId, "new@example.com", 1L, null
        );

        Account account = Account.builder().id(accountId).build();
        AccountRole mainRole = AccountRole.builder().role(role1L).isDefault(true).build();

        when(accountRepository.existsByEmployeeId(employeeId)).thenReturn(false);
        when(accountRepository.existsByLogin("new@example.com")).thenReturn(false);
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role1L));
        when(accountMapper.toAccount(requestDto)).thenReturn(account);
        when(passwordGenerator.generate()).thenReturn("generatedPassword");
        when(hashPasswordGenerator.generatePasswordHashSalt("generatedPassword")).thenReturn("hashedPassword");
        when(accountRoleBuilderService.buildMainRole(account, role1L)).thenReturn(mainRole);
        when(accountRepository.save(account)).thenReturn(account);

        AccountCreateResponseDto result = accountService.createAccount(requestDto);

        assertNotNull(result);
        verify(accountRoleBuilderService, never()).buildAdditionalRoles(any(), any());
    }

    @Test
    @DisplayName("Создание аккаунта с пустым списком дополнительных ролей")
    void createAccount_WithEmptyAdditionalRoles_Successful() {
        // Given
        AccountCreateRequestDto requestDto = new AccountCreateRequestDto(
                employeeId, "new@example.com", 1L, Collections.emptyList()
        );

        Account account = Account.builder().id(accountId).build();
        AccountRole mainRole = AccountRole.builder().role(role1L).isDefault(true).build();

        when(accountRepository.existsByEmployeeId(employeeId)).thenReturn(false);
        when(accountRepository.existsByLogin("new@example.com")).thenReturn(false);
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role1L));
        when(accountMapper.toAccount(requestDto)).thenReturn(account);
        when(passwordGenerator.generate()).thenReturn("generatedPassword");
        when(hashPasswordGenerator.generatePasswordHashSalt("generatedPassword")).thenReturn("hashedPassword");
        when(accountRoleBuilderService.buildMainRole(account, role1L)).thenReturn(mainRole);
        when(accountRepository.save(account)).thenReturn(account);

        AccountCreateResponseDto result = accountService.createAccount(requestDto);

        assertNotNull(result);
        verify(accountRoleBuilderService, never()).buildAdditionalRoles(any(), any());
    }

    @Test
    @DisplayName("Создание аккаунта - конфликт по employeeId")
    void createAccount_EmployeeIdConflict_ThrowsException() {

        AccountCreateRequestDto requestDto = new AccountCreateRequestDto(
                employeeId, "new@example.com", 1L, List.of(2L)
        );

        when(accountRepository.existsByEmployeeId(employeeId)).thenReturn(true);

        assertThrows(ConflictException.class, () -> accountService.createAccount(requestDto));
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("Создание аккаунта - конфликт по email")
    void createAccount_EmailConflict_ThrowsException() {

        AccountCreateRequestDto requestDto = new AccountCreateRequestDto(
                employeeId, "existing@example.com", 1L, List.of(2L)
        );

        when(accountRepository.existsByEmployeeId(employeeId)).thenReturn(false);
        when(accountRepository.existsByLogin("existing@example.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> accountService.createAccount(requestDto));
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("Создание аккаунта - роль не найдена")
    void createAccount_RoleNotFound_ThrowsException() {

        AccountCreateRequestDto requestDto = new AccountCreateRequestDto(
                employeeId, "new@example.com", 999L, List.of(2L)
        );

        when(accountRepository.existsByEmployeeId(employeeId)).thenReturn(false);
        when(accountRepository.existsByLogin("new@example.com")).thenReturn(false);
        when(roleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount(requestDto));
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("Успешное изменение пароля сотрудником")
    void changeEmployeePassword_Successful() {

        ChangeEmployeePasswordRequestDto requestDto = new ChangeEmployeePasswordRequestDto(
                "oldPassword", "newPassword"
        );

        doNothing().when(passwordChangeService).changeEmployeePassword(employeeId, requestDto);

        accountService.changeEmployeePassword(employeeId, requestDto);

        verify(passwordChangeService).changeEmployeePassword(employeeId, requestDto);
    }

    @Test
    @DisplayName("Изменение пароля сотрудником - сервис выбрасывает исключение")
    void changeEmployeePassword_ServiceThrowsException() {

        ChangeEmployeePasswordRequestDto requestDto = new ChangeEmployeePasswordRequestDto(
                "oldPassword", "newPassword"
        );

        doThrow(new EntityNotFoundException("Сотрудник не найден"))
                .when(passwordChangeService).changeEmployeePassword(employeeId, requestDto);

        assertThrows(EntityNotFoundException.class,
                () -> accountService.changeEmployeePassword(employeeId, requestDto));
    }

    @Test
    @DisplayName("Успешное изменение пароля администратором")
    void changeEmployeePasswordByAdmin_Successful() {

        ChangeEmployeePasswordByAdminRequestDto requestDto = new ChangeEmployeePasswordByAdminRequestDto(
                "newPassword", "newPassword"
        );
        ChangeEmployeePasswordByAdminResponseDto expectedResponse =
                new ChangeEmployeePasswordByAdminResponseDto(   employeeId,"Новый пароль установлен");

        when(passwordChangeService.changeEmployeePasswordByAdmin(employeeId, requestDto))
                .thenReturn(expectedResponse);

        ChangeEmployeePasswordByAdminResponseDto result =
                accountService.changeEmployeePasswordByAdmin(employeeId, requestDto);

        assertNotNull(result);
        assertEquals(expectedResponse, result);
        verify(passwordChangeService).changeEmployeePasswordByAdmin(employeeId, requestDto);
    }

    @Test
    @DisplayName("Успешное получение аккаунтов по списку employeeIds")
    void getAccountByEmployeeIds_Successful() {

        List<UUID> employeeIds = List.of(employeeId, UUID.randomUUID());
        List<Account> accounts = List.of(account, Account.builder().id(UUID.randomUUID()).build());
        List<AccountResponseDto> expectedDtos = List.of(accountResponseDto, accountResponseDto);

        when(accountRepository.getAccountsByIds(employeeIds)).thenReturn(accounts);
        when(accountMapper.toAccountResponseDto(any(Account.class))).thenReturn(accountResponseDto);


        List<AccountResponseDto> result = accountService.getAccountByEmployeeIds(employeeIds);


        assertNotNull(result);
        assertEquals(2, result.size());
        verify(accountRepository).getAccountsByIds(employeeIds);
        verify(accountMapper, times(2)).toAccountResponseDto(any(Account.class));
    }

    @Test
    @DisplayName("Получение аккаунтов - репозиторий возвращает пустой список")
    void getAccountByEmployeeIds_RepositoryReturnsEmpty() {

        List<UUID> employeeIds = List.of(employeeId);

        when(accountRepository.getAccountsByIds(employeeIds)).thenReturn(Collections.emptyList());

        List<AccountResponseDto> result = accountService.getAccountByEmployeeIds(employeeIds);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(accountMapper, never()).toAccountResponseDto(any());
    }

}
