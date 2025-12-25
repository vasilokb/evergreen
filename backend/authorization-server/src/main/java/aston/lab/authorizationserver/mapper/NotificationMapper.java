package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.authorizationserver.notification.message.envelope.payload.ProfileUpdatePayload;
import aston.lab.authorizationserver.notification.message.envelope.payload.UserRegistrationSuccessPayload;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "firstName", source = "dto.firstName")
    @Mapping(target = "middleName", source = "dto.middleName")
    @Mapping(target = "lastName", source = "dto.lastName")
    @Mapping(target = "birthday", source = "dto.birthday")
    ProfileUpdatePayload toProfileUpdatePayload(UUID id, UpdateEmployeeDataDto dto);

    @Mapping(target = "id", source = "employee.id")
    @Mapping(target = "firstName", source = "employee.firstName")
    @Mapping(target = "middleName", source = "employee.middleName")
    @Mapping(target = "lastName", source = "employee.lastName")
    @Mapping(target = "password", source = "password")
    UserRegistrationSuccessPayload toUserRegistrationSuccessPayload(String password, Employee employee);

}
