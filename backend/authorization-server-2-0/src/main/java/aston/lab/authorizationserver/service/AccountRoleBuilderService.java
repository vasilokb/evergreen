package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;

import java.util.List;

public interface AccountRoleBuilderService {

    AccountRole buildMainRole(Account account, Role mainRoleEntity);

    List<AccountRole> buildAdditionalRoles(Account account, AccountCreateRequestDto accountCreateRequestDto);

}
