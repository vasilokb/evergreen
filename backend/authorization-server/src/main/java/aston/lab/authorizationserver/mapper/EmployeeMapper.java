package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountStatus;
import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.data.model.EmployeePhoto;
import aston.lab.authorizationserver.data.model.Passport;
import aston.lab.authorizationserver.data.model.Position;
import aston.lab.authorizationserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeUpdateByAdminDto;
import aston.lab.authorizationserver.dto.response.AccountStatusDto;
import aston.lab.authorizationserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeDeletionResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeePhotoResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EmployeeMapper {

    @Mapping(target = "isDeleted", source = "isDeleted")
    @Mapping(target = "status", source = "status")
    EmployeeDeletionResponseDto toEmployeeDeletionResponseDto(Boolean isDeleted, String status);

    @Mapping(target = "contentType", expression = "java(employeePhotoRequestDto.getFile().getContentType())")
    @Mapping(target = "filename", expression = "java(employeePhotoRequestDto.getFile().getOriginalFilename())")
    @Mapping(target = "photoData", expression = "java(employeePhotoRequestDto.getFile().getBytes())")
    @Mapping(target = "uploadedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "employee", source = "employeePhoto.employee")
    EmployeePhoto toEmployeePhoto(EmployeePhoto employeePhoto, EmployeePhotoRequestDto employeePhotoRequestDto) throws IOException;

    @Mapping(target = "answerBody", source = "photoData")
    @Mapping(target = "contentLength", expression = "java(getContentLength(employeePhoto))")
    EmployeePhotoResponseDto toEmployeePhotoResponse(EmployeePhoto employeePhoto);

    @Mapping(target = "employeeId", source = "id")
    @Mapping(target = "email", source = "account.login")
    @Mapping(target = "position", source = "position.name")
    @Mapping(target = "phoneNumber", source = "number")
    @Mapping(target = "status", source = "account.status")
    @Mapping(target = "role", expression = "java(getDefaultRoleName(employee.getAccount()))")
    @Mapping(target = "availableRoles", expression = "java(getRoleNames(employee.getAccount()))")
    @Mapping(target = "photoUri", expression = "java(generateUrl(employee.getId()))")
    EmployeeProfileResponseDto toEmployeeProfileResponse(Employee employee);

    @Mapping(target = "mainRole", expression = "java(getDefaultRoleName(employee.getAccount()))")
    @Mapping(target = "isDeleted", expression = "java(employee.isDeleted())")
    @Mapping(target = "additionalRoles", expression = "java(getAdditionalRoles(employee.getAccount()))")
    @Mapping(target = "employeeId", source = "id")
    @Mapping(target = "email", source = "account.login")
    @Mapping(target = "phoneNumber", source = "number")
    @Mapping(target = "status", source = "account.status")
    EmployeeResponseDto toEmployeeResponse(Employee employee);

    @Mapping(target = "mainRole", expression = "java(getDefaultRoleName(employee.getAccount()))")
    @Mapping(target = "isDeleted", expression = "java(employee.isDeleted())")
    @Mapping(target = "additionalRoles", expression = "java(getAdditionalRoles(employee.getAccount()))")
    @Mapping(target = "email", source = "account.login")
    @Mapping(target = "phoneNumber", source = "number")
    @Mapping(target = "employeeId", source = "id")
    @Mapping(target = "startDateJob", source = "startDate")
    @Mapping(target = "endDateJob", source = "endDate")
    @Mapping(target = "position", source = "position.name")
    @Mapping(target = "status", source = "account.status")
    EmployeeByIdResponseDto toEmployeeByIdResponse(Employee employee);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "login", source = "request.email")
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "type", constant = "EMPLOYEE")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "isDeleted", constant = "false")
    @Mapping(target = "accountRoles", ignore = true)
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "loginAttempts", ignore = true)
    Account toAccount(CreateEmployeeRequestDto request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "firstName", source = "request.firstName")
    @Mapping(target = "middleName", source = "request.middleName")
    @Mapping(target = "lastName", source = "request.lastName")
    @Mapping(target = "birthday", source = "request.birthday")
    @Mapping(target = "startDate", source = "request.startDate")
    @Mapping(target = "account", source = "account")
    @Mapping(target = "position", source = "position")
    @Mapping(target = "manager", source = "manager")
    @Mapping(target = "number", source = "request.phoneNumber")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "isDeleted", constant = "false")
    Employee toEmployeeResponse(CreateEmployeeRequestDto request, Account account, Position position, Employee manager);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "series", source = "request.series")
    @Mapping(target = "number", source = "request.numberPass")
    @Mapping(target = "issuedBy", source = "request.issuedBy")
    @Mapping(target = "divisionCode", source = "request.divisionCode")
    @Mapping(target = "registrationAddress", source = "request.registrationAddress")
    @Mapping(target = "createPass", source = "request.createPass")
    @Mapping(target = "employee", source = "employee")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "isDeleted", constant = "false")
    Passport toPassport(CreateEmployeeRequestDto request, Employee employee);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "photo", ignore = true)
    @Mapping(target = "authSources", ignore = true)
    @Mapping(target = "account", ignore = true)
    @Mapping(target = "passport", ignore = true)
    @Mapping(target = "manager", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "employee.id", ignore = true)
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "employee.position", source = "position")
    @Mapping(target = "firstName", source = "personalData.firstName")
    void updateEmployee(@MappingTarget Employee employee, EmployeeUpdateByAdminDto.PersonalData personalData,
                        Position position);

    default String generateUrl(UUID id) {
        return String.format("/api/auth/v1.0/employees/%s/photo", id);
    }

    default String getDefaultRoleName(Account account) {
        return account.getAccountRoles().stream()
                .filter(AccountRole::isDefault)
                .map(accountRole -> accountRole.getRole().getName())
                .findFirst()
                .orElse(null);
    }

    default List<String> getAdditionalRoles(Account account) {
        return account.getAccountRoles().stream().filter(role -> !role.isDefault())
                .map(role -> role.getRole().getName()).toList();
    }

    default int getContentLength(EmployeePhoto employeePhoto) {
        return employeePhoto.getPhotoData().length;
    }

    default List<String> getRoleNames(Account account) {
        return account.getAccountRoles().stream()
                .map(accountRole -> accountRole.getRole().getName())
                .collect(Collectors.toList());
    }

    AccountStatusDto toAccountStatusDto(AccountStatus accountStatus);

    List<AccountStatusDto> toAccountStatusDtoList(List<AccountStatus> accountStatuses);

}
