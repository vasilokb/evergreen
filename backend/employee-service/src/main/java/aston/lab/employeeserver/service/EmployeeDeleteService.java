package aston.lab.employeeserver.service;

import aston.lab.employeeserver.dto.request.EmployeeDeletionRequestDto;
import java.util.UUID;

public interface EmployeeDeleteService {

    void deleteEmployee(UUID id, EmployeeDeletionRequestDto employeeDeletionRequestDto);

}
