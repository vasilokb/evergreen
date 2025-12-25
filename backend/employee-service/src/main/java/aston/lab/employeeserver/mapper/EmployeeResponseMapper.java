package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.employeeserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.employeeserver.dto.response.EmployeeResponseDto;
import aston.lab.employeeserver.dto.response.EmployeeUpdateResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeResponseMapper {

    @Mapping(target = "photoUri", source = "photoUri")
    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "deleted", source = "employee.deleted")
    @Mapping(target = "position", source = "employee.position.name")
    @Mapping(target = "roles", source = "account.additionalRoles")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "status", source = "account.status")
    EmployeeByIdResponseDto toEmployeeByIdResponseDto(Employee employee, AccountDto account, String photoUri);

    @Mapping(target = "positionId", source = "employee.position.id")
    @Mapping(target = "mainRole", source = "account.roleId")
    @Mapping(target = "file", source = "employee.photo.photoData")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "additionalRoles", source = "account.additionalRoles")
    EmployeeUpdateResponseDto.EmployeeUpdateDto toEmployeeUpdateDto(Employee employee, AccountDto account);

    @Mapping(target = "role", source = "accountDto.roleId")
    @Mapping(target = "employeeId", source = "employee.id")
    EmployeeResponseDto toEmployeeResponseDto(Employee employee, AccountDto accountDto);

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "firstName", source = "employee.firstName")
    @Mapping(target = "middleName", source = "employee.middleName")
    @Mapping(target = "lastName", source = "employee.lastName")
    @Mapping(target = "birthday", source = "employee.birthday")
    @Mapping(target = "position", source = "employee.position.name")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phoneNumber", source = "employee.phoneNumber")
    @Mapping(target = "role", expression = "java(account.roleId() != null ? account.roleId().toString() : null)")
    @Mapping(target = "additionalRoles", source = "account.additionalRoles")
    @Mapping(target = "photoUri", source = "photouri")
    EmployeeProfileResponseDto toEmployeeProfileResponse(Employee employee, AccountDto account, String photouri);

}
