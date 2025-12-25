package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.response.AccountResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "login", source = "request.email")
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "type", constant = "EMPLOYEE")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "isDeleted", constant = "false")
    @Mapping(target = "accountRoles", ignore = true)
    @Mapping(target = "loginAttempts", ignore = true)
    Account toAccount(AccountCreateRequestDto request);

    @Mapping(target = "roleId", expression = "java(getMainRole(account.getAccountRoles()))")
    @Mapping(target = "additionalRoles", expression = "java(getAdditionalRoles(account.getAccountRoles()))")
    @Mapping(target = "email", source = "login")
    @Mapping(target = "accountId", source = "id")
    AccountResponseDto toAccountResponseDto(Account account);

    default Long getMainRole(Set<AccountRole> accountRoles) {
        return accountRoles.stream().filter(AccountRole::isDefault).findFirst().orElseThrow().getRole().getRoleId();
    }

    default List<Long> getAdditionalRoles(Set<AccountRole> accountRoles) {
        return accountRoles.stream().filter(ar -> !ar.isDefault()).map(accountRole ->
                accountRole.getRole().getRoleId()).toList();
    }

    @Mapping(target = "login", source = "requestDto.email",
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateAccount(@MappingTarget Account account, AccountUpdateRequestDto requestDto);

}