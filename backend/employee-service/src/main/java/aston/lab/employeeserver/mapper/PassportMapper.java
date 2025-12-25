package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.Passport;
import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PassportMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "series", source = "request.series")
    @Mapping(target = "number", source = "request.numberPass")
    @Mapping(target = "issuedBy", source = "request.issuedBy")
    @Mapping(target = "divisionCode", source = "request.divisionCode")
    @Mapping(target = "registrationAddress", source = "request.registrationAddress")
    @Mapping(target = "passIssuedOn", source = "request.passIssuedOn")
    @Mapping(target = "employee", source = "employee")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "deleted", constant = "false")
    Passport toPassport(CreateEmployeeRequestDto request, Employee employee);

}
