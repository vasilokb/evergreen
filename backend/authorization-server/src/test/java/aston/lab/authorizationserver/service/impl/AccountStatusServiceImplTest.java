package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.AccountStatus;
import aston.lab.authorizationserver.data.repository.AccountStatusRepository;
import aston.lab.authorizationserver.dto.response.AccountStatusDto;
import aston.lab.authorizationserver.dto.response.AccountStatusesDto;
import aston.lab.authorizationserver.mapper.EmployeeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;


class AccountStatusServiceImplTest {

    @Mock
    private AccountStatusRepository accountStatusRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private AccountStatusServiceImpl accountStatusService;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);

    }

    @Test
    void shouldReturnAllStatuses() {

        AccountStatus accountStatus = new AccountStatus();
        accountStatus.setId(UUID.randomUUID());
        accountStatus.setStatus("ACTIVE");
        accountStatus.setDeleted(false);

        List<AccountStatus> accountStatuses = List.of(accountStatus);

        AccountStatusDto accountStatusDto = new AccountStatusDto(accountStatus.getId(), accountStatus.getStatus());
        List<AccountStatusDto> accountStatusDtos = List.of(accountStatusDto);

        when(accountStatusRepository.findAllByIsDeletedFalse()).thenReturn(accountStatuses);
        when(employeeMapper.toAccountStatusDtoList(accountStatuses)).thenReturn(accountStatusDtos);

        AccountStatusesDto result = accountStatusService.getAllStatuses();

        assertNotNull(result);
        assertEquals(1, result.getStatuses().size());
        assertEquals("ACTIVE", result.getStatuses().get(0).getStatus());

    }

    @Test
    void shouldReturnEmptyStatusesIfNoneFound() {

        when(accountStatusRepository.findAllByIsDeletedFalse()).thenReturn(List.of());

        AccountStatusesDto result = accountStatusService.getAllStatuses();

        assertNotNull(result);
        assertEquals(0, result.getStatuses().size());

    }

}