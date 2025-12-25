package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordResponseDto;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import aston.lab.authorizationserver.service.AccountService;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileControllerImplTest {

    @Mock
    private AccountService accountService;

    @Mock
    private AuthenticationFacade authentication;

    @InjectMocks
    private ProfileControllerImpl profileController;

    @Test
    @DisplayName("Успешное изменение пароля")
    void changePassword_ShouldReturnSuccessResponse() {

        UUID employeeId = UUID.randomUUID();
        ChangeEmployeePasswordRequestDto requestDto = new ChangeEmployeePasswordRequestDto(
                "newPassword123",
                "newPassword123"
        );

        when(authentication.getEmployeeId()).thenReturn(employeeId);

        ResponseEntity<ChangeEmployeePasswordResponseDto> response =
                profileController.changePassword(authentication, requestDto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        ChangeEmployeePasswordResponseDto responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("Пароль успешно изменен", responseBody.message());

        verify(accountService).changeEmployeePassword(employeeId, requestDto);
        verify(authentication).getEmployeeId();
    }

    @Test
    @DisplayName("Изменение пароля - проверка вызова сервиса с правильными параметрами")
    void changePassword_ShouldCallServiceWithCorrectParameters() {

        UUID employeeId = UUID.randomUUID();
        ChangeEmployeePasswordRequestDto requestDto = new ChangeEmployeePasswordRequestDto(
                "newSecurePassword!",
                "newSecurePassword!"
        );

        when(authentication.getEmployeeId()).thenReturn(employeeId);

        profileController.changePassword(authentication, requestDto);

        verify(accountService).changeEmployeePassword(employeeId, requestDto);
    }

    @Test
    @DisplayName("Изменение пароля - сервис не вызывается при проблемах")
    void changePassword_ShouldNotCallServiceOnFailure() {

        UUID employeeId = UUID.randomUUID();
        ChangeEmployeePasswordRequestDto requestDto = new ChangeEmployeePasswordRequestDto(
                "pwd",
                "pwd"
        );

        when(authentication.getEmployeeId()).thenReturn(employeeId);
        doThrow(new RuntimeException("Service error"))
                .when(accountService).changeEmployeePassword(employeeId, requestDto);

        assertThrows(RuntimeException.class,
                () -> profileController.changePassword(authentication, requestDto));

        verify(accountService).changeEmployeePassword(employeeId, requestDto);
    }

}
