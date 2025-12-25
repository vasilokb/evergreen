package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.employeeserver.mapper.EmployeeResponseMapper;
import aston.lab.employeeserver.service.EmployeeService;
import aston.lab.employeeserver.util.EmployeeApiPaths;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final AuthorizationClient authClient;
    private final EmployeeRepository employeeRepository;
    private final EmployeeResponseMapper employeeResponseMapper;

    @Override
    public EmployeeByIdResponseDto getEmployeeById(UUID employeeId) {
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() ->
                new EntityNotFoundException("Сотрудник с таким ID не найден"));
        AccountDto accountDto = authClient.getAccountsByIds(List.of(employeeId)).get(0);
        return employeeResponseMapper.toEmployeeByIdResponseDto(employee, accountDto, EmployeeApiPaths.buildPhotoUrl(employeeId));
    }

}
