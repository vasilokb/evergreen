package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.dto.response.AccountStatusesDto;

public interface AccountStatusService {

    AccountStatusesDto getAllStatuses();

}