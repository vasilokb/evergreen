package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.response.AccountCreateResponseDto;
import aston.lab.authorizationserver.dto.response.AccountResponseDto;
import aston.lab.authorizationserver.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ExtendWith(MockitoExtension.class)
class AccountControllerImplTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountControllerImpl accountController;

    private UUID employeeId;
    private AccountCreateRequestDto createRequestDto;
    private AccountUpdateRequestDto updateRequestDto;
    private AccountCreateResponseDto createResponseDto;
    private AccountResponseDto accountResponseDto;

    @BeforeEach
    void setUp() {
        employeeId = UUID.randomUUID();

        createRequestDto = new AccountCreateRequestDto(
                employeeId, "test@example.com", 1L, List.of(2L, 3L)
        );

        updateRequestDto = new AccountUpdateRequestDto(
                employeeId, "updated@example.com", 1L, List.of(2L)
        );

        accountResponseDto = new AccountResponseDto(
                UUID.randomUUID(), "test@example.com", 1L, List.of(2L, 3L), null
        );
    }

    @Test
    @DisplayName("Создание аккаунта - успешно")
    void createAccount_ShouldReturnCreatedAccount() {

        when(accountService.createAccount(createRequestDto)).thenReturn(createResponseDto);

        ResponseEntity<AccountCreateResponseDto> response = accountController.createAccount(createRequestDto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(createResponseDto, response.getBody());
        verify(accountService).createAccount(createRequestDto);
    }

    @Test
    @DisplayName("Получение аккаунтов по employeeIds - успешно")
    void getAccountById_ShouldReturnAccountsList() {

        List<UUID> employeeIds = List.of(employeeId, UUID.randomUUID());
        List<AccountResponseDto> expectedResponse = List.of(accountResponseDto);

        when(accountService.getAccountByEmployeeIds(employeeIds)).thenReturn(expectedResponse);

        ResponseEntity<List<AccountResponseDto>> response = accountController.getAccountById(employeeIds);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedResponse, response.getBody());
        verify(accountService).getAccountByEmployeeIds(employeeIds);
    }

    @Test
    @DisplayName("Получение аккаунтов - пустой список employeeIds")
    void getAccountById_WithEmptyEmployeeIds_ShouldReturnEmptyList() {

        List<UUID> employeeIds = List.of();
        List<AccountResponseDto> expectedResponse = List.of();

        when(accountService.getAccountByEmployeeIds(employeeIds)).thenReturn(expectedResponse);


        ResponseEntity<List<AccountResponseDto>> response = accountController.getAccountById(employeeIds);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().isEmpty());
        verify(accountService).getAccountByEmployeeIds(employeeIds);
    }

    @Test
    @DisplayName("Обновление аккаунта - успешно")
    void updateAccount_ShouldReturnUpdatedAccount() {

        when(accountService.updateAccount(updateRequestDto)).thenReturn(accountResponseDto);

        ResponseEntity<AccountResponseDto> response = accountController.updateAccount(updateRequestDto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(accountResponseDto, response.getBody());
        verify(accountService).updateAccount(updateRequestDto);
    }

    @Test
    @DisplayName("Создание аккаунта - проверка вызова сервиса")
    void createAccount_ShouldCallServiceWithCorrectParameters() {

        when(accountService.createAccount(createRequestDto)).thenReturn(createResponseDto);

        accountController.createAccount(createRequestDto);

        verify(accountService).createAccount(createRequestDto);
    }

    @Test
    @DisplayName("Получение аккаунтов - несколько employeeIds")
    void getAccountById_WithMultipleEmployeeIds_ShouldCallServiceWithAllIds() {

        List<UUID> employeeIds = List.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID()
        );
        List<AccountResponseDto> expectedResponse = List.of(accountResponseDto, accountResponseDto);

        when(accountService.getAccountByEmployeeIds(employeeIds)).thenReturn(expectedResponse);

        ResponseEntity<List<AccountResponseDto>> response = accountController.getAccountById(employeeIds);

        assertNotNull(response);
        assertEquals(2, response.getBody().size());
        verify(accountService).getAccountByEmployeeIds(employeeIds);
    }
}
