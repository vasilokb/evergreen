package aston.lab.employeeserver.service;

import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.dto.response.EmployeeUpdateResponseDto;
import java.io.IOException;
import java.util.UUID;

public interface EmployeeUpdateService {

    EmployeeUpdateResponseDto updateEmployee(UUID employeeId, EmployeeUpdateRequestDto request,
                                             EmployeePhotoRequestDto photoDto) throws IOException;

}
