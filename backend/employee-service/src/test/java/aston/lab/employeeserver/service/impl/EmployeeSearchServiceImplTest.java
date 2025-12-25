package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.data.postgres.repository.specification.EmployeeSpecification;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.response.EmployeePageResponseDto;
import aston.lab.employeeserver.dto.response.EmployeeResponseDto;
import aston.lab.employeeserver.mapper.EmployeeResponseMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeeSearchServiceImplTest {

    @Mock
    private AuthorizationClient authorizationClient;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeResponseMapper employeeResponseMapper;

    @InjectMocks
    private EmployeeSearchServiceImpl employeeSearchService;

    private final UUID employeeId1 = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID employeeId2 = UUID.fromString("223e4567-e89b-12d3-a456-426614174000");

    @Test
    @DisplayName("Успешный поиск сотрудников с фильтрами по фамилии, роли и статусу")
    void searchEmployees_withFilters_success() {
        String lastName = "Иванов";
        String role = "ADMIN";
        String status = "ACTIVE";
        int page = 1;
        int size = 10;
        String sort = "lastName";

        Specification<Employee> spec = Specification.where(EmployeeSpecification.hasLastName(lastName))
                .and(EmployeeSpecification.hasRole(role))
                .and(EmployeeSpecification.hasStatus(status));

        Pageable pageable = PageRequest.of(0, size, Sort.by("lastName").ascending());

        Employee employee1 = Employee.builder()
                .id(employeeId1)
                .firstName("Иван")
                .middleName("Иванович")
                .lastName(lastName)
                .phoneNumber("+79123456789")
                .build();

        Employee employee2 = Employee.builder()
                .id(employeeId2)
                .firstName("Петр")
                .middleName("Петрович")
                .lastName(lastName)
                .phoneNumber("+79876543210")
                .build();

        Page<Employee> mockPage = new PageImpl<>(List.of(employee1, employee2), pageable, 20);

        AccountDto accountDto1 = AccountDto.builder()
                .accountId(employeeId1)
                .email("ivan@example.com")
                .roleId(1L)  // ADMIN
                .additionalRoles(List.of())
                .status(AccountStatus.ACTIVE)
                .build();

        AccountDto accountDto2 = AccountDto.builder()
                .accountId(employeeId2)
                .email("petr@example.com")
                .roleId(1L)
                .additionalRoles(List.of())
                .status(AccountStatus.ACTIVE)
                .build();

        EmployeeResponseDto responseDto1 = EmployeeResponseDto.builder()
                .employeeId(employeeId1)
                .firstName("Иван")
                .middleName("Иванович")
                .lastName(lastName)
                .email("ivan@example.com")
                .phoneNumber("+79123456789")
                .role("1")
                .status("ACTIVE")
                .build();

        EmployeeResponseDto responseDto2 = EmployeeResponseDto.builder()
                .employeeId(employeeId2)
                .firstName("Петр")
                .middleName("Петрович")
                .lastName(lastName)
                .email("petr@example.com")
                .phoneNumber("+79876543210")
                .role("1")
                .status("ACTIVE")
                .build();

        when(employeeRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(mockPage);
        when(authorizationClient.getAccountsByIds(List.of(employeeId1))).thenReturn(List.of(accountDto1));
        when(authorizationClient.getAccountsByIds(List.of(employeeId2))).thenReturn(List.of(accountDto2));
        when(employeeResponseMapper.toEmployeeResponseDto(employee1, accountDto1)).thenReturn(responseDto1);
        when(employeeResponseMapper.toEmployeeResponseDto(employee2, accountDto2)).thenReturn(responseDto2);

        EmployeePageResponseDto result = employeeSearchService.searchEmployees(sort, lastName, page, size, role, status);

        assertEquals(1, result.getCurrentPage());
        assertEquals(2, result.getTotalPages());
        assertEquals(2, result.getData().size());
        assertEquals(employeeId1, result.getData().get(0).getEmployeeId());
        assertEquals("Иван", result.getData().get(0).getFirstName());
        assertEquals("1", result.getData().get(0).getRole());
        assertEquals("ACTIVE", result.getData().get(0).getStatus());

        verify(employeeRepository).findAll(any(Specification.class), eq(pageable));
        verify(authorizationClient).getAccountsByIds(List.of(employeeId1));
        verify(authorizationClient).getAccountsByIds(List.of(employeeId2));
        verify(employeeResponseMapper).toEmployeeResponseDto(employee1, accountDto1);
        verify(employeeResponseMapper).toEmployeeResponseDto(employee2, accountDto2);
    }

    @Test
    @DisplayName("Успешный поиск сотрудников без фильтров")
    void searchEmployees_withoutFilters_success() {
        String lastName = null;
        String role = null;
        String status = null;
        int page = 1;
        int size = 10;
        String sort = "firstName";

        Specification<Employee> spec = Specification.where(EmployeeSpecification.hasLastName(lastName))
                .and(EmployeeSpecification.hasRole(role))
                .and(EmployeeSpecification.hasStatus(status));

        Pageable pageable = PageRequest.of(0, size, Sort.by("firstName").ascending());

        Employee employee1 = Employee.builder()
                .id(employeeId1)
                .firstName("Иван")
                .lastName("Иванов")
                .build();

        Page<Employee> mockPage = new PageImpl<>(List.of(employee1), pageable, 1);

        AccountDto accountDto1 = AccountDto.builder()
                .accountId(employeeId1)
                .email("ivan@example.com")
                .roleId(1L)
                .status(AccountStatus.ACTIVE)
                .build();

        EmployeeResponseDto responseDto1 = EmployeeResponseDto.builder()
                .employeeId(employeeId1)
                .firstName("Иван")
                .lastName("Иванов")
                .email("ivan@example.com")
                .role("1")
                .status("ACTIVE")
                .build();

        when(employeeRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(mockPage);
        when(authorizationClient.getAccountsByIds(List.of(employeeId1))).thenReturn(List.of(accountDto1));
        when(employeeResponseMapper.toEmployeeResponseDto(employee1, accountDto1)).thenReturn(responseDto1);

        EmployeePageResponseDto result = employeeSearchService.searchEmployees(sort, lastName, page, size, role, status);

        assertEquals(1, result.getCurrentPage());
        assertEquals(1, result.getTotalPages());
        assertEquals(1, result.getData().size());
        assertEquals("Иван", result.getData().get(0).getFirstName());

        verify(employeeRepository).findAll(any(Specification.class), eq(pageable));
        verify(authorizationClient).getAccountsByIds(List.of(employeeId1));
        verify(employeeResponseMapper).toEmployeeResponseDto(employee1, accountDto1);
    }

    @Test
    @DisplayName("Поиск с сортировкой по убыванию")
    void searchEmployees_withDescendingSort_success() {
        // Given
        String sort = "-lastName";  // Descending
        int page = 1;
        int size = 5;
        String lastName = null;
        String role = null;
        String status = null;

        Pageable pageable = PageRequest.of(0, size, Sort.by("lastName").descending());

        Employee employee1 = Employee.builder()
                .id(employeeId1)
                .lastName("Яковлев")
                .build();

        Employee employee2 = Employee.builder()
                .id(employeeId2)
                .lastName("Абрамов")
                .build();

        Page<Employee> mockPage = new PageImpl<>(List.of(employee1, employee2), pageable, 6);

        AccountDto account1 = AccountDto.builder()
                .accountId(employeeId1)
                .email("yakovlev@example.com")
                .roleId(1L)
                .status(AccountStatus.ACTIVE)
                .build();

        AccountDto account2 = AccountDto.builder()
                .accountId(employeeId2)
                .email("abramov@example.com")
                .roleId(2L)
                .status(AccountStatus.ACTIVE)
                .build();

        EmployeeResponseDto responseDto1 = EmployeeResponseDto.builder()
                .employeeId(employeeId1)
                .lastName("Яковлев")
                .email("yakovlev@example.com")
                .role("1")
                .status("ACTIVE")
                .build();

        EmployeeResponseDto responseDto2 = EmployeeResponseDto.builder()
                .employeeId(employeeId2)
                .lastName("Абрамов")
                .email("abramov@example.com")
                .role("2")
                .status("ACTIVE")
                .build();

        when(employeeRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(mockPage);
        when(authorizationClient.getAccountsByIds(List.of(employeeId1))).thenReturn(List.of(account1));
        when(authorizationClient.getAccountsByIds(List.of(employeeId2))).thenReturn(List.of(account2));
        when(employeeResponseMapper.toEmployeeResponseDto(employee1, account1)).thenReturn(responseDto1);
        when(employeeResponseMapper.toEmployeeResponseDto(employee2, account2)).thenReturn(responseDto2);

        EmployeePageResponseDto result = employeeSearchService.searchEmployees(sort, lastName, page, size, role, status);

        assertEquals(1, result.getCurrentPage());
        assertEquals(2, result.getTotalPages());
        assertEquals(2, result.getData().size());

        assertEquals("Яковлев", result.getData().get(0).getLastName());
        assertEquals("Абрамов", result.getData().get(1).getLastName());

        verify(employeeRepository).findAll(any(Specification.class), eq(pageable));
        verify(authorizationClient).getAccountsByIds(List.of(employeeId1));
        verify(authorizationClient).getAccountsByIds(List.of(employeeId2));
        verify(employeeResponseMapper).toEmployeeResponseDto(employee1, account1);
        verify(employeeResponseMapper).toEmployeeResponseDto(employee2, account2);
    }

    @Test
    @DisplayName("Поиск с пустой страницей")
    void searchEmployees_emptyPage_success() {
        String sort = "firstName";
        int page = 1;
        int size = 10;
        String lastName = null;
        String role = null;
        String status = null;

        Pageable pageable = PageRequest.of(0, size, Sort.by("firstName").ascending());

        Page<Employee> mockPage = Page.empty(pageable);

        when(employeeRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(mockPage);

        EmployeePageResponseDto result = employeeSearchService.searchEmployees(sort, lastName, page, size, role, status);

        assertEquals(1, result.getCurrentPage());
        assertEquals(0, result.getTotalPages());
        assertTrue(result.getData().isEmpty());

        verify(employeeRepository).findAll(any(Specification.class), eq(pageable));
        Mockito.verifyNoInteractions(authorizationClient, employeeResponseMapper);
    }

    @Test
    @DisplayName("Поиск с нулевой страницей (page=0)")
    void searchEmployees_invalidPage_throwsException() {
        Integer page = 0;
        Integer size = 10;
        String sort = "firstName";
        String lastName = null;
        String role = null;
        String status = null;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeSearchService.searchEmployees(sort, lastName, page, size, role, status));
        assertTrue(exception.getMessage().contains("Page index must not be less than zero"));

        Mockito.verifyNoInteractions(employeeRepository, authorizationClient);
    }

    @Test
    @DisplayName("Исключение при отсутствии аккаунта для сотрудника")
    void searchEmployees_accountNotFound_exception() {
        String sort = "firstName";
        int page = 1;
        int size = 1;
        String lastName = null;
        String role = null;
        String status = null;

        Pageable pageable = PageRequest.of(0, size, Sort.by("firstName").ascending());

        Employee employee1 = Employee.builder().id(employeeId1).firstName("Иван").build();

        Page<Employee> mockPage = new PageImpl<>(List.of(employee1), pageable, 1);

        when(employeeRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(mockPage);
        when(authorizationClient.getAccountsByIds(List.of(employeeId1))).thenReturn(Collections.emptyList());  // Пустой список

        IndexOutOfBoundsException exception = assertThrows(IndexOutOfBoundsException.class,
                () -> employeeSearchService.searchEmployees(sort, lastName, page, size, role, status));
        assertEquals("Index: 0", exception.getMessage());

        verify(authorizationClient).getAccountsByIds(List.of(employeeId1));
        Mockito.verifyNoInteractions(employeeResponseMapper);
    }

}
