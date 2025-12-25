package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.integration.employee.dto.EmployeeDivisionCodeDto;
import aston.lab.currentaccount.integration.employee.feign.EmployeeServiceClient;
import aston.lab.currentaccount.integration.employee.service.impl.EmployeeServiceImpl;
import aston.lab.currentaccount.service.validator.ValidationService;
import aston.lab.currentaccount.util.MessageUtils;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeServiceClient employeeServiceClient;

    @Mock
    private ValidationService validator;

    @Mock
    private MessageUtils messageUtils;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private UUID employeeId;

    private EmployeeDivisionCodeDto employeeDivisionCodeDto;

    @BeforeEach
    void setUp() {
        employeeId = UUID.randomUUID();
        employeeDivisionCodeDto = EmployeeDivisionCodeDto.builder()
                .divisionId("0154")
                .build();
    }

    @Test
    @DisplayName("Должен вернуть код подразделения когда сотрудник найден")
    void shouldReturnDivisionCode_whenEmployeeExists() {
        EmployeeDivisionCodeDto successResponse = employeeDivisionCodeDto;
        when(employeeServiceClient.getEmployeeDivisionCode(eq(employeeId)))
                .thenReturn(successResponse);

        assertEquals(employeeDivisionCodeDto, employeeService.getEmployeeDivisionCode(employeeId));
        verify(employeeServiceClient, times(1)).getEmployeeDivisionCode(eq(employeeId));
    }

    @Test
    @DisplayName("Должен бросить исключение когда данные в ответе отсутствуют")
    void shouldThrowException_whenResponseDataIsNull() {
        when(employeeServiceClient.getEmployeeDivisionCode(employeeId))
                .thenThrow(FeignException.NotFound.class);


        assertThrows(FeignException.NotFound.class, () ->
                employeeService.getEmployeeDivisionCode(employeeId));
        verify(employeeServiceClient, times(1)).getEmployeeDivisionCode(eq(employeeId));
    }

    @Test
    @DisplayName("Должен вернуть fallback код когда Employee сервис недоступен")
    void shouldReturnFallbackCode_whenEmployeeServiceUnavailable() {
        when(employeeServiceClient.getEmployeeDivisionCode(eq(employeeId)))
                .thenThrow(FeignException.FeignClientException.class);

        assertThrows(FeignException.FeignClientException.class, () -> employeeService.getEmployeeDivisionCode(employeeId));
        verify(employeeServiceClient, times(1)).getEmployeeDivisionCode(eq(employeeId));
    }

}