package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import aston.lab.authorizationserver.data.model.OldPassword;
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
import aston.lab.authorizationserver.exception.PasswordUsedEarlierException;
import aston.lab.authorizationserver.factory.NotificationMessageFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.generator.PasswordGenerator;
import aston.lab.authorizationserver.mapper.AccountMapper;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.service.AccountRoleBuilderService;
import aston.lab.authorizationserver.service.AccountRoleUpdateService;
import aston.lab.authorizationserver.service.AccountService;
import aston.lab.authorizationserver.service.AuthSourceService;
import aston.lab.authorizationserver.service.PasswordChangeService;
import aston.lab.authorizationserver.service.RevokedTokenService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final RoleRepository roleRepository;
    private final AccountRoleBuilderService accountRoleBuilderService;
    private final PasswordChangeService passwordChangeService;
    private final AccountRoleUpdateService accountRoleUpdateService;
    private final RevokedTokenService revokedTokenService;
    private final HashPasswordGenerator hashPasswordGenerator;
    private final PasswordGenerator passwordGenerator;

    @Override
    @Transactional
    public AccountCreateResponseDto createAccount(AccountCreateRequestDto accountCreateRequestDto) {
        if (
                accountRepository.existsByEmployeeId(accountCreateRequestDto.employeeId()) ||
                        accountRepository.existsByLogin(accountCreateRequestDto.email())
        ) {
            throw new ConflictException("Такой аккаунт уже существует");
        }

        Role mainRoleEntity = roleRepository.findById(accountCreateRequestDto.roleId())
                .orElseThrow(() -> new IllegalArgumentException("Роль с таким id не найдена"));

        Account account = accountMapper.toAccount(accountCreateRequestDto);
        String password = passwordGenerator.generate();
        String hashPassword = hashPasswordGenerator.generatePasswordHashSalt(password);
        account.setPassword(hashPassword);

        AccountRole mainRole = accountRoleBuilderService.buildMainRole(account, mainRoleEntity);

        Set<AccountRole> allRoles = new HashSet<>();
        allRoles.add(mainRole);

        List<Long> roles = Optional.ofNullable(accountCreateRequestDto.additionalRoles())
                .orElse(Collections.emptyList());

        if (!roles.isEmpty()) {
            List<AccountRole> additionalRoles = accountRoleBuilderService.buildAdditionalRoles(account, accountCreateRequestDto);
            allRoles.addAll(additionalRoles);
        }

        account.setAccountRoles(allRoles);

        return new AccountCreateResponseDto(accountRepository.save(account).getId());
    }

    @Override
    public void changeEmployeePassword(UUID employeeId,
                                       ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto) {
        passwordChangeService.changeEmployeePassword(employeeId, changeEmployeePasswordRequestDto);
    }

    @Override
    public ChangeEmployeePasswordByAdminResponseDto changeEmployeePasswordByAdmin(
            UUID employeeId,
            ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto) {
        return passwordChangeService.changeEmployeePasswordByAdmin(employeeId, changeEmployeePasswordByAdminRequestDto);
    }

    @Override
    public List<AccountResponseDto> getAccountByEmployeeIds(List<UUID> employeeIds) {
        List<Account> accounts = accountRepository.getAccountsByIds(employeeIds);
        return accounts.stream()
                .map(accountMapper::toAccountResponseDto)
                .toList();
    }

    @Override
    public AccountResponseDto updateAccount(AccountUpdateRequestDto requestDto) {
        Account account = accountRepository.findByEmployeeId(requestDto.employeeId())
                .orElseThrow(() -> new EntityNotFoundException("Аккаунт не найден"));

        accountMapper.updateAccount(account, requestDto);

        if (requestDto.roleId() != null ||
                (requestDto.additionalRoles() != null && !requestDto.additionalRoles().isEmpty())) {
            accountRoleUpdateService.updateAccountRole(account, requestDto);
        }

        Account updatedAccount = accountRepository.save(account);
        return accountMapper.toAccountResponseDto(updatedAccount);
    }

    @Override
    public void changeRole(RoleChangeRequestDto requestDto, UUID employeeId) {
        accountRoleUpdateService.changeRole(requestDto, employeeId);
        revokedTokenService.revokeToken(employeeId);
    }

    @Override
    public void changeStatus(UUID employeeId, AccountChangeStatusRequestDto changeStatusRequestDto) {
        Account account = accountRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник с таким 'ID' не найден"));
        account.setStatus(changeStatusRequestDto.status());
        accountRepository.save(account);
    }

}