package aston.lab.employeeserver.service;

import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.employeeserver.dto.response.EmployeeProfileResponseDto;
import java.util.UUID;

public interface ProfileService {

    EmployeeProfileResponseDto getEmployeeProfile(UUID id);

    void sendRequestForEmployeeUpdate(UUID id, UpdateEmployeeDataDto updateEmployeeDataDto, EmployeePhotoRequestDto photoDto);

}
