package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;

import java.util.UUID;

public interface PasswordChangeService {

    void changeEmployeePassword(UUID employeeId, ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto);
    ChangeEmployeePasswordByAdminResponseDto changeEmployeePasswordByAdmin(
            UUID employeeId, ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto);

}
