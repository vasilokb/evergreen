package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.controller.impl.AccountControllerImpl;
import aston.lab.authorizationserver.dto.response.AccountStatusesDto;
import aston.lab.authorizationserver.service.AccountStatusService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AccountControllerImplTest {

    @Mock
    private AccountStatusService accountStatusService;

    @InjectMocks
    private AccountControllerImpl accountController;

    @Test
    void getAllStatuses_ShouldReturnStatuses() {

        AccountStatusesDto expectedStatuses = new AccountStatusesDto();
        when(accountStatusService.getAllStatuses()).thenReturn(expectedStatuses);

        ResponseEntity<AccountStatusesDto> response = accountController.getAllStatuses();

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(expectedStatuses);
    }

}