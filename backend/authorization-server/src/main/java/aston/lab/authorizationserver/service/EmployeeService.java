package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeUpdateByAdminDto;
import aston.lab.authorizationserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.authorizationserver.dto.request.ChangeDefaultRoleRequestDto;
import aston.lab.authorizationserver.dto.response.*;
import aston.lab.authorizationserver.dto.request.EmployeeDeletionRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.UUID;

public interface EmployeeService {

    EmployeeProfileResponseDto getEmployeeProfile(UUID id);

    CreateEmployeeResponseDto createEmployee(CreateEmployeeRequestDto request, EmployeePhotoRequestDto photoDto, UUID adminId);

    EmployeeDeletionResponseDto updateEmployeeDeletionStatus(UUID id, EmployeeDeletionRequestDto employeeDeletionRequestDto);

    void sendRequestForEmployeeUpdate(UUID id, UpdateEmployeeDataDto updateEmployeeDataDto, EmployeePhotoRequestDto photoRequestDto);

    Page<EmployeeResponseDto> getFilteredEmployees(List<String> roles, List<String> statuses, Pageable pageable);

    void updateEmployee(UUID employeeId, EmployeeUpdateByAdminDto dto, MultipartFile photo, UUID adminId);

    SuccessResponseDTO changeEmployeePassword(UUID employeeId, ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto);

    void changeEmployeeStatus(UUID employeeId, ChangeEmployeeStatusRequestDto changeEmployeeStatusRequestDto);

    EmployeeByIdResponseDto getEmployeeById(UUID id);

    EmployeePhotoResponseDto getEmployeePhoto(UUID id);

    ChangeEmployeePasswordByAdminResponseDto changeEmployeePasswordByAdmin(UUID employeeId,
                                                                           ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto);

    PhotoUpdateResponseDto updateEmployeePhoto(UUID id, EmployeePhotoRequestDto photoDto);

    void changeDefaultRole(UUID id, ChangeDefaultRoleRequestDto changeDefaultRoleRequestDto, String refreshToken);

}
