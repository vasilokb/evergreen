package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.response.EmployeePageResponseDto;
import aston.lab.employeeserver.mapper.EmployeeResponseMapper;
import aston.lab.employeeserver.service.EmployeeSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.UUID;
import static aston.lab.employeeserver.data.postgres.repository.specification.EmployeeSpecification.hasLastName;
import static aston.lab.employeeserver.data.postgres.repository.specification.EmployeeSpecification.hasRole;
import static aston.lab.employeeserver.data.postgres.repository.specification.EmployeeSpecification.hasStatus;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeSearchServiceImpl implements EmployeeSearchService {

    private final AuthorizationClient authClient;
    private final EmployeeRepository employeeRepository;
    private final EmployeeResponseMapper employeeResponseMapper;

    public EmployeePageResponseDto searchEmployees(String sort, String lastName, Integer page, Integer size,
                                            String role, String status) {
        Specification<Employee> spec = Specification.where(hasLastName(lastName))
                .and(hasRole(role))
                .and(hasStatus(status));

        Page<Employee> pageEmployee = employeeRepository.findAll(spec,
                PageRequest.of(page - 1, size, getSort(sort)));

        return EmployeePageResponseDto.builder()
                .currentPage(pageEmployee.getNumber() + 1)
                .totalPages(pageEmployee.getTotalPages())
                .data(pageEmployee.get()
                        .map(employee -> employeeResponseMapper.toEmployeeResponseDto(employee,
                                getAccountDto(employee.getId()))).toList()).build();
    }

    private AccountDto getAccountDto(UUID employeeId) {
        return authClient.getAccountsByIds(Collections.singletonList(employeeId)).get(0);
    }

    private Sort getSort(String sort) {
        boolean isDescending = sort.startsWith("-");
        String fieldName = isDescending ? sort.substring(1) : sort;
        return isDescending ? Sort.by(fieldName).descending() : Sort.by(fieldName).ascending();
    }

}
