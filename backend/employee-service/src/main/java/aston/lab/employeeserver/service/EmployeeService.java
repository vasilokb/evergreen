package aston.lab.employeeserver.service;

import aston.lab.employeeserver.dto.response.EmployeeByIdResponseDto;
import java.util.UUID;

public interface EmployeeService {

    EmployeeByIdResponseDto getEmployeeById(UUID employeeId);

}
