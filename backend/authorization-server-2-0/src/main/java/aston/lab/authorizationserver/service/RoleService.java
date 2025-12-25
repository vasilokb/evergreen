package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.dto.response.RoleResponseDto;

import java.util.List;

public interface RoleService {

    List<RoleResponseDto> getAllRole();

}
