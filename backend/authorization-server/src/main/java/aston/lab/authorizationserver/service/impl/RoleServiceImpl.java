package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.response.RoleDto;
import aston.lab.authorizationserver.dto.response.RolesResponseDto;
import aston.lab.authorizationserver.mapper.RoleMapper;
import aston.lab.authorizationserver.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    public RolesResponseDto getAllRoles() {
        List<RoleDto> roles = roleMapper.toRoleDtoList(roleRepository.findAll());
        return new RolesResponseDto(roles);
    }

}
