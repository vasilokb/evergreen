package aston.lab.employeeserver.service;

import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.response.CreateEmployeeResponseDto;
import java.io.IOException;

public interface EmployeeCreateService {

    CreateEmployeeResponseDto createEmployee(CreateEmployeeRequestDto request, EmployeePhotoRequestDto photoDto) throws IOException;

}
