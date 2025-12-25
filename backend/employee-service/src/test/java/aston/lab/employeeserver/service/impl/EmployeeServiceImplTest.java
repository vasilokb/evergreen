package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.employeeserver.mapper.EmployeeResponseMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeResponseMapper employeeResponseMapper;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private AuthorizationClient authorizationClient;
    @InjectMocks
    private EmployeeServiceImpl employeeService;


    @Test
    void getEmployeeById() {
        UUID employeeId = UUID.randomUUID();
        String photoUri = "/api/v1/employees/%s/photo".formatted(employeeId);

        Employee employee = Employee.builder().id(employeeId).firstName("Иван").middleName("Иванов")
                .lastName("Иванович").build();
        AccountDto accountDto = AccountDto.builder().status(AccountStatus.ACTIVE).email("ivan@example.ru")
                .accountId(UUID.randomUUID()).build();

        EmployeeByIdResponseDto employeeByIdResponseDto = EmployeeByIdResponseDto.builder()
                .employeeId(employeeId.toString()).firstName("Иван").middleName("Иванов").lastName("Иванович")
                .photoUri(photoUri).build();

        Mockito.when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        Mockito.when(authorizationClient.getAccountsByIds(List.of(employeeId))).thenReturn(List.of(accountDto));
        Mockito.when(employeeResponseMapper.toEmployeeByIdResponseDto(employee, accountDto, photoUri))
                .thenReturn(employeeByIdResponseDto);

        EmployeeByIdResponseDto result = employeeService.getEmployeeById(employeeId);

        Assertions.assertEquals(employeeId.toString(), result.getEmployeeId());
    }

    @Test
    void getEmployeeByIdWithNotFoundException() {
        UUID employeeId = UUID.randomUUID();

        Mockito.when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(employeeId))
                .isInstanceOf(EntityNotFoundException.class);

        verify(employeeRepository, times(1)).findById(employeeId);
    }

}