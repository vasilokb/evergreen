package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import aston.lab.authorizationserver.data.repository.AccountRoleRepository;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.request.RoleChangeRequestDto;
import aston.lab.authorizationserver.service.AccountRoleUpdateService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountRoleUpdateServiceImpl implements AccountRoleUpdateService {

    private final AccountRoleRepository accountRoleRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void changeRole(RoleChangeRequestDto requestDto, UUID employeeId) {
        if (!accountRoleRepository.existsByAccount_EmployeeIdAndRole_Name(employeeId, requestDto.role())) {
            throw new EntityNotFoundException("Отсутствует роль для изменения");
        }
        accountRoleRepository.findByAccount_EmployeeId(employeeId).forEach(accountRole ->
        {
            accountRole.setDefault(accountRole.getRole().getName().equals(requestDto.role()));
            accountRoleRepository.save(accountRole);
        });
    }

    @Override
    public void updateAccountRole(Account account, AccountUpdateRequestDto requestDto) {
        Set<AccountRole> accountRoles = requestDto.additionalRoles().stream()
                .map(id -> createOrUpdateAccountRole(account, id, false))
                .collect(Collectors.toSet());

        accountRoles.add(createOrUpdateAccountRole(account, requestDto.roleId(), true));
        account.getAccountRoles().clear();
        account.getAccountRoles().addAll(accountRoles);
    }

    private AccountRole createOrUpdateAccountRole(Account account, Long id, boolean isDefault) {
        return accountRoleRepository.findById_AccountIdAndId_RoleId(account.getId(), id).map(accountRole -> {
            accountRole.setDefault(isDefault);
            return accountRole;
        }).orElseGet(() -> AccountRole.builder()
                .id(new AccountRoleId(account.getId(), id))
                .account(account)
                .role(roleRepository.findById(id).orElseThrow(() ->
                        new EntityNotFoundException("Роль с таким 'id' не найдена")))
                .isDefault(isDefault)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build());
    }
}
