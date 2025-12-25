package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface EmployeeUpdateMapper {

    @Mapping(target = "photo", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "passport", ignore = true)
    @Mapping(target = "manager", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "accountId", ignore = true)
    @Mapping(target = "employee.id", ignore = true)
    @Mapping(target = "employee.deleted", source = "personalData.deleted")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "employee.position", source = "position")
    void updateEmployee(@MappingTarget Employee employee, EmployeeUpdateRequestDto.PersonalData personalData,
                        Position position);

}
