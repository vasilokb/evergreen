package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.dto.response.RoleResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoleMapper {

    @Mapping(target = "roleName", source = "role.name")
    @Mapping(target = "id", source = "role.roleId")
    RoleResponseDto toRoleResponseDto(Role role);

}
