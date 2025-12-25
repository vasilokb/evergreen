package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "firstName", source = "request.firstName")
    @Mapping(target = "middleName", source = "request.middleName")
    @Mapping(target = "lastName", source = "request.lastName")
    @Mapping(target = "birthday", source = "request.birthday")
    @Mapping(target = "startDate", source = "request.startDate")
    @Mapping(target = "position", source = "position")
    @Mapping(target = "manager", source = "manager")
    @Mapping(target = "phoneNumber", source = "request.phoneNumber")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "deleted", constant = "false")
    @Mapping(target = "accountId", source = "request.accountId")
    Employee toEmployee(CreateEmployeeRequestDto request, Position position, Employee manager);

}
