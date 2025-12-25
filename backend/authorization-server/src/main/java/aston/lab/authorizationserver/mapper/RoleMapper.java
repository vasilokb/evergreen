package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.dto.response.RoleDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RoleMapper {

    @Mapping(target = "id", source = "roleId")
    @Mapping(target = "roleName", source = "name")
    RoleDto toDto(Role role);

    List<RoleDto> toRoleDtoList(List<Role> roles);

}
