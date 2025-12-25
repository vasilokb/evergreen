package aston.lab.currentaccount.integration.employee.service.impl;

import aston.lab.currentaccount.common.MessageKeys;
import aston.lab.currentaccount.integration.employee.dto.EmployeeDivisionCodeDto;
import aston.lab.currentaccount.integration.employee.feign.EmployeeServiceClient;
import aston.lab.currentaccount.integration.employee.service.EmployeeService;
import aston.lab.currentaccount.service.validator.ValidationService;
import aston.lab.currentaccount.util.MessageUtils;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeServiceClient employeeServiceClient;
    private final ValidationService validator;
    private final MessageUtils messageUtils;

    @Override
    @CircuitBreaker(name = "employeeService", fallbackMethod = "fallbackGetEmployeeDivisionCode")
    public EmployeeDivisionCodeDto getEmployeeDivisionCode(UUID employeeId) {
        validator.requireNotNullIllegalArgument(employeeId, 
            messageUtils.getMessage(MessageKeys.ERROR_BAD_REQUEST, employeeId));

        return employeeServiceClient.getEmployeeDivisionCode(employeeId);
    }

    // TODO: удалить после реализации employee-service
    String fallbackGetEmployeeDivisionCode(UUID employeeId, Throwable t) {
        return "0001";
    }
}