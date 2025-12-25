package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.dto.request.AccountChangeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDto;
import aston.lab.authorizationserver.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerImplTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private EmployeeControllerImpl employeeController;

    private UUID employeeId;
    private ChangeEmployeePasswordByAdminRequestDto changePasswordRequest;
    private AccountChangeStatusRequestDto changeStatusRequest;
    private ChangeEmployeePasswordByAdminResponseDto changePasswordResponse;

    @BeforeEach
    void setUp() {
        employeeId = UUID.randomUUID();


        changePasswordRequest = new ChangeEmployeePasswordByAdminRequestDto(
                "newPassword123",
                "newPassword123"
        );

        changePasswordResponse = new ChangeEmployeePasswordByAdminResponseDto(
                employeeId,
                "Пароль успешно изменен"
        );
    }

    @Test
    @DisplayName("Смена пароля сотрудника администратором - успешно")
    void changeEmployeePasswordByAdmin_ShouldReturnSuccessResponse() {
        // Given
        when(accountService.changeEmployeePasswordByAdmin(employeeId, changePasswordRequest))
                .thenReturn(changePasswordResponse);

        // When
        ResponseEntity<ChangeEmployeePasswordByAdminResponseDto> response =
                employeeController.changeEmployeePasswordByAdmin(employeeId, changePasswordRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(changePasswordResponse, response.getBody());
        verify(accountService).changeEmployeePasswordByAdmin(employeeId, changePasswordRequest);
    }

    @Test
    @DisplayName("Изменение статуса аккаунта администратором - успешно")
    void changeAccountStatusByAdmin_ShouldReturnSuccessResponse() {
        // Given
        doNothing().when(accountService).changeStatus(employeeId, changeStatusRequest);

        // When
        ResponseEntity<SuccessResponseDto> response =
                employeeController.changeAccountStatusByAdmin(employeeId, changeStatusRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        SuccessResponseDto responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("Статус обновлен", responseBody.message());

        verify(accountService).changeStatus(employeeId, changeStatusRequest);
    }

    @Test
    @DisplayName("Смена пароля - проверка вызова сервиса с правильными параметрами")
    void changeEmployeePasswordByAdmin_ShouldCallServiceWithCorrectParameters() {
        // Given
        when(accountService.changeEmployeePasswordByAdmin(employeeId, changePasswordRequest))
                .thenReturn(changePasswordResponse);

        // When
        employeeController.changeEmployeePasswordByAdmin(employeeId, changePasswordRequest);

        // Then
        verify(accountService).changeEmployeePasswordByAdmin(employeeId, changePasswordRequest);
    }

    @Test
    @DisplayName("Изменение статуса - проверка вызова сервиса с правильными параметрами")
    void changeAccountStatusByAdmin_ShouldCallServiceWithCorrectParameters() {
        // Given
        doNothing().when(accountService).changeStatus(employeeId, changeStatusRequest);

        // When
        employeeController.changeAccountStatusByAdmin(employeeId, changeStatusRequest);

        // Then
        verify(accountService).changeStatus(employeeId, changeStatusRequest);
    }

    @Test
    @DisplayName("Смена пароля - проверка record полей")
    void changeEmployeePasswordByAdmin_ShouldUseRecordFieldsCorrectly() {
        // Given
        ChangeEmployeePasswordByAdminRequestDto request = new ChangeEmployeePasswordByAdminRequestDto(
                "securePassword123!",
                "securePassword123!"  // confirmPassword совпадает
        );

        ChangeEmployeePasswordByAdminResponseDto responseDto = new ChangeEmployeePasswordByAdminResponseDto(
                employeeId,
                "Пароль изменен"
        );

        when(accountService.changeEmployeePasswordByAdmin(employeeId, request))
                .thenReturn(responseDto);

        // When
        ResponseEntity<ChangeEmployeePasswordByAdminResponseDto> response =
                employeeController.changeEmployeePasswordByAdmin(employeeId, request);

        // Then
        assertNotNull(response);
        assertEquals("securePassword123!", request.newPassword());
        assertEquals("securePassword123!", request.confirmPassword());
        assertEquals(employeeId, responseDto.employeeId());
        assertEquals("Пароль изменен", responseDto.message());
    }
}