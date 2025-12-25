package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;
import aston.lab.authorizationserver.service.AccountRoleBuilderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountRoleBuilderServiceImpl implements AccountRoleBuilderService {

    private final RoleRepository roleRepository;

    @Override
    public AccountRole buildMainRole(Account account, Role mainRoleEntity) {
        return AccountRole.builder()
                .id(new AccountRoleId(account.getId(), mainRoleEntity.getRoleId()))
                .account(account)
                .role(mainRoleEntity)
                .isDefault(true)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
    }

    @Override
    public List<AccountRole> buildAdditionalRoles(Account account, AccountCreateRequestDto accountCreateRequestDto) {
        return accountCreateRequestDto.additionalRoles().stream()
                .map(roleId -> {
                    Role role = roleRepository.findById(roleId)
                            .orElseThrow(() -> new IllegalArgumentException("Роль с таким id не найдена"));
                    return AccountRole.builder()
                            .id(new AccountRoleId(account.getId(), roleId))
                            .account(account)
                            .role(role)
                            .isDefault(false)
                            .createdAt(LocalDateTime.now())
                            .isDeleted(false)
                            .build();
                })
                .toList();
    }

}


